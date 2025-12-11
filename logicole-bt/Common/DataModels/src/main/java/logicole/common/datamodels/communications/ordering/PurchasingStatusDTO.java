package logicole.common.datamodels.communications.ordering;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PurchasingStatusDTO {
    public String detailDocumentIdCode;       // This will be populated when the type - something like AN1, etc.
    // Order Status Report (870) fields
    public String documentIdentifierCode;
    public String routingIdentifierCode;
    public String suffixCode;
    public Integer quantity;
    public String unitOfSale;
    public String itemIdVendorNumber;
    public Date createdDate;
    public String statusCode;
    public String documentNumber;
    public String fundCode;
    public String sourceOfSupply;
    public String customerId;           // this is a dodaac value
    public String mediaStatusCode;
    public String supplementalAddress;
    public String signalCode;
    public String distributionCode;
    public String cognizanceCode;
    public String projectCode;
    public String priorityCode;
    public MonetaryValue unitPrice;
    public Integer minimumOrderQuantity;
    public String contractNumber;
    public String callNumber;
    public String statusScheduleCode;
    public String unitOfIssue;
    public Date estimatedShipDate;

    // 856 specific fields that are not in the 870
    public String unitOfPurchasePrice;
    public Date estimatedReleaseDate;
    public String tcnGbl;
    public String shipmentMode;
    public String controlLineItemNumber;
    public Date estimatedDeliveryDate;
    public String typeItemId;
    public String shipmentId;
    public String hlSequence;       // HL01
    public String hlParent;         // HL02  type=HL03
    public String shipToDodaac;
    // UID elements (WAWF 856)
    public String unitOfMeasure;
    public String uidType;
    public String enterpriseIdentifier;
    public String originalPartNumber;
    public String issuingAgencyCode;
    public String lotOrBatchNumber;
    public String originalManufacturerId;
    public String originalManufacturerCode;
    public String warrentyIndicator;
    public String uidSerialNumber;          //REF02
    public String uidNumber;                //REF03
    public String embeddedUii;              //REF04
    public String embeddedItemDescription;  //PID05
    public String recordTypeCode;           //HL03
    //RFID elements (WAWF 856)
    public String rfidNumber;
    public String rfidClin;
    public Integer rfidQuantity;
    //CTRL elements (WAWF 856)
    public String interchangeControlNumber;     // ISA13
    public String transactionSetControlNumber;  // ST02

    // 517  specific fields
    public Date cutoffDate;               // in dmlss this is refered to as create date
    public Date respondByDate;            // in dmlss this is refered to as estimated delivery date
    
    // 865 specific fields
    public Integer quantityToReceive;
    public MonetaryValue unitOfIssuePrice;
    public String contractLineItemNumber;
    public String typeItemIdOriginalValue;
    public String poCreationDateString;
    public Date poCreationDate;
    public String callOrderDateString;
    public Date callOrderDate;
    public String transactionTypeCode;
    public String customerReferenceNumber;
    public String locationAssignmentControlNumber;
    public String transactionReferenceNumber;
    public String creditCard;
    public String billToDodaac;
    public String dapaNumber;

    // ECAT and REACHBACK specific fields
    public MonetaryValue acquisitionCost;
    public Date acquisitionDate;
    public String adviceCode;
    public String catalogNumber;
    public String commodityClass;
    public String commonModel;
    public String conditionCode;
    public Boolean controlledItemIndicator;
    public String demandCode;
    public String demilitarizationCode;
    public String deviceCode;
    public String deviceText;
    public String dimensions;
    public String dlaRejectCode;
    public String equipmentControlNumber;
    public String equipmentStatus;
    public MonetaryValue expectedCreditAmount;
    public Date expectedReplyDate;
    public String expenseCenter;
    public Date expirationDate;
    public String federalSupplyClass;
    public String foaDocumentNumber;
    public String lastHolderRoutingIdentifierCode;
    public String longDescription;
    public String longNomenclature;
    public String maintenanceAssessment;
    public Date manufactureDate;
    public String manufacturerName;
    public String manufacturerPartNumber;
    public String materielCategoryStructCode;
    public String nameplateModel;
    public String ndc;
    public String nsn;
    public String packageInfo;
    public String packCode;
    public MonetaryValue packPriceAmount;
    public String phase;
    public String portOfEmbarkation;
    public String productItemNumber;
    public String productItemNumTypeCode;
    public Date receiptDate;
    public String receivingDepotRoutingIdentifierCode;
    public Date releaseDate;
    public String requestor;
    public Date requiredDeliveryDate;
    public String requisitionerDocumentNumber;
    public String shipmentHoldCode;
    public String shipmentModeCode;
    public String shortDescription;
    public String size;
    public String sourceOfSupplyRoutingIdentifierCode;
    public Date statusDate;
    public String supplierName;
    public String supplyCategory;
    public String tcn;
    public Date transactionDate;
    public String universalProductNumber;
    public String vendorItemNumber;
    public String vendorName;
    public String voltage;
    public String lineNumber;
}

// This class is intended to be a single class for all inbound statuses going to the Purchasing team. As more statuses
// are included this class will grow to include the missing fields for those statuses.
// Anticipated statuses are 856, 855, 527, 517, 865, 870, ECAT, GFEBS
