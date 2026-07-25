package com.eshghi.spring_boot_rest.soap;

import com.eshghi.spring_boot_rest.soap.model.NotificaPraticaRequest;
import com.eshghi.spring_boot_rest.soap.model.NotificaPraticaResponse;
import com.eshghi.spring_boot_rest.soap.model.RichiestaIscrizione;
import com.eshghi.spring_boot_rest.soap.model.RispostaIscrizione;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.xml.soap.AttachmentPart;
import jakarta.xml.soap.MessageFactory;
import jakarta.xml.soap.MimeHeader;
import jakarta.xml.soap.MimeHeaders;
import jakarta.xml.soap.SOAPConstants;
import jakarta.xml.soap.SOAPMessage;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;
import org.w3c.dom.Node;

import java.io.ByteArrayInputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.UUID;

/**
 * Finto server SOAP che simula InfoCamere, tutto in locale.
 *
 * <p>Un solo endpoint {@value #PATH} che smista per nome dell'elemento radice del body
 * (come un vero servizio SOAP multi-operazione):</p>
 * <ul>
 *   <li>{@code richiestaIscrizione} → interroga il RI (risposta con visura via CID);</li>
 *   <li>{@code notificaPratica} → "invia pratica alla Camera di Commercio": protocolla e
 *       restituisce una ricevuta come allegato via CID.</li>
 * </ul>
 *
 * <p>Caso di errore simulabile in entrambe: {@code codiceFiscale == "ERRORE"}.</p>
 */
@RestController
@Slf4j
public class RegistroImpreseFakeEndpoint {

    public static final String PATH = "/ws/ProtocolloSUAPWS";

    @PostMapping(PATH)
    public void handle(HttpServletRequest request, HttpServletResponse httpResponse) throws Exception {

        // 1) Ricostruisce gli header MIME dalla request (il Content-Type porta boundary/start per SwA)
        MimeHeaders mimeHeaders = new MimeHeaders();
        Enumeration<String> names = request.getHeaderNames();
        while (names.hasMoreElements()) {
            String name = names.nextElement();
            Enumeration<String> values = request.getHeaders(name);
            while (values.hasMoreElements()) {
                mimeHeaders.addHeader(name, values.nextElement());
            }
        }

        // 2) Parsa il SOAPMessage in ingresso (SAAJ gestisce sia text/xml sia multipart/related)
        MessageFactory mf = MessageFactory.newInstance(SOAPConstants.SOAP_1_1_PROTOCOL);
        SOAPMessage requestMsg = mf.createMessage(mimeHeaders, request.getInputStream());
        log.info("[FakeServer] SOAP richiesta:\n{}", SoapSupport.toPrettyXml(requestMsg));

        // 3) Smista in base al nome dell'elemento radice del body
        Node root = SoapSupport.firstElement(requestMsg.getSOAPBody());
        String operazione = root != null ? root.getLocalName() : null;
        log.info("[FakeServer] Operazione richiesta: {}", operazione);

        SOAPMessage responseMsg;
        if ("richiestaIscrizione".equals(operazione)) {
            responseMsg = handleRichiestaIscrizione(mf, requestMsg);
        } else if ("notificaPratica".equals(operazione)) {
            responseMsg = handleNotificaPratica(mf, requestMsg);
        } else {
            httpResponse.sendError(HttpServletResponse.SC_BAD_REQUEST, "Operazione SOAP non riconosciuta: " + operazione);
            return;
        }

        responseMsg.saveChanges();
        log.info("[FakeServer] SOAP risposta:\n{}", SoapSupport.toPrettyXml(responseMsg));

        // 4) Scrive la risposta copiando gli header MIME calcolati da SAAJ (Content-Type incluso)
        httpResponse.setStatus(HttpServletResponse.SC_OK);
        Iterator<MimeHeader> respHeaders = responseMsg.getMimeHeaders().getAllHeaders();
        while (respHeaders.hasNext()) {
            MimeHeader h = respHeaders.next();
            httpResponse.setHeader(h.getName(), h.getValue());
        }
        try (OutputStream os = httpResponse.getOutputStream()) {
            responseMsg.writeTo(os);
        }
    }

    /** Operazione "richiestaIscrizione": risposta con dati impresa + visura (allegato via CID). */
    private SOAPMessage handleRichiestaIscrizione(MessageFactory mf, SOAPMessage requestMsg) throws Exception {
        RichiestaIscrizione richiesta = SoapSupport.unmarshalBody(requestMsg, RichiestaIscrizione.class);
        String cf = richiesta.getCodiceFiscale();
        log.info("[FakeServer] richiestaIscrizione cf={}", cf);

        SOAPMessage responseMsg = mf.createMessage();
        RispostaIscrizione risposta = new RispostaIscrizione();

        if ("ERRORE".equalsIgnoreCase(cf)) {
            risposta.setEsitoRichiesta(99);
            risposta.setDettaglioEsito("Codice fiscale non valido o impresa non trovata (simulato)");
            SoapSupport.marshalIntoBody(risposta, responseMsg);
            return responseMsg;
        }

        risposta.setEsitoRichiesta(0);
        risposta.setDenominazione("ACME Cinema S.r.l.");
        risposta.setNumeroRea("RM-1234567");
        risposta.setAnnoProtocollo("2026");
        risposta.setNumeroProtocollo("0000042-" + cf);

        String visuraCid = UUID.randomUUID().toString();
        risposta.setVisuraHref(SoapSupport.CONTENT_ID_PREFIX + visuraCid);
        SoapSupport.marshalIntoBody(risposta, responseMsg);

        byte[] visura = ("%PDF-1.4 (finta) VISURA CAMERALE per " + cf
                + " - " + risposta.getDenominazione()
                + " - REA " + risposta.getNumeroRea()).getBytes(StandardCharsets.UTF_8);
        AttachmentPart att = responseMsg.createAttachmentPart();
        att.setContentId(visuraCid);
        att.setRawContent(new ByteArrayInputStream(visura), "application/pdf");
        responseMsg.addAttachmentPart(att);
        log.info("[FakeServer] richiestaIscrizione OK, visura cid={} ({} byte)", visuraCid, visura.length);
        return responseMsg;
    }

    /**
     * Operazione "notificaPratica" (invio pratica alla Camera di Commercio).
     * Protocolla la pratica e restituisce una ricevuta come allegato via CID.
     */
    private SOAPMessage handleNotificaPratica(MessageFactory mf, SOAPMessage requestMsg) throws Exception {
        NotificaPraticaRequest richiesta = SoapSupport.unmarshalBody(requestMsg, NotificaPraticaRequest.class);
        String cf = richiesta.getCodiceFiscale();
        int docLen = richiesta.getDocumento() != null ? richiesta.getDocumento().length : 0;
        log.info("[FakeServer] notificaPratica cf={} denom='{}' tipo='{}' documento='{}' ({} byte)",
                cf, richiesta.getDenominazione(), richiesta.getTipoPratica(), richiesta.getNomeFileDocumento(), docLen);

        SOAPMessage responseMsg = mf.createMessage();
        NotificaPraticaResponse risposta = new NotificaPraticaResponse();

        if ("ERRORE".equalsIgnoreCase(cf)) {
            risposta.setEsitoNotifica(99);
            risposta.setDettaglioEsito("Impresa non registrabile: dati non congrui (simulato)");
            SoapSupport.marshalIntoBody(risposta, responseMsg);
            return responseMsg;
        }
        if (docLen == 0) {
            risposta.setEsitoNotifica(88);
            risposta.setDettaglioEsito("Documento pratica mancante");
            SoapSupport.marshalIntoBody(risposta, responseMsg);
            return responseMsg;
        }

        risposta.setEsitoNotifica(0);
        risposta.setAnnoProtocollo("2026");
        risposta.setNumeroProtocollo("RI-0009999-" + cf);

        String ricevutaCid = UUID.randomUUID().toString();
        risposta.setRicevutaHref(SoapSupport.CONTENT_ID_PREFIX + ricevutaCid);
        SoapSupport.marshalIntoBody(risposta, responseMsg);

        byte[] ricevuta = ("%PDF-1.4 (finta) RICEVUTA PROTOCOLLO RI per " + cf
                + " - pratica '" + richiesta.getTipoPratica() + "'"
                + " - protocollo " + risposta.getNumeroProtocollo() + "/" + risposta.getAnnoProtocollo()
                + " - documento ricevuto: " + docLen + " byte").getBytes(StandardCharsets.UTF_8);
        AttachmentPart att = responseMsg.createAttachmentPart();
        att.setContentId(ricevutaCid);
        att.setRawContent(new ByteArrayInputStream(ricevuta), "application/pdf");
        responseMsg.addAttachmentPart(att);
        log.info("[FakeServer] notificaPratica OK, protocollo {}/{}, ricevuta cid={} ({} byte)",
                risposta.getNumeroProtocollo(), risposta.getAnnoProtocollo(), ricevutaCid, ricevuta.length);
        return responseMsg;
    }
}
