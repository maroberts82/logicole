package logicole.common.datamodels.communications.gfebs.obligation;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "obligationHeader",
        "obligationDetails"
})
public class ObligationDocument {

    @XmlElement(name = "ObligationHeader", required = true)
    public ObligationHeader obligationHeader;
    @XmlElement(name = "ObligationDetails", required = true)
    public List<ObligationDetail> obligationDetails;
}