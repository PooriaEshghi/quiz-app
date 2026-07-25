package com.eshghi.spring_boot_rest.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Risposta all'invio pratica: esito, protocollo assegnato e riferimento alla ricevuta
 * (allegato via Content-Id, come la visura in {@link RispostaIscrizione}).
 */
@XmlRootElement(name = "notificaPraticaResponse", namespace = RichiestaIscrizione.NS)
@XmlAccessorType(XmlAccessType.FIELD)
public class NotificaPraticaResponse {

    /** {@code 0} = OK, {@code != 0} = errore applicativo. */
    private int esitoNotifica;
    private String dettaglioEsito;
    private String annoProtocollo;
    private String numeroProtocollo;
    /** Riferimento alla ricevuta protocollo, formato {@code cid:<content-id>} (vuoto se assente). */
    private String ricevutaHref;

    public int getEsitoNotifica() {
        return esitoNotifica;
    }

    public void setEsitoNotifica(int esitoNotifica) {
        this.esitoNotifica = esitoNotifica;
    }

    public String getDettaglioEsito() {
        return dettaglioEsito;
    }

    public void setDettaglioEsito(String dettaglioEsito) {
        this.dettaglioEsito = dettaglioEsito;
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

    public String getRicevutaHref() {
        return ricevutaHref;
    }

    public void setRicevutaHref(String ricevutaHref) {
        this.ricevutaHref = ricevutaHref;
    }
}
