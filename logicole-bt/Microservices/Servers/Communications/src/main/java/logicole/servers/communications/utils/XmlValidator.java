package logicole.servers.communications.utils;

import logicole.common.general.logging.ILogger;
import logicole.common.general.util.FileUtil;
import org.xml.sax.SAXException;
import org.xml.sax.SAXNotRecognizedException;
import org.xml.sax.SAXNotSupportedException;

import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.net.URL;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.xml.XMLConstants;
import javax.xml.transform.stream.StreamSource;
import javax.xml.validation.Schema;
import javax.xml.validation.SchemaFactory;
import javax.xml.validation.Validator;

@ApplicationScoped
public class XmlValidator {
    public static final String ATS_EQUIPMENT_IDENTIFICATION_ACK_XSD = "XmlSchemas/asset_tracking/ATS_Equipment_Identification_Ack.xsd";
    public static final String ATS_EQUIPMENT_LOCATION_XSD = "XmlSchemas/asset_tracking/ATS_Equipment_Location.xsd";
    public static final String DMLSS_EQUIPMENT_IDENTIFICATION_XSD = "XmlSchemas/asset_tracking/Dmlss_Equip_Identification.xsd";
    public static final String COBIE_XSD = "XmlSchemas/COBIE/Cobie-1.0.xsd";
    public static final String COBIE_WORKBOOK_XSD = "XmlSchemas/COBIE/CobieWorkBook-1.0.xsd";
    public static final String COBIE_OFFICE_DOCUMENT_SETTINGS_XSD = "XmlSchemas/COBIE/CobieOfficeDocumentSettings-1.0.xsd";
    public static final String DAASC_ROUTE_XSD = "XmlSchemas/DAASC/daasc_route.xsd";
    public static final String E_COMMERCE_LONG_NOMENCLATURE_XSD = "XmlSchemas/E-Commerce/LongNomenclature-1.0.xsd";
    public static final String E_COMMERCE_DAASC_ENVELOPE_XSD = "XmlSchemas/E-Commerce/DaascEnvelope.xsd";
    public static final String E_COMMERCE_MILSTRIP_XSD = "XmlSchemas/E-Commerce/Milstrip-1.0.xsd";
    public static final String E_COMMERCE_PUSH_PACKAGE_XSD = "XmlSchemas/E-Commerce/PushPackage-1.0.xsd";
    public static final String E_COMMERCE_QC_ALERT_XSD = "XmlSchemas/E-Commerce/QCAlert-1.0.xsd";
    public static final String E_COMMERCE_STANDARD_TYPES_XSD = "XmlSchemas/E-Commerce/StandardTypes-1.0.xsd";
    public static final String E_COMMERCE_STOCKLIST_XSD = "XmlSchemas/E-Commerce/StockList-1.0.xsd";
    public static final String E_COMMERCE_SUBSTITUTE_XSD = "XmlSchemas/E-Commerce/Substitute-1.0.xsd";
    public static final String E_COMMERCE_XML_INTERFACE_DOCUMENT_XSD = "XmlSchemas/E-Commerce/XmlInterfaceDocument-1.0.xsd";
    public static final String EQUIPMENT_EXPORT_XSD = "XmlSchemas/equipment_export_import/equipment_export.xsd";
    public static final String EQUIPMENT_WORK_ORDER_STATUS_XSD = "XmlSchemas/equipment_export_import/work_order_status.xsd";
    public static final String GFEBS_2064_COST_ALLOCATION_XSD = "XmlSchemas/GFEBS/2064_COST_ALLOCATION.xsd";
    public static final String GFEBS_2090_PURCHASE_REQUISITION = "XmlSchemas/GFEBS/2090_PURCHASE_REQUISITION.xsd";
    public static final String GFEBS_2091_PURCHASE_ORDER_XSD = "XmlSchemas/GFEBS/2091_PURCHASE_ORDER.xsd";
    public static final String GFEBS_2128_OBLIGATION_XSD = "XmlSchemas/GFEBS/2128_OBLIGATION.xsd";
    public static final String GFEBS_2494_FUNDING_SOURCE_XSD = "XmlSchemas/GFEBS/2494_FUNDING_SOURCE.xsd";
    public static final String GFEBS_2503_ASSET_MASTER_XSD = "XmlSchemas/GFEBS/2503_ASSET_MASTER.xsd";
    public static final String GFEBS_4008_4011_ACKNOWLEDGEMENT_XSD = "XmlSchemas/GFEBS/4008_4011_ACKNOWLEDGEMENT.xsd";
    public static final String UID_SCHEMA_SCHEMA_XSD = "XmlSchemas/IUID/UID_Schema_V5.1.1.xsd";
    public static final String MAXIMO_XSD = "XmlSchemas/MAXIMO/Maximo.xsd";

    private static final String SCHEMA_LANGUAGE = "http://www.w3.org/2001/XMLSchema";
    private final AtomicReference<Schema> schemaRef = new AtomicReference<>();

    @Inject
    private FileUtil fileUtil;

    @Inject
    private ILogger logger;

    public void parseSchema(String schemaFileName) throws SAXException {
        URL xsdUrl = getXsdResourceURL(schemaFileName);

        if (xsdUrl == null) {
            throw new SAXException(String.format("Unable to get the URL for xsd - %s", schemaFileName));
        }

        final SchemaFactory schemaFactory = SchemaFactory.newInstance(SCHEMA_LANGUAGE);
        final Schema schema = schemaFactory.newSchema(xsdUrl);
        this.schemaRef.set(schema);
    }

    public boolean validate(final String schemaFileName, final String inXml) throws IOException, SAXException {
        parseSchema(schemaFileName);
        return validate(inXml);
    }

    public boolean validate(final String schemaFileName, final InputStream inXml) throws SAXException, IOException {
        parseSchema(schemaFileName);
        return validate(inXml);
    }

    public Validator getValidator() {
        final Schema schema = this.schemaRef.get();
        final Validator validator = schema.newValidator();

        try {
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_DTD, "");
            validator.setProperty(XMLConstants.ACCESS_EXTERNAL_SCHEMA, "");
        } catch (SAXNotRecognizedException | SAXNotSupportedException e) {
            logger.warn("Ignoring SAX exception when denying access to external DTD/Schemas.");
        }

        return validator;
    }

    public boolean validate(final InputStream inXml) throws SAXException, IOException {
        boolean valid = true;

        getValidator().validate(new StreamSource(inXml));

        return valid;
    }

    public boolean validate(final String inXml) throws IOException, SAXException {
        boolean valid = true;

        getValidator().validate(new StreamSource(new StringReader(inXml)));

        return valid;
    }

    private URL getXsdResourceURL(String xsd) {
        URL xsdUrl = fileUtil.getClasspathUrl(xsd);

        if (xsdUrl == null) {
            xsdUrl = getClass().getResource(xsd);
        }
        if (xsdUrl == null) {
            ClassLoader classLoader =
                Objects.requireNonNull(XmlValidator.class.getClassLoader(), "ClassLoader is null");
            xsdUrl = classLoader.getResource(xsd);
        }

        return xsdUrl;
    }
}
