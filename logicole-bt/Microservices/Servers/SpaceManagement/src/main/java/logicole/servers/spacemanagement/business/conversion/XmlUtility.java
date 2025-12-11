package logicole.servers.spacemanagement.business.conversion;

import org.w3c.dom.Document;

import javax.xml.XMLConstants;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerException;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;

public class XmlUtility {
    private XmlUtility() {

    }

    public static String formatXmlDocument(Document doc) throws TransformerException {
        TransformerFactory transformerFactory = TransformerFactory.newInstance();
        transformerFactory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        Transformer transformer = transformerFactory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.METHOD, "xml");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "3");
        StringWriter sw = new StringWriter();
        DOMSource source = new DOMSource(doc);
        transformer.transform(source, new StreamResult(sw));
        return sw.toString();
    }

    public static void saveXmlDocument(String contents, File svgFile) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(svgFile);
             Writer w = new OutputStreamWriter(fos, StandardCharsets.UTF_8)) {
            w.write(contents);
            w.flush();
        }
    }
}
