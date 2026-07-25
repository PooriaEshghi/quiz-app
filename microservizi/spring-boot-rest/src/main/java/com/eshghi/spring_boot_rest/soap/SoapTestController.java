package com.eshghi.spring_boot_rest.soap;

import com.eshghi.spring_boot_rest.soap.dto.SoapTestResult;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

/**
 * Endpoint di trigger per il test SOAP in locale.
 *
 * <p>Esempi:</p>
 * <pre>
 *   GET /soap-test?cf=RSSMRA80A01H501U   → caso valido (esito 0, protocollo, visura)
 *   GET /soap-test?cf=ERRORE             → caso errore simulato (esito 99)
 * </pre>
 */
@RestController
public class SoapTestController {

    private final RegistroImpreseSoapClient soapClient;

    public SoapTestController(RegistroImpreseSoapClient soapClient) {
        this.soapClient = soapClient;
    }

    @GetMapping("/soap-test")
    public SoapTestResult test(@RequestParam(name = "cf", defaultValue = "RSSMRA80A01H501U") String cf) {
        return soapClient.richiestaIscrizione(cf);
    }

    /**
     * Invio pratica alla Camera di Commercio (operazione notificaPratica).
     * Sintetizza un finto documento e lo invia; ritorna esito, protocollo e ricevuta (per CID).
     *
     * <pre>
     *   GET /soap-test/notifica?cf=RSSMRA80A01H501U&amp;tipo=SCIA%20apertura%20cinema
     *   GET /soap-test/notifica?cf=ERRORE
     * </pre>
     */
    @GetMapping("/soap-test/notifica")
    public SoapTestResult notifica(
            @RequestParam(name = "cf", defaultValue = "RSSMRA80A01H501U") String cf,
            @RequestParam(name = "denominazione", defaultValue = "ACME Cinema S.r.l.") String denominazione,
            @RequestParam(name = "tipo", defaultValue = "SCIA apertura sala cinematografica") String tipoPratica) {

        byte[] documento = ("%PDF-1.4 (demo) MODELLO ATTIVITA - pratica '" + tipoPratica
                + "' per " + cf + " - " + denominazione).getBytes(StandardCharsets.UTF_8);
        String nomeFile = cf + "-modelloAttivita.pdf";
        return soapClient.notificaRicezionePratica(cf, denominazione, tipoPratica, documento, nomeFile);
    }

    /**
     * Invia la pratica e restituisce la RICEVUTA come file binario (estratta per CID dalla
     * risposta SOAP multipart). Utile per scaricare l'allegato direttamente dal browser/Postman.
     *
     * <pre>GET /soap-test/ricevuta?cf=RSSMRA80A01H501U</pre>
     */
    @GetMapping("/soap-test/ricevuta")
    public ResponseEntity<byte[]> ricevuta(
            @RequestParam(name = "cf", defaultValue = "RSSMRA80A01H501U") String cf,
            @RequestParam(name = "denominazione", defaultValue = "ACME Cinema S.r.l.") String denominazione,
            @RequestParam(name = "tipo", defaultValue = "SCIA apertura sala cinematografica") String tipoPratica) {

        byte[] documento = ("%PDF-1.4 (demo) MODELLO ATTIVITA - pratica '" + tipoPratica
                + "' per " + cf + " - " + denominazione).getBytes(StandardCharsets.UTF_8);
        SoapTestResult r = soapClient.notificaRicezionePratica(cf, denominazione, tipoPratica, documento, cf + "-modelloAttivita.pdf");

        if (r.getVisuraContent() == null) {
            // servizio non integrato, errore applicativo o allegato assente
            String msg = "Nessuna ricevuta disponibile (esito=" + r.getEsitoRichiesta()
                    + ", messaggio=" + r.getMessaggio() + ")";
            return ResponseEntity.unprocessableEntity()
                    .contentType(MediaType.TEXT_PLAIN)
                    .body(msg.getBytes(StandardCharsets.UTF_8));
        }

        String fileName = "ricevuta-" + r.getNumeroProtocollo() + ".pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + fileName + "\"")
                .body(r.getVisuraContent());
    }
}
