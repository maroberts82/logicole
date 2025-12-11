package logicole.common.datamodels.communications.iuidregistry;

import javax.xml.bind.annotation.*;
import java.util.List;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "", propOrder = {
        "batchLot",
        "currentPartNumber",
        "currentPartNumberEffectiveDate",
        "enterpriseIdentifier",
        "issuingAgencyCode",
        "manufacturerCode",
        "manufacturerIdentifier",
        "nationalStockNumber",
        "originalPartNumber",
        "serialNumber",
        "uid",
        "uidType",
        "warranty",
        "condition",
        "custody",
        "itemOwner",
        "mark",
        "specialToolingOrTestEquipment",
        "typeDesignation"
})
@XmlRootElement(name = "UidList")
public class UidList {

    @XmlElement(name = "BatchLot")
    public String batchLot;
    @XmlElement(name = "CurrentPartNumber")
    public String currentPartNumber;
    @XmlElement(name = "CurrentPartNumberEffectiveDate")
    public EffectiveDateType currentPartNumberEffectiveDate;
    @XmlElement(name = "EnterpriseIdentifier")
    public String enterpriseIdentifier;
    @XmlElement(name = "IssuingAgencyCode")
    public String issuingAgencyCode;
    @XmlElement(name = "ManufacturerCode")
    public String manufacturerCode;
    @XmlElement(name = "ManufacturerIdentifier")
    public String manufacturerIdentifier;
    @XmlElement(name = "NationalStockNumber")
    public String nationalStockNumber;
    @XmlElement(name = "OriginalPartNumber")
    public String originalPartNumber;
    @XmlElement(name = "SerialNumber")
    public String serialNumber;
    @XmlElement(name = "Uid", required = true)
    public String uid;
    @XmlElement(name = "UidType", required = true)
    @XmlSchemaType(name = "string")
    public UIDCodeType uidType;
    @XmlElement(name = "Warranty")
    @XmlSchemaType(name = "string")
    public YesOrNoType warranty;
    @XmlElement(name = "Condition")
    public List<ConditionType> condition;
    @XmlElement(name = "Custody")
    public CustodyType custody;
    @XmlElement(name = "ItemOwner")
    public ItemOwnerType itemOwner;
    @XmlElement(name = "Mark", required = true)
    public List<Mark> mark;
    @XmlElement(name = "SpecialToolingOrTestEquipment")
    public SpecialToolingOrTestEquipmentType specialToolingOrTestEquipment;
    @XmlElement(name = "TypeDesignation")
    public TypeDesignationType typeDesignation;
}