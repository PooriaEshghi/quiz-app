package com.eshghi.spring_boot_rest.soap.model;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlRootElement;

/**
 * Messaggio di richiesta del servizio "richiestaIscrizione".
 *
 * <p>Mirror didattico dell'{@code IscrizioneImpresaRiSpcRequest} usato nel client reale
 * {@code RegistroImpreseWebServiceClient}. Il {@code namespace} è di fantasia ma deve
 * coincidere con il {@code QName} usato lato client/server.</p>
 */
@XmlRootElement(name = "richiestaIscrizione", namespace = RichiestaIscrizione.NS)
@XmlAccessorType(XmlAccessType.FIELD)
public class RichiestaIscrizione {

    /** Namespace comune a richiesta e risposta. */
    public static final String NS = "http://demo.infocamere.local/";

    private String codiceFiscale;

    public RichiestaIscrizione() {
    }

    public RichiestaIscrizione(String codiceFiscale) {
        this.codiceFiscale = codiceFiscale;
    }

    public String getCodiceFiscale() {
        return codiceFiscale;
    }

    public void setCodiceFiscale(String codiceFiscale) {
        this.codiceFiscale = codiceFiscale;
    }
}
