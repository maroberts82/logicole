package logicole.common.datamodels.communications.equipmentexport;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "GenericPartRecordType", propOrder = {
        "workOrderID",
        "genPartSer",
        "genPartTx",
        "genPartQty",
        "genPartCostQty",
        "genPartDate",
        "partProviderID"
})
public class GenericPartRecordType {

    @XmlElement(name = "WorkOrderID", required = true)
    public Long workOrderID;
    @XmlElement(name = "GenPartSer", required = true)
    public Long genPartSer;
    @XmlElement(name = "GenPartTx")
    public String genPartTx;
    @XmlElement(name = "GenPartQty")
    @XmlSchemaType(name = "unsignedShort")
    public Integer genPartQty;
    @XmlElement(name = "GenPartCostQty")
    public Float genPartCostQty;
    @XmlElement(name = "GenPartDate", required = true)
    @XmlSchemaType(name = "dateTime")
    public String genPartDate;
    @XmlElement(name = "PartProviderID")
    @XmlSchemaType(name = "unsignedShort")
    public Integer partProviderID;
}
