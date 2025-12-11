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
        "mark",
        "typeDesignation"
})
@XmlRootElement(name = "EmbeddedList")
public class EmbeddedList {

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
    @XmlElement(name = "Mark", required = true)
    public List<Mark> mark;
    @XmlElement(name = "TypeDesignation")
    public TypeDesignationType typeDesignation;
}