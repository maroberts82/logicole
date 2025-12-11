package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "MaintenanceIntrvlType", propOrder = {
        "miId",
        "miTypeCode",
        "mpId",
        "miInuseMonthQty",
        "miMobltyMonthQty",
        "miStoredMonthQty"
})
public class MaintenanceIntrvlType {

    @XmlElement(name = "MIId", required = true)
    public Long miId;
    @XmlElement(name = "MITypeCode", required = true)
    @XmlSchemaType(name = "nonNegativeInteger")
    public Integer miTypeCode;
    @XmlElement(name = "MPId", required = true)
    public Long mpId;
    @XmlElement(name = "MIInuseMonthQty")
    @XmlSchemaType(name = "nonNegativeInteger")
    public Integer miInuseMonthQty;
    @XmlElement(name = "MIMobltyMonthQty")
    @XmlSchemaType(name = "nonNegativeInteger")
    public Integer miMobltyMonthQty;
    @XmlElement(name = "MIStoredMonthQty")
    @XmlSchemaType(name = "nonNegativeInteger")
    public Integer miStoredMonthQty;
}
