package logicole.common.datamodels.communications.gfebs.purchaserequisition;

import logicole.common.datamodels.MonetaryValue;

import javax.xml.bind.annotation.*;


@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PurchaseRequisitionDetailType", propOrder = {
        "documentNumber",
        "contractingDODAAC",
        "requesterDODAAC",
        "changeIndicator",
        "plant",
        "productCatalogNumber",
        "description",
        "quantity",
        "unitOfMeasure",
        "unitPrice",
        "requestedDeliveryDate",
        "periodOfAvailability",
        "wbsElement",
        "costCenterIdentifier",
        "fund",
        "functionalArea",
        "manufacturer",
        "manufacturerPartNumber",
        "vendorPartNumber",
        "pointOfContact",
        "pointOfContactPhone",
        "primarySupplySource",
        "ouid",
        "requesterUnitIdentityCode",
        "extendedDescription",
        "lineItemNumber",
        "modelNumber",
        "naicsCode",
        "priorityCode",
        "federalSupplyClass",
        "projectCode",
        "itemIdentificationNumber",
        "agencyAccountingIdentifierCode",
        "federalIndicator",
        "shipToUnitIdentifierCode",
        "departmentRegularCode",
        "mainAccountCode",
        "budgetActivityIdentifier",
        "budgetSubActivityIdentifier",
        "budgetLineItemIdentifier",
        "majorAcquisitionCode",
        "assetTypeCode",
        "custodialIndicator",
        "contingencyCode",
        "agencyDisbursingIdentifier",
        "costElementCode",
        "transactionAmount"
})
public class PurchaseRequisitionDetailType {

    @XmlElement(name = "DocumentNumber", required = true)
    public String documentNumber;
    @XmlElement(name = "ContractingDODAAC", required = true)
    public String contractingDODAAC;
    @XmlElement(name = "RequesterDODAAC", required = true)
    public String requesterDODAAC;
    @XmlElement(name = "ChangeIndicator", required = true)
    @XmlSchemaType(name = "token")
    public EChangeIndicatorType changeIndicator;
    @XmlElement(name = "Plant", required = true)
    public String plant;
    @XmlElement(name = "ProductCatalogNumber")
    public String productCatalogNumber;
    @XmlElement(name = "Description", required = true)
    public String description;
    @XmlElement(name = "Quantity", required = true)
    public Integer quantity;
    @XmlElement(name = "UnitOfMeasure", required = true)
    public String unitOfMeasure;
    @XmlElement(name = "UnitPrice", required = true)
    public MonetaryValue unitPrice;
    @XmlElement(name = "RequestedDeliveryDate", required = true)
    @XmlSchemaType(name = "dateTime")
    public String requestedDeliveryDate;
    @XmlElement(name = "PeriodOfAvailability")
    public String periodOfAvailability;
    @XmlElement(name = "WBSElement")
    public String wbsElement;
    @XmlElement(name = "CostCenterIdentifier")
    public String costCenterIdentifier;
    @XmlElement(name = "Fund")
    public String fund;
    @XmlElement(name = "FunctionalArea")
    public String functionalArea;
    @XmlElement(name = "Manufacturer")
    public String manufacturer;
    @XmlElement(name = "ManufacturerPartNumber")
    public String manufacturerPartNumber;
    @XmlElement(name = "VendorPartNumber")
    public String vendorPartNumber;
    @XmlElement(name = "PointOfContact")
    public String pointOfContact;
    @XmlElement(name = "PointOfContactPhone")
    public String pointOfContactPhone;
    @XmlElement(name = "PrimarySupplySource")
    public String primarySupplySource;
    @XmlElement(name = "OUID")
    public String ouid;
    @XmlElement(name = "RequesterUnitIdentityCode")
    public String requesterUnitIdentityCode;
    @XmlElement(name = "ExtendedDescription")
    public String extendedDescription;
    @XmlElement(name = "LineItemNumber", defaultValue = "0001")
    public String lineItemNumber;
    @XmlElement(name = "ModelNumber")
    public String modelNumber;
    @XmlElement(name = "NAICSCode", required = true)
    public String naicsCode;
    @XmlElement(name = "PriorityCode", required = true)
    public String priorityCode;
    @XmlElement(name = "FederalSupplyClass")
    public String federalSupplyClass;
    @XmlElement(name = "ProjectCode")
    public String projectCode;
    @XmlElement(name = "ItemIdentificationNumber")
    public String itemIdentificationNumber;
    @XmlElement(name = "AgencyAccountingIdentifierCode", required = true)
    public String agencyAccountingIdentifierCode;
    @XmlElement(name = "FederalIndicator")
    public String federalIndicator;
    @XmlElement(name = "ShipToUnitIdentifierCode")
    public String shipToUnitIdentifierCode;
    @XmlElement(name = "DepartmentRegularCode")
    public String departmentRegularCode;
    @XmlElement(name = "MainAccountCode")
    public String mainAccountCode;
    @XmlElement(name = "BudgetActivityIdentifier")
    public String budgetActivityIdentifier;
    @XmlElement(name = "BudgetSubActivityIdentifier")
    public String budgetSubActivityIdentifier;
    @XmlElement(name = "BudgetLineItemIdentifier")
    public String budgetLineItemIdentifier;
    @XmlElement(name = "MajorAcquisitionCode")
    public String majorAcquisitionCode;
    @XmlElement(name = "AssetTypeCode")
    public String assetTypeCode;
    @XmlElement(name = "CustodialIndicator")
    public String custodialIndicator;
    @XmlElement(name = "ContingencyCode")
    public String contingencyCode;
    @XmlElement(name = "AgencyDisbursingIdentifier")
    public String agencyDisbursingIdentifier;
    @XmlElement(name = "CostElementCode", required = true)
    public String costElementCode;
    @XmlElement(name = "TransactionAmount")
    public MonetaryValue transactionAmount;
}

