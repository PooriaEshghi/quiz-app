package com.eshghi.spring_boot_rest.soap;

import com.eshghi.spring_boot_rest.soap.dto.SoapTestResult;
import com.eshghi.spring_boot_rest.soap.model.NotificaPraticaRequest;
import com.eshghi.spring_boot_rest.soap.model.NotificaPraticaResponse;
import com.eshghi.spring_boot_rest.soap.model.RichiestaIscrizione;
import com.eshghi.spring_boot_rest.soap.model.RispostaIscrizione;
import jakarta.xml.soap.AttachmentPart;
import jakarta.xml.soap.MessageFactory;
import jakarta.xml.soap.SOAPConnection;
import jakarta.xml.soap.SOAPConnectionFactory;
import jakarta.xml.soap.SOAPConstants;
import jakarta.xml.soap.SOAPMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;

/**
 * Client SOAP didattico che <b>rispecchia</b> il client reale {@code RegistroImpreseWebServiceClient}
 * (repo Roma Capitale), riprodotto con solo SAAJ + JAXB e testabile in locale contro il finto server
 * {@link RegistroImpreseFakeEndpoint}.
 *
 * <p>Differenza col reale: qui gli allegati viaggiano come <b>SwA</b> (SOAP with Attachments) tramite
 * {@link SOAPConnection}, mentre il reale usa <b>MTOM/XOP</b> via {@code Dispatch} + {@code MTOMFeature}.
 * Il meccanismo del Content-Id (CID) è identico.</p>
 */
@Service
@Slf4j
public class RegistroImpreseSoapClient {

    /** Interruttore d'integrazione per ambiente (cfr. reale {@code ws.registroimprese.attivo}). */
    @Value("${soap.demo.enabled:true}")
    private boolean enabled;

    /** Endpoint del servizio (qui il finto server locale). */
    @Value("${soap.demo.endpoint:http://localhost:8080/ws/ProtocolloSUAPWS}")
    private String endpoint;

    /**
     * Invoca il servizio "richiestaIscrizione".
     *
     * @param codiceFiscale codice fiscale dell'impresa (usare {@code "ERRORE"} per simulare un errore)
     * @return {@link SoapTestResult} con XML richiesta/risposta, esito, protocollo e visura estratta per CID
     */
    public SoapTestResult richiestaIscrizione(String codiceFiscale) {
        SoapTestResult result = new SoapTestResult();

        // cfr. reale: if (!integrazioneRegistroImprese) { ... "SERVIZIO NON INTEGRATO" ... }
        if (!enabled) {
            log.info("[Client] Registro Imprese <-> SERVIZIO NON INTEGRATO (soap.demo.enabled=false)");
            result.setIntegrato(false);
            result.setMessaggio("Servizio non integrato (soap.demo.enabled=false)");
            return result;
        }

        SOAPConnection connection = null;
        try {
            // 1) Messaggio SOAP 1.1 (cfr. reale: MessageFactory / createMessage)
            MessageFactory mf = MessageFactory.newInstance(SOAPConstants.SOAP_1_1_PROTOCOL);
            SOAPMessage requestMsg = mf.createMessage();

            // 2) Marshalling della richiesta JAXB dentro il <soap:Body> (cfr. reale: marshaller.marshal(root, msg.getSOAPBody()))
            RichiestaIscrizione richiesta = new RichiestaIscrizione(codiceFiscale);
            SoapSupport.marshalIntoBody(richiesta, requestMsg);

            // 3) Nota: qui la RICHIESTA resta un SOAP semplice (text/xml, senza allegati).
            //    Il client reale allega anche il "documento pratica" in richiesta (createAttachmentPart /
            //    setContentId / addAttachmentPart), ma il parsing SwA della richiesta dal servlet stream con
            //    SAAJ è fragile ("Missing Start Boundary"). Il meccanismo del Content-Id (CID) — che è il
            //    punto della demo — è comunque dimostrato pienamente sulla RISPOSTA (allegato "visura", punto 6).
            requestMsg.saveChanges();

            String requestXml = SoapSupport.toPrettyXml(requestMsg);
            result.setRequestXml(requestXml);
            log.info("[Client] SOAP richiesta (endpoint {}):\n{}", endpoint, requestXml);

            // 4) Invio sincrono (equivalente SAAJ di Dispatch.invoke, cfr. reale: dettaglioRegistroImpreseDispatch.invoke(msg))
            SOAPConnectionFactory scf = SOAPConnectionFactory.newInstance();
            connection = scf.createConnection();
            SOAPMessage responseMsg = connection.call(requestMsg, endpoint);

            String responseXml = SoapSupport.toPrettyXml(responseMsg);
            result.setResponseXml(responseXml);
            log.info("[Client] SOAP risposta:\n{}", responseXml);

            // 5) Unmarshal della risposta (cfr. reale: unmarshal(responseMsg.getSOAPBody().getFirstChild()))
            RispostaIscrizione risposta = SoapSupport.unmarshalBody(responseMsg, RispostaIscrizione.class);
            result.setEsitoRichiesta(risposta.getEsitoRichiesta());
            result.setDettaglioEsito(risposta.getDettaglioEsito());

            // gestione errore via codice numerico nel body (cfr. reale: if (esito != 0) ...)
            if (risposta.getEsitoRichiesta() != 0) {
                result.setMessaggio("Esito applicativo di errore dal servizio");
                log.warn("[Client] Esito errore {}: {}", risposta.getEsitoRichiesta(), risposta.getDettaglioEsito());
                return result;
            }

            result.setDenominazione(risposta.getDenominazione());
            result.setNumeroRea(risposta.getNumeroRea());
            result.setAnnoProtocollo(risposta.getAnnoProtocollo());
            result.setNumeroProtocollo(risposta.getNumeroProtocollo());

            // 6) Estrazione allegato "visura" dalla risposta PER CID (il cuore del pattern)
            String href = risposta.getVisuraHref();
            if (href != null && href.startsWith(SoapSupport.CONTENT_ID_PREFIX)) {
                // cfr. reale riga chiave: cid = href.substring(CONTENT_ID_PREFIX.length())
                String cid = href.substring(SoapSupport.CONTENT_ID_PREFIX.length());
                AttachmentPart visura = SoapSupport.findAttachmentByCid(responseMsg, cid); // cfr. reale findAttachmentByCid
                if (visura != null) {
                    byte[] bytes = visura.getRawContentBytes();
                    result.setVisuraCid(cid);
                    result.setVisuraBytes(bytes.length);
                    result.setVisuraPreview(new String(bytes, StandardCharsets.UTF_8));
                    result.setVisuraContent(bytes);
                    log.info("[Client] Visura ritrovata per CID {} ({} byte)", cid, bytes.length);
                } else {
                    log.warn("[Client] Nessun allegato trovato per CID {}", cid);
                }
            }

            result.setMessaggio("OK");
            return result;

        } catch (Exception e) {
            // cfr. reale: error code 500 su eccezione di trasporto/parsing
            log.error("[Client] Errore invocazione SOAP: {}", e.getMessage(), e);
            result.setEsitoRichiesta(500);
            result.setMessaggio(e.getClass().getSimpleName() + ": " + e.getMessage());
            return result;
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (Exception ignore) {
                    // no-op
                }
            }
        }
    }

    /**
     * Invia una pratica alla Camera di Commercio (mirror di {@code notificaRicezionePratica} /
     * {@code inviaComunicazioneREA}). Il documento pratica viene inviato come base64 nel body;
     * la ricevuta protocollo torna come allegato ritrovato per CID.
     *
     * @param codiceFiscale CF impresa ({@code "ERRORE"} per simulare un errore)
     * @param denominazione ragione sociale
     * @param tipoPratica   descrizione della pratica
     * @param documento     contenuto del documento pratica
     * @param nomeFile      nome del file documento
     */
    public SoapTestResult notificaRicezionePratica(String codiceFiscale, String denominazione,
                                                   String tipoPratica, byte[] documento, String nomeFile) {
        SoapTestResult result = new SoapTestResult();

        if (!enabled) {
            log.info("[Client] Registro Imprese <-> SERVIZIO NON INTEGRATO (soap.demo.enabled=false)");
            result.setIntegrato(false);
            result.setMessaggio("Servizio non integrato (soap.demo.enabled=false)");
            return result;
        }

        SOAPConnection connection = null;
        try {
            MessageFactory mf = MessageFactory.newInstance(SOAPConstants.SOAP_1_1_PROTOCOL);
            SOAPMessage requestMsg = mf.createMessage();

            NotificaPraticaRequest richiesta = new NotificaPraticaRequest();
            richiesta.setCodiceFiscale(codiceFiscale);
            richiesta.setDenominazione(denominazione);
            richiesta.setTipoPratica(tipoPratica);
            richiesta.setNomeFileDocumento(nomeFile);
            richiesta.setDocumento(documento);
            result.setDocumentoInviatoBytes(documento != null ? documento.length : 0);

            SoapSupport.marshalIntoBody(richiesta, requestMsg);
            requestMsg.saveChanges();

            String requestXml = SoapSupport.toPrettyXml(requestMsg);
            result.setRequestXml(requestXml);
            log.info("[Client] SOAP notificaPratica (endpoint {}):\n{}", endpoint, requestXml);

            SOAPConnectionFactory scf = SOAPConnectionFactory.newInstance();
            connection = scf.createConnection();
            SOAPMessage responseMsg = connection.call(requestMsg, endpoint);

            String responseXml = SoapSupport.toPrettyXml(responseMsg);
            result.setResponseXml(responseXml);
            log.info("[Client] SOAP risposta:\n{}", responseXml);

            NotificaPraticaResponse risposta = SoapSupport.unmarshalBody(responseMsg, NotificaPraticaResponse.class);
            result.setEsitoRichiesta(risposta.getEsitoNotifica());
            result.setDettaglioEsito(risposta.getDettaglioEsito());

            if (risposta.getEsitoNotifica() != 0) {
                result.setMessaggio("Esito applicativo di errore dal servizio");
                log.warn("[Client] Esito errore {}: {}", risposta.getEsitoNotifica(), risposta.getDettaglioEsito());
                return result;
            }

            result.setAnnoProtocollo(risposta.getAnnoProtocollo());
            result.setNumeroProtocollo(risposta.getNumeroProtocollo());

            // estrazione ricevuta PER CID (stesso meccanismo della visura)
            String href = risposta.getRicevutaHref();
            if (href != null && href.startsWith(SoapSupport.CONTENT_ID_PREFIX)) {
                String cid = href.substring(SoapSupport.CONTENT_ID_PREFIX.length());
                AttachmentPart ricevuta = SoapSupport.findAttachmentByCid(responseMsg, cid);
                if (ricevuta != null) {
                    byte[] bytes = ricevuta.getRawContentBytes();
                    result.setVisuraCid(cid);
                    result.setVisuraBytes(bytes.length);
                    result.setVisuraPreview(new String(bytes, StandardCharsets.UTF_8));
                    result.setVisuraContent(bytes);
                    log.info("[Client] Ricevuta ritrovata per CID {} ({} byte)", cid, bytes.length);
                }
            }

            result.setMessaggio("OK");
            return result;

        } catch (Exception e) {
            log.error("[Client] Errore invocazione SOAP notificaPratica: {}", e.getMessage(), e);
            result.setEsitoRichiesta(500);
            result.setMessaggio(e.getClass().getSimpleName() + ": " + e.getMessage());
            return result;
        } finally {
            if (connection != null) {
                try {
                    connection.close();
                } catch (Exception ignore) {
                    // no-op
                }
            }
        }
    }
}
