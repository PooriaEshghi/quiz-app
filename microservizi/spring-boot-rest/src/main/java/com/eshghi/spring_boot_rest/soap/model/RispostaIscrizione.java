package com.eshghi.spring_boot_rest.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Messaggio di risposta del servizio "richiestaIscrizione".
 *
 * <p>Mirror didattico dell'{@code IscrizioneImpresaRiSpcResponse}/{@code ComunicazioneREAResponse}
 * del client reale.</p>
 *
 * <ul>
 *   <li>{@link #esitoRichiesta} — {@code 0} = OK, {@code != 0} = errore applicativo
 *       (cfr. reale {@code esitoRichiesta != 0}).</li>
 *   <li>{@link #visuraHref} — riferimento XOP-like all'allegato "visura": vale {@code cid:<id>}.
 *       Il client toglie il prefisso {@code "cid:"} e cerca l'{@code AttachmentPart} per Content-Id
 *       (cfr. reale {@code substring(CONTENT_ID_PREFIX.length())} + {@code findAttachmentByCid}).</li>
 * </ul>
 */
@XmlRootElement(name = "rispostaIscrizione", namespace = RichiestaIscrizione.NS)
@XmlAccessorType(XmlAccessType.FIELD)
public class RispostaIscrizione {

    private int esitoRichiesta;
    private String dettaglioEsito;
    private String denominazione;
    private String numeroRea;
    private String annoProtocollo;
    private String numeroProtocollo;
    /** Riferimento all'allegato visura, formato {@code cid:<content-id>} (vuoto se assente). */
    private String visuraHref;

    public int getEsitoRichiesta() {
        return esitoRichiesta;
    }

    public void setEsitoRichiesta(int esitoRichiesta) {
        this.esitoRichiesta = esitoRichiesta;
    }

    public String getDettaglioEsito() {
        return dettaglioEsito;
    }

    public void setDettaglioEsito(String dettaglioEsito) {
        this.dettaglioEsito = dettaglioEsito;
    }

    public String getDenominazione() {
        return denominazione;
    }

    public void setDenominazione(String denominazione) {
        this.denominazione = denominazione;
    }

    public String getNumeroRea() {
        return numeroRea;
    }

    public void setNumeroRea(String numeroRea) {
        this.numeroRea = numeroRea;
    }

    public String getAnnoProtocollo() {
        return annoProtocollo;
    }

    public void setAnnoProtocollo(String annoProtocollo) {
        this.annoProtocollo = annoProtocollo;
    }

    public String getNumeroProtocollo() {
        return numeroProtocollo;
    }

    public void setNumeroProtocollo(String numeroProtocollo) {
        this.numeroProtocollo = numeroProtocollo;
    }

    public String getVisuraHref() {
        return visuraHref;
    }

    public void setVisuraHref(String visuraHref) {
        this.visuraHref = visuraHref;
    }
}
