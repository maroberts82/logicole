package logicole.common.datamodels.communications.gfebs.obligation;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

/*
 *                                     2128 - Obligation
 * To use this class with com.fasterxml.jackson... you must create the XmlMapper object and
 * register a new JaxbAnnotationModule with the mapper object.
 *
 * There is convenience method getXmlMapper(boolean useSerializationIndentOutputFeature) in XmlDocumentUtil
 * that registers the JaxbAnnotationModule. When working with this class call the XmlDocumentUtil.getXmlMapper(...)
 * method to create a XmlMapper instance.
 *
 */

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ObligationsType", propOrder = {
        "obligationDocument"
})
public class ObligationDocumentType {

    @XmlElement(name = "ObligationDocument", required = true)
    public ObligationDocument obligationDocument;
}