package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "DeviceRecordType", propOrder = {
        "deviceCd",
        "deviceText",
        "rltRiskLevelCd",
        "specialtyCode",
        "deviceClsCode",
        "deviceAccntblCd",
        "devcMaintReqrCd",
        "fedrlSuplCode",
        "devcLfExpctnQty"
})
public class DeviceRecordType {

    @XmlElement(name = "DeviceCd", required = true)
    public String deviceCd;
    @XmlElement(name = "DeviceText", required = true)
    public String deviceText;
    @XmlElement(name = "RLTRiskLevelCd")
    @XmlSchemaType(name = "unsignedShort")
    public Integer rltRiskLevelCd;
    @XmlElement(name = "SpecialtyCode")
    public String specialtyCode;
    @XmlElement(name = "DeviceClsCode", required = true)
    public String deviceClsCode;
    @XmlElement(name = "DeviceAccntblCd", required = true)
    public String deviceAccntblCd;
    @XmlElement(name = "DevcMaintReqrCd", required = true)
    public String devcMaintReqrCd;
    @XmlElement(name = "FedrlSuplCode")
    public String fedrlSuplCode;
    @XmlElement(name = "DevcLfExpctnQty")
    @XmlSchemaType(name = "unsignedInt")
    public Long devcLfExpctnQty;
}
