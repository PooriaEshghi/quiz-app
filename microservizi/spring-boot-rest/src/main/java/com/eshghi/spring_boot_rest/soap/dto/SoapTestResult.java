package com.eshghi.spring_boot_rest.soap.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * DTO di ritorno del test SOAP (serializzato in JSON dal {@code SoapTestController}).
 * Raccoglie tutto ciò che serve per "vedere" cosa è successo nella chiamata SOAP.
 */
public class SoapTestResult {

    /** false quando {@code soap.demo.enabled=false} (mirror dell'interruttore d'ambiente reale). */
    private boolean integrato = true;
    private String messaggio;

    /** XML SOAP di richiesta e risposta (leggibili). */
    private String requestXml;
    private String responseXml;

    private int esitoRichiesta;
    private String dettaglioEsito;
    private String denominazione;
    private String numeroRea;
    private String annoProtocollo;
    private String numeroProtocollo;

    /** Byte del documento pratica inviato (solo per l'operazione di notifica/invio pratica). */
    private int documentoInviatoBytes;

    /** Content-Id dell'allegato ritrovato nella risposta (visura o ricevuta). */
    private String visuraCid;
    /** Dimensione in byte dell'allegato estratto per CID. */
    private int visuraBytes;
    /** Anteprima testuale dei primi byte dell'allegato. */
    private String visuraPreview;
    /** Contenuto binario dell'allegato estratto per CID (non serializzato in JSON). */
    @JsonIgnore
    private byte[] visuraContent;

    public boolean isIntegrato() {
        return integrato;
    }

    public void setIntegrato(boolean integrato) {
        this.integrato = integrato;
    }

    public String getMessaggio() {
        return messaggio;
    }

    public void setMessaggio(String messaggio) {
        this.messaggio = messaggio;
    }

    public String getRequestXml() {
        return requestXml;
    }

    public void setRequestXml(String requestXml) {
        this.requestXml = requestXml;
    }

    public String getResponseXml() {
        return responseXml;
    }

    public void setResponseXml(String responseXml) {
        this.responseXml = responseXml;
    }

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

    public int getDocumentoInviatoBytes() {
        return documentoInviatoBytes;
    }

    public void setDocumentoInviatoBytes(int documentoInviatoBytes) {
        this.documentoInviatoBytes = documentoInviatoBytes;
    }

    public String getVisuraCid() {
        return visuraCid;
    }

    public void setVisuraCid(String visuraCid) {
        this.visuraCid = visuraCid;
    }

    public int getVisuraBytes() {
        return visuraBytes;
    }

    public void setVisuraBytes(int visuraBytes) {
        this.visuraBytes = visuraBytes;
    }

    public String getVisuraPreview() {
        return visuraPreview;
    }

    public void setVisuraPreview(String visuraPreview) {
        this.visuraPreview = visuraPreview;
    }

    public byte[] getVisuraContent() {
        return visuraContent;
    }

    public void setVisuraContent(byte[] visuraContent) {
        this.visuraContent = visuraContent;
    }
}
