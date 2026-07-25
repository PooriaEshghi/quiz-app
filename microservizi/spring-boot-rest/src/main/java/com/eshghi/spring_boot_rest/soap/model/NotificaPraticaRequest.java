package com.eshghi.spring_boot_rest.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Richiesta di "invio pratica alla Camera di Commercio" (notifica ricezione pratica).
 *
 * <p>Mirror didattico dell'{@code inviaComunicazioneREA} del client reale. Il documento della
 * pratica qui viaggia come <b>base64 nel body</b> ({@code byte[]} → {@code xsd:base64Binary}),
 * per essere facilmente inviabile da Postman con un solo XML. Nel reale il documento è un
 * allegato MTOM/XOP referenziato via Content-Id.</p>
 */
@XmlRootElement(name = "notificaPratica", namespace = RichiestaIscrizione.NS)
@XmlAccessorType(XmlAccessType.FIELD)
public class NotificaPraticaRequest {

    private String codiceFiscale;
    private String denominazione;
    private String tipoPratica;
    private String nomeFileDocumento;
    /** Contenuto del documento pratica (serializzato in base64 dentro il body SOAP). */
    private byte[] documento;

    public String getCodiceFiscale() {
        return codiceFiscale;
    }

    public void setCodiceFiscale(String codiceFiscale) {
        this.codiceFiscale = codiceFiscale;
    }

    public String getDenominazione() {
        return denominazione;
    }

    public void setDenominazione(String denominazione) {
        this.denominazione = denominazione;
    }

    public String getTipoPratica() {
        return tipoPratica;
    }

    public void setTipoPratica(String tipoPratica) {
        this.tipoPratica = tipoPratica;
    }

    public String getNomeFileDocumento() {
        return nomeFileDocumento;
    }

    public void setNomeFileDocumento(String nomeFileDocumento) {
        this.nomeFileDocumento = nomeFileDocumento;
    }

    public byte[] getDocumento() {
        return documento;
    }

    public void setDocumento(byte[] documento) {
        this.documento = documento;
    }
}
