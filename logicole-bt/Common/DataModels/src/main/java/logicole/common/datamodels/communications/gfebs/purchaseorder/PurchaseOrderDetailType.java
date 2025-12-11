package logicole.common.datamodels.communications.gfebs.purchaseorder;

import logicole.common.datamodels.MonetaryValue;

import javax.xml.bind.annotation.*;

@XmlAccessorType(XmlAccessType.FIELD)
@XmlType(name = "PurchaseOrderDetailType", propOrder = {
        "documentNumber",
        "categoryCode",
        "documentType",
        "changeIndicator",
        "plant",
        "vendor",
        "piin",
        "spiin",
        "productCatalogNumber",
        "description",
        "quantity",
        "unitOfMeasure",
        "unitPrice",
        "requestedDeliveryDate",
        "costElementCode",
        "periodOfAvailability",
        "wbsElement",
        "costCenterIdentifier",
        "fund",
        "functionalArea",
        "federalSupplyClass",
        "manufacturer",
        "manufacturerCatalogNumber",
        "vendorItemNumber",
        "tradingPartnerIndicatorCode",
        "federalIndicator",
        "departmentRegularCode",
        "mainAccountCode",
        "budgetActivityIdentifier",
        "budgetSubActivityIdentifier",
        "budgetLineItemIdentifier",
        "majorAcquisitionCode",
        "assetTypeCode",
        "ouid",
        "assetUniqueIdentifier",
        "programCode",
        "lineOfBusinessCode",
        "contingencyCode",
        "custodialIndicator",
        "entityIndicator",
        "foreignCurrencyCode",
        "fundingCenterIdentifier",
        "countryCode",
        "debitCreditIndicator"
})
public class PurchaseOrderDetailType {

    @XmlElement(name = "DocumentNumber", required = true)
    public String documentNumber;
    @XmlElement(name = "CategoryCode")
    public String categoryCode;
    @XmlElement(name = "DocumentType", required = true)
    public String documentType;
    @XmlElement(name = "ChangeIndicator", required = true)
    @XmlSchemaType(name = "token")
    public ChangeIndicatorType changeIndicator;
    @XmlElement(name = "Plant", required = true)
    public String plant;
    @XmlElement(name = "Vendor", required = true)
    public String vendor;
    @XmlElement(name = "PIIN")
    public String piin;
    @XmlElement(name = "SPIIN")
    public String spiin;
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
    @XmlElement(name = "CostElementCode")
    public String costElementCode;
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
    @XmlElement(name = "FederalSupplyClass")
    public String federalSupplyClass;
    @XmlElement(name = "Manufacturer")
    public String manufacturer;
    @XmlElement(name = "ManufacturerCatalogNumber")
    public String manufacturerCatalogNumber;
    @XmlElement(name = "VendorItemNumber")
    public String vendorItemNumber;
    @XmlElement(name = "TradingPartnerIndicatorCode")
    public String tradingPartnerIndicatorCode;
    @XmlElement(name = "FederalIndicator")
    public String federalIndicator;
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
    @XmlElement(name = "OUID")
    public String ouid;
    @XmlElement(name = "AssetUniqueIdentifier")
    public String assetUniqueIdentifier;
    @XmlElement(name = "ProgramCode")
    public String programCode;
    @XmlElement(name = "LineOfBusinessCode")
    public String lineOfBusinessCode;
    @XmlElement(name = "ContingencyCode")
    public String contingencyCode;
    @XmlElement(name = "CustodialIndicator")
    public String custodialIndicator;
    @XmlElement(name = "EntityIndicator")
    public String entityIndicator;
    @XmlElement(name = "ForeignCurrencyCode")
    public String foreignCurrencyCode;
    @XmlElement(name = "FundingCenterIdentifier")
    public String fundingCenterIdentifier;
    @XmlElement(name = "CountryCode")
    public String countryCode;
    @XmlElement(name = "DebitCreditIndicator", required = true)
    @XmlSchemaType(name = "token")
    public EDebitCreditIndicatorType debitCreditIndicator;
}