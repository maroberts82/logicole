package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "ExternalOrgRecordType", propOrder = {
        "extOrgSerial",
        "orgName"
})
public class ExternalOrgRecordType {

    @XmlElement(name = "ExtOrgSerial", required = true)
    public Long extOrgSerial;
    @XmlElement(name = "OrgName", required = true)
    public String orgName;
}
