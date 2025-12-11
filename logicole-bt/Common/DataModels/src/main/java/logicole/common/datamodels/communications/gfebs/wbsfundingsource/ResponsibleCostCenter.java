package logicole.common.datamodels.communications.gfebs.wbsfundingsource;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "header",
        "detail"
})
public class ResponsibleCostCenter {

    @XmlElement(name = "Header", namespace = "", required = true)
    public ResponsibleCostCenterHeader header;
    @XmlElement(name = "Detail", namespace = "", required = true)
    public List<ResponsibleCostCenterDetail> detail;
}
