package logicole.common.datamodels.communications.gfebs.acknowledgement;

import javax.xml.bind.annotation.*;
import java.util.List;

/*
 *                                  4008/4011 - Acknowledgement
 * To use this class with com.fasterxml.jackson... you must create the XmlMapper object and
 * register a new JaxbAnnotationModule with the mapper object.
 *
 * There is convenience method getXmlMapper(boolean useSerializationIndentOutputFeature) in XmlDocumentUtil
 * that registers the JaxbAnnotationModule. When working with this class call the XmlDocumentUtil.getXmlMapper(...)
 * method to create a XmlMapper instance.
 *
 */

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "acknowledgementHeader",
        "acknowledgementDetail"
})
@XmlRootElement(name = "AcknowledgementDocument")
public class AcknowledgementDocument {

    @XmlElement(name = "AcknowledgementHeader", required = true)
    public AcknowledgementHeader acknowledgementHeader;
    @XmlElement(name = "AcknowledgementDetail", required = true)
    public List<AcknowledgementDetail> acknowledgementDetail;
}
