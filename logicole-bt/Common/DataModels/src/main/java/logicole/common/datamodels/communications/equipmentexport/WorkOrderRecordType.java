package logicole.common.datamodels.communications.equipmentexport;

import logicole.common.datamodels.MonetaryValue;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "WorkOrderRecordType", propOrder = {
        "workOrderID",
        "sourceWorkOrderId",
        "woPriorityCd",
        "woCategoryCd",
        "woStatusCd",
        "qatid",
        "woRequesterName",
        "wopocPhoneID",
        "woRequestTime",
        "wopocName",
        "woOnsitInshpInd",
        "woCompletionTime",
        "woContractIndCd",
        "meid",
        "woFailureCd",
        "woSvcReqsterTx",
        "woTypeCd",
        "woNumberId",
        "woDownTmQty",
        "woDownTime",
        "woResponseTime",
        "procedureID",
        "procRevisionID",
        "woDeviceText",
        "woWorkLocTx",
        "woRequstrPhonID",
        "woContrRespnTim",
        "woCompInactInd",
        "woeLaborHourQty",
        "woeLaborCostAmt",
        "supplyCondCd",
        "womrlcAmt",
        "womelAmt",
        "maintAssmntTyCd",
        "wojmarTransmInd",
        "woNoteTx",
        "workOrderAdjunctData"
})
public class WorkOrderRecordType {

    @XmlElement(name = "WorkOrderID", required = true)
    public Long workOrderID;
    @XmlElement(name = "SourceWorkOrderId")
    public Long sourceWorkOrderId;
    @XmlElement(name = "WOPriorityCd")
    @XmlSchemaType(name = "unsignedShort")
    public Integer woPriorityCd;
    @XmlElement(name = "WOCategoryCd", required = true)
    public String woCategoryCd;
    @XmlElement(name = "WOStatusCd")
    public String woStatusCd;
    @XmlElement(name = "QATID")
    public String qatid;
    @XmlElement(name = "WORequesterName")
    public String woRequesterName;
    @XmlElement(name = "WOPOCPhoneID")
    public String wopocPhoneID;
    @XmlElement(name = "WORequestTime")
    @XmlSchemaType(name = "dateTime")
    public String woRequestTime;
    @XmlElement(name = "WOPOCName")
    public String wopocName;
    @XmlElement(name = "WOOnsitInshpInd")
    public String woOnsitInshpInd;
    @XmlElement(name = "WOCompletionTime")
    @XmlSchemaType(name = "dateTime")
    public String woCompletionTime;
    @XmlElement(name = "WOContractIndCd")
    public String woContractIndCd;
    @XmlElement(name = "MEID")
    public Long meid;
    @XmlElement(name = "WOFailureCd")
    @XmlSchemaType(name = "unsignedShort")
    public Integer woFailureCd;
    @XmlElement(name = "WOSvcReqsterTx")
    public String woSvcReqsterTx;
    @XmlElement(name = "WOTypeCd")
    @XmlSchemaType(name = "unsignedShort")
    public Integer woTypeCd;
    @XmlElement(name = "WONumberId", required = true)
    public String woNumberId;
    @XmlElement(name = "WODownTmQty")
    @XmlSchemaType(name = "unsignedInt")
    public Long woDownTmQty;
    @XmlElement(name = "WODownTime")
    @XmlSchemaType(name = "dateTime")
    public String woDownTime;
    @XmlElement(name = "WOResponseTime")
    public Float woResponseTime;
    @XmlElement(name = "ProcedureID")
    public String procedureID;
    @XmlElement(name = "ProcRevisionID")
    @XmlSchemaType(name = "unsignedShort")
    public Integer procRevisionID;
    @XmlElement(name = "WODeviceText")
    public String woDeviceText;
    @XmlElement(name = "WOWorkLocTx")
    public String woWorkLocTx;
    @XmlElement(name = "WORequstrPhonID")
    public String woRequstrPhonID;
    @XmlElement(name = "WOContrRespnTim")
    public Float woContrRespnTim;
    @XmlElement(name = "WOCompInactInd")
    public String woCompInactInd;
    @XmlElement(name = "WOELaborHourQty")
    public Float woeLaborHourQty;
    @XmlElement(name = "WOELaborCostAmt")
    public MonetaryValue woeLaborCostAmt;
    @XmlElement(name = "SupplyCondCd")
    public String supplyCondCd;
    @XmlElement(name = "WOMRLCAmt")
    public MonetaryValue womrlcAmt;
    @XmlElement(name = "WOMELAmt")
    public MonetaryValue womelAmt;
    @XmlElement(name = "MaintAssmntTyCd")
    @XmlSchemaType(name = "unsignedShort")
    public Integer maintAssmntTyCd;
    @XmlElement(name = "WOJMARTransmInd", required = true)
    public String wojmarTransmInd;
    @XmlElement(name = "WONoteTx")
    public String woNoteTx;
    @XmlElement(name = "WorkOrderAdjunctData", required = true)
    public WorkOrderAdjunctDataType workOrderAdjunctData;
}
