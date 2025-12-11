package logicole.common.datamodels.catalog;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.abi.PackagingDetail;
import logicole.common.datamodels.abi.item.ItemRef;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.order.buyer.BuyerRef;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.datamodels.sale.seller.SellerRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Catalog extends PersistedEntity implements IReferencedData {
    public String catalogItemIdentifier;
    public Boolean isActive;
    public Boolean isElectronicHealthRecord;
    public Boolean isPreferredSource;
    public Boolean isStandardized;
    public String longDescription;
    public String shortDescription;
    public PackagingDetail itemPackaging;
    public BuyerRef buyerRef; // customer
    public CommodityCodeRef commodityCodeRef;
    public ItemRef itemRef;
    public SellerRef sellerRef; // source of supply
    public MonetaryValue price;
    public Date priceEffectiveDate;
    public Date priceExpireDate;
    public String pricingAgreementIdentifier;
    public String pricingAgreementType;
    public Integer sellerPackageQuantity;
    public String sellerPackageUnit;
    public String sellerPackageUnitText;
    public String sellerProductIdentifier; // VIN (orderNumber)
    public List<CustomAttribute> customAttributes = new ArrayList<>();
    public List<String> additionalCatalogItemIdentifiers = new ArrayList<>();

    
    public String sellerProductIdentifierType;
    public Integer leadTimeDays;
    public Long minimumOrderQuantity;
    public Long maximumOrderQuantity;
    public Long multipleOrderQuantity;

    public List<String> searchTextValues = new ArrayList<>();

    @Override
    @BsonIgnore
    @JsonIgnore
    public CatalogRef getRef() {
        return new CatalogRef(getId(),
                catalogItemIdentifier,
                price,
                sellerPackageQuantity,
                sellerPackageUnit,
                sellerPackageUnitText,
                shortDescription,
                itemPackaging,
                commodityCodeRef);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Catalog catalog = (Catalog) o;
        return Objects.equals(catalogItemIdentifier, catalog.catalogItemIdentifier) && Objects.equals(isActive, catalog.isActive) && Objects.equals(isElectronicHealthRecord, catalog.isElectronicHealthRecord) && Objects.equals(isPreferredSource, catalog.isPreferredSource) && Objects.equals(isStandardized, catalog.isStandardized) && Objects.equals(longDescription, catalog.longDescription) && Objects.equals(shortDescription, catalog.shortDescription) && Objects.equals(itemPackaging, catalog.itemPackaging) && Objects.equals(buyerRef, catalog.buyerRef) && Objects.equals(commodityCodeRef, catalog.commodityCodeRef) && Objects.equals(itemRef, catalog.itemRef) && Objects.equals(sellerRef, catalog.sellerRef) && Objects.equals(price, catalog.price) && Objects.equals(priceEffectiveDate, catalog.priceEffectiveDate) && Objects.equals(priceExpireDate, catalog.priceExpireDate) && Objects.equals(pricingAgreementIdentifier, catalog.pricingAgreementIdentifier) && Objects.equals(pricingAgreementType, catalog.pricingAgreementType) && Objects.equals(sellerPackageQuantity, catalog.sellerPackageQuantity) && Objects.equals(sellerPackageUnit, catalog.sellerPackageUnit) && Objects.equals(sellerPackageUnitText, catalog.sellerPackageUnitText) && Objects.equals(sellerProductIdentifier, catalog.sellerProductIdentifier) && Objects.equals(customAttributes, catalog.customAttributes) && Objects.equals(additionalCatalogItemIdentifiers, catalog.additionalCatalogItemIdentifiers) && Objects.equals(sellerProductIdentifierType, catalog.sellerProductIdentifierType) && Objects.equals(leadTimeDays, catalog.leadTimeDays) && Objects.equals(minimumOrderQuantity, catalog.minimumOrderQuantity) && Objects.equals(maximumOrderQuantity, catalog.maximumOrderQuantity) && Objects.equals(multipleOrderQuantity, catalog.multipleOrderQuantity) && Objects.equals(searchTextValues, catalog.searchTextValues);
    }

    @Override
    public int hashCode() {
        return Objects.hash(catalogItemIdentifier, isActive, isElectronicHealthRecord, isPreferredSource, isStandardized, longDescription, shortDescription, itemPackaging, buyerRef, commodityCodeRef, itemRef, sellerRef, price, priceEffectiveDate, priceExpireDate, pricingAgreementIdentifier, pricingAgreementType, sellerPackageQuantity, sellerPackageUnit, sellerPackageUnitText, sellerProductIdentifier, customAttributes, additionalCatalogItemIdentifiers, sellerProductIdentifierType, leadTimeDays, minimumOrderQuantity, maximumOrderQuantity, multipleOrderQuantity, searchTextValues);
    }
}
