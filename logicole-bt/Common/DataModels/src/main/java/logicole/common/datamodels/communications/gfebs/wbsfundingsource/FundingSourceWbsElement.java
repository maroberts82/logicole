package logicole.common.datamodels.communications.gfebs.wbsfundingsource;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "header",
        "responsibleCostCenter"
})
public class FundingSourceWbsElement {

    @XmlElement(name = "Header", namespace = "", required = true)
    public WbsElementHeader header;
    @XmlElement(name = "ResponsibleCostCenter", namespace = "", required = true)
    public List<ResponsibleCostCenter> responsibleCostCenter;
}