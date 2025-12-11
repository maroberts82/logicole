package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.XmlAccessType;
import javax.xml.bind.annotation.XmlAccessorType;
import javax.xml.bind.annotation.XmlElement;
import javax.xml.bind.annotation.XmlType;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "DeviceClassRecordType", propOrder = {
        "deviceClsCode",
        "deviceClsText"
})
public class DeviceClassRecordType {

    @XmlElement(name = "DeviceClsCode", required = true)
    public String deviceClsCode;
    @XmlElement(name = "DeviceClsText", required = true)
    public String deviceClsText;
}
