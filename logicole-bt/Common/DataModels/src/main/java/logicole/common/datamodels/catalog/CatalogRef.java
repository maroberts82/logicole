package logicole.common.datamodels.catalog;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.abi.PackagingDetail;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class CatalogRef extends ReferenceObject {
    public String catalogItemIdentifier;
    public MonetaryValue price;
    public Integer sellerPackageQuantity;
    public String sellerPackageUnit;
    public String sellerPackageUnitText;
    public String shortDescription;
    public PackagingDetail itemPackaging;
    public CommodityCodeRef commodityCodeRef;

    public CatalogRef() {}

    public CatalogRef(String id,
                      String catalogItemIdentifier,
                      MonetaryValue price,
                      Integer sellerPackageQuantity,
                      String sellerPackageUnit,
                      String sellerPackageUnitText,
                      String shortDescription,
                      PackagingDetail itemPackaging,
                      CommodityCodeRef commodityCodeRef) {
        this.id = id;
        this.catalogItemIdentifier = catalogItemIdentifier;
        this.price = price;
        this.sellerPackageQuantity = sellerPackageQuantity;
        this.sellerPackageUnit = sellerPackageUnit;
        this.sellerPackageUnitText = sellerPackageUnitText;
        this.shortDescription = shortDescription;
        this.itemPackaging = itemPackaging;
        this.commodityCodeRef = commodityCodeRef;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        CatalogRef that = (CatalogRef) o;
        return Objects.equals(catalogItemIdentifier, that.catalogItemIdentifier) && Objects.equals(price, that.price) && Objects.equals(sellerPackageQuantity, that.sellerPackageQuantity) && Objects.equals(sellerPackageUnit, that.sellerPackageUnit) && Objects.equals(sellerPackageUnitText, that.sellerPackageUnitText) && Objects.equals(shortDescription, that.shortDescription) && Objects.equals(itemPackaging, that.itemPackaging) && Objects.equals(commodityCodeRef, that.commodityCodeRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), catalogItemIdentifier, price, sellerPackageQuantity, sellerPackageUnit, sellerPackageUnitText, shortDescription, itemPackaging, commodityCodeRef);
    }
}
