package com.eshghi.spring_boot_rest.soap;

import com.eshghi.spring_boot_rest.soap.model.NotificaPraticaRequest;
import com.eshghi.spring_boot_rest.soap.model.NotificaPraticaResponse;
import com.eshghi.spring_boot_rest.soap.model.RichiestaIscrizione;
import com.eshghi.spring_boot_rest.soap.model.RispostaIscrizione;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import jakarta.xml.bind.Unmarshaller;
import jakarta.xml.soap.AttachmentPart;
import jakarta.xml.soap.SOAPBody;
import jakarta.xml.soap.SOAPException;
import jakarta.xml.soap.SOAPMessage;
import org.w3c.dom.Node;

import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.stream.StreamResult;
import java.io.StringWriter;
import java.util.Iterator;

/**
 * Helper SOAP/SAAJ condivisi tra client ({@link RegistroImpreseSoapClient}) e finto server
 * ({@link RegistroImpreseFakeEndpoint}).
 *
 * <p>Riproduce in piccolo i meccanismi del client reale {@code RegistroImpreseWebServiceClient}:
 * {@code JAXBContext} statico riusato, marshalling del root JAXB nel {@code <soap:Body>},
 * costante {@code CONTENT_ID_PREFIX = "cid:"} e ricerca allegato per Content-Id.</p>
 */
final class SoapSupport {

    /** cfr. reale: {@code CONTENT_ID_PREFIX = "cid:"} (usato per gli href XOP). */
    static final String CONTENT_ID_PREFIX = "cid:";

    /** [PATTERN SOAP] Un JAXBContext, statico, riusato (la creazione è costosa). */
    static final JAXBContext JAXB;

    static {
        try {
            JAXB = JAXBContext.newInstance(
                    RichiestaIscrizione.class, RispostaIscrizione.class,
                    NotificaPraticaRequest.class, NotificaPraticaResponse.class);
        } catch (JAXBException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private SoapSupport() {
    }

    /** [PATTERN SOAP] Marshalling del root JAXB direttamente dentro il SOAP body. */
    static void marshalIntoBody(Object jaxbRoot, SOAPMessage msg) throws JAXBException, SOAPException {
        Marshaller m = JAXB.createMarshaller();
        m.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, false);
        m.marshal(jaxbRoot, msg.getSOAPBody());
    }

    /** Unmarshal del primo elemento del SOAP body nel tipo atteso. */
    @SuppressWarnings("unchecked")
    static <T> T unmarshalBody(SOAPMessage msg, Class<T> type) throws JAXBException, SOAPException {
        Node first = firstElement(msg.getSOAPBody());
        if (first == null) {
            throw new IllegalStateException("SOAP body senza elementi");
        }
        Unmarshaller u = JAXB.createUnmarshaller();
        Object value = u.unmarshal(first);
        return (T) value;
    }

    /** Primo nodo ELEMENT figlio del body (salta eventuali text node di formattazione). */
    static Node firstElement(SOAPBody body) {
        Node n = body.getFirstChild();
        while (n != null && n.getNodeType() != Node.ELEMENT_NODE) {
            n = n.getNextSibling();
        }
        return n;
    }

    /** Serializza il SOLO envelope SOAP (senza le parti MIME degli allegati) in XML leggibile. */
    static String toPrettyXml(SOAPMessage msg) {
        try {
            Transformer t = TransformerFactory.newInstance().newTransformer();
            t.setOutputProperty(OutputKeys.INDENT, "yes");
            t.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");
            StringWriter sw = new StringWriter();
            t.transform(msg.getSOAPPart().getContent(), new StreamResult(sw));
            return sw.toString();
        } catch (Exception e) {
            return "<errore-serializzazione: " + e.getMessage() + ">";
        }
    }

    /**
     * [PATTERN SOAP] Ritrova un {@link AttachmentPart} nella risposta a partire dal suo Content-Id.
     * cfr. reale {@code findAttachmentByCid}: si usa {@code contains} perché il Content-Id può
     * essere restituito con o senza le parentesi angolari ({@code <id>}).
     */
    static AttachmentPart findAttachmentByCid(SOAPMessage msg, String cid) throws SOAPException {
        Iterator<AttachmentPart> it = msg.getAttachments();
        while (it.hasNext()) {
            AttachmentPart att = it.next();
            String contentId = att.getContentId();
            if (contentId != null && contentId.contains(cid)) {
                return att;
            }
        }
        return null;
    }
}
