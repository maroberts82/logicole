package logicole.common.datamodels.communications.gfebs.assetmaster;

import logicole.common.datamodels.MonetaryValue;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "AssetMasterDetailType", propOrder = {
        "transactionCode",
        "transactionDate",
        "standardReferenceNumber",
        "transactionReasonTypeCode",
        "processIndicator",
        "endItemSerialNumber",
        "endItemID",
        "endItemIUID",
        "oldOrgIdEcn",
        "orgIdEcn",
        "oldSerialNumber",
        "serialNumber",
        "oldItemID",
        "itemID",
        "oldUIC",
        "uic",
        "oldOUID",
        "ouid",
        "oldIUID",
        "iuid",
        "oldLIN",
        "lin",
        "oldTradingPartner",
        "tradingPartner",
        "oldDODAAC",
        "dodaac",
        "oldCAGECode",
        "cageCode",
        "oldManufacturerPartNumber",
        "manufacturerPartNumber",
        "oldDeviceText",
        "deviceText",
        "acquisitionDate",
        "acquisitionCost",
        "accumulatedDepreciation",
        "usefulLife",
        "gfeIndicator",
        "custodialIndicator",
        "entityIndicator",
        "oldCostCenterIdentifier",
        "costCenterIdentifier",
        "oldOwnershipCode",
        "ownershipCode",
        "oldFederalSupplyClass",
        "federalSupplyClass",
        "shipDate",
        "receivingDODAAC",
        "oldLongDescription",
        "longDescription",
        "reversalTransactionIndicator"
})
public class AssetMasterDetailType {

    @XmlElement(name = "TransactionCode", required = true)
    public String transactionCode;
    @XmlElement(name = "TransactionDate", required = true)
    @XmlSchemaType(name = "date")
    public String transactionDate;
    @XmlElement(name = "StandardReferenceNumber", required = true)
    public String standardReferenceNumber;
    @XmlElement(name = "TransactionReasonTypeCode", required = true)
    public String transactionReasonTypeCode;
    @XmlElement(name = "ProcessIndicator", required = true)
    @XmlSchemaType(name = "token")
    public EProcessIndicatorType processIndicator;
    @XmlElement(name = "EndItemSerialNumber")
    public String endItemSerialNumber;
    @XmlElement(name = "EndItemID")
    public String endItemID;
    @XmlElement(name = "EndItemIUID")
    public String endItemIUID;
    @XmlElement(name = "OldOrgIdEcn")
    public String oldOrgIdEcn;
    @XmlElement(name = "OrgIdEcn", required = true)
    public String orgIdEcn;
    @XmlElement(name = "OldSerialNumber")
    public String oldSerialNumber;
    @XmlElement(name = "SerialNumber", required = true)
    public String serialNumber;
    @XmlElement(name = "OldItemID")
    public String oldItemID;
    @XmlElement(name = "ItemID", required = true)
    public String itemID;
    @XmlElement(name = "OldUIC")
    public String oldUIC;
    @XmlElement(name = "UIC", required = true)
    public String uic;
    @XmlElement(name = "OldOUID")
    public String oldOUID;
    @XmlElement(name = "OUID")
    public String ouid;
    @XmlElement(name = "OldIUID")
    public String oldIUID;
    @XmlElement(name = "IUID")
    public String iuid;
    @XmlElement(name = "OldLIN")
    public String oldLIN;
    @XmlElement(name = "LIN")
    public String lin;
    @XmlElement(name = "OldTradingPartner")
    public String oldTradingPartner;
    @XmlElement(name = "TradingPartner")
    public String tradingPartner;
    @XmlElement(name = "OldDODAAC")
    public String oldDODAAC;
    @XmlElement(name = "DODAAC", required = true)
    public String dodaac;
    @XmlElement(name = "OldCAGECode")
    public String oldCAGECode;
    @XmlElement(name = "CAGECode")
    public String cageCode;
    @XmlElement(name = "OldManufacturerPartNumber")
    public String oldManufacturerPartNumber;
    @XmlElement(name = "ManufacturerPartNumber")
    public String manufacturerPartNumber;
    @XmlElement(name = "OldDeviceText")
    public String oldDeviceText;
    @XmlElement(name = "DeviceText", required = true)
    public String deviceText;
    @XmlElement(name = "AcquisitionDate", required = true)
    @XmlSchemaType(name = "date")
    public String acquisitionDate;
    @XmlElement(name = "AcquisitionCost", required = true)
    public MonetaryValue acquisitionCost;
    @XmlElement(name = "AccumulatedDepreciation")
    public MonetaryValue accumulatedDepreciation;
    @XmlElement(name = "UsefulLife")
    public Integer usefulLife;
    @XmlElement(name = "GFEIndicator")
    public String gfeIndicator;
    @XmlElement(name = "CustodialIndicator")
    public String custodialIndicator;
    @XmlElement(name = "EntityIndicator")
    public String entityIndicator;
    @XmlElement(name = "OldCostCenterIdentifier")
    public String oldCostCenterIdentifier;
    @XmlElement(name = "CostCenterIdentifier", required = true)
    public String costCenterIdentifier;
    @XmlElement(name = "OldOwnershipCode")
    public String oldOwnershipCode;
    @XmlElement(name = "OwnershipCode", required = true)
    public String ownershipCode;
    @XmlElement(name = "OldFederalSupplyClass")
    public String oldFederalSupplyClass;
    @XmlElement(name = "FederalSupplyClass", required = true)
    public String federalSupplyClass;
    @XmlElement(name = "ShipDate")
    @XmlSchemaType(name = "date")
    public String shipDate;
    @XmlElement(name = "ReceivingDODAAC")
    public String receivingDODAAC;
    @XmlElement(name = "OldLongDescription")
    public String oldLongDescription;
    @XmlElement(name = "LongDescription")
    public String longDescription;
    @XmlElement(name = "ReversalTransactionIndicator")
    public String reversalTransactionIndicator;
}