package logicole.common.datamodels.product;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.general.annotations.LcJsonFormatDate;

import java.util.Date;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Offer extends PersistedEntity {
    public String commodityClassName;
    public String customerIdentifier;
    public String customerName;
    public String defaultIndicator;
    public String defaultSource;
    @LcJsonFormatDate
    public Date effectiveDate;
    @LcJsonFormatDate
    public Date ehrAddedDate;
    @LcJsonFormatDate
    public Date ehrDeletedDate;
    public boolean isEhrCatalogItem;
    public Integer ehrPackageQuantity;
    public String ehrPackageUnit;
    public MonetaryValue ehrPrice;
    @LcJsonFormatDate
    public Date ehrModifiedDate;
    public String enterpriseItemIdentifier;
    public String enterpriseProductIdentifier;
    @LcJsonFormatDate
    public Date expirationDate;
    public String gtin;
    public Integer maximumOrderQuantity;
    public Integer minimumOrderQuantity;
    public Integer multipleOrderQuantity;
    public String nsn;
    public String organizationIdentifier;
    public String organizationName;
    public Integer packageQuantity;
    public String packageUnit;
    public String packageUnitDescription;
    public String preferredPackagingIndicator;
    public String preferredSourcingIndicator;
    public String previousEnterpriseProductIdentifier;
    public MonetaryValue price;
    public String pricingAgreementIdentifier;
    public String pricingAgreementType;
    public String productIdentifier;
    //ToDo: removing sellerIdentifier for now (3.0.0) since it is not included in the offer collection, should be replaced with sellerRef in the future
    //public String sellerIdentifier;
    public String sellerName;
    public String sellerProductIdentifier;
    public String sellerProductIdentifierType;
    public String sellerType;
    @LcJsonFormatDate
    public Date siteAddedDate;
    public Integer siteIpPackSerial;
    public String siteItemIdentifier;
    @LcJsonFormatDate
    public Date siteUpdatedDate;
    public Product product = new Product();
    public boolean isActive;
}
