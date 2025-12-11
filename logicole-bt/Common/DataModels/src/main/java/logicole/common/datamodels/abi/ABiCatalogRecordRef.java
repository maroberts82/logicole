package logicole.common.datamodels.abi;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.ref.ReferenceObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ABiCatalogRecordRef extends ReferenceObject {
    public String enterpriseProductIdentifier;
    public String shortItemDescription;
    public String commonModel;
    public CriticalItemCategoryRef criticalItemCategoryRef;
    public String manufacturer;
    public String productNoun;
    public String productType;
    public String manufacturerCatalogNumber;
    public String ndc;
    public List<String> productComposition = new ArrayList<>();
    public String longItemDescription;
    public String deviceText;
    public String deviceCode;
    public String deviceClassCode;
    public String deviceClassText;
    public String productSubstituteGroup;
    public String productGroup;
    public String unspscCommodity;
    public Integer unspscCode;
    public BusinessRef businessRef;


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ABiCatalogRecordRef that = (ABiCatalogRecordRef) o;
        return Objects.equals(enterpriseProductIdentifier, that.enterpriseProductIdentifier) && Objects.equals(shortItemDescription, that.shortItemDescription) && Objects.equals(commonModel, that.commonModel) && Objects.equals(criticalItemCategoryRef, that.criticalItemCategoryRef) && Objects.equals(manufacturer, that.manufacturer) && Objects.equals(productNoun, that.productNoun) && Objects.equals(productType, that.productType) && Objects.equals(manufacturerCatalogNumber, that.manufacturerCatalogNumber) && Objects.equals(ndc, that.ndc) && Objects.equals(productComposition, that.productComposition) && Objects.equals(longItemDescription, that.longItemDescription) && Objects.equals(deviceText, that.deviceText) && Objects.equals(deviceCode, that.deviceCode) && Objects.equals(deviceClassCode, that.deviceClassCode) && Objects.equals(deviceClassText, that.deviceClassText) && Objects.equals(productSubstituteGroup, that.productSubstituteGroup) && Objects.equals(productGroup, that.productGroup) && Objects.equals(unspscCommodity, that.unspscCommodity) && Objects.equals(unspscCode, that.unspscCode) && Objects.equals(businessRef, that.businessRef);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), enterpriseProductIdentifier, shortItemDescription, commonModel, criticalItemCategoryRef, manufacturer, productNoun, productType, manufacturerCatalogNumber, ndc, productComposition, longItemDescription, deviceText, deviceCode, deviceClassCode, deviceClassText, productSubstituteGroup, productGroup, unspscCommodity, unspscCode, businessRef);
    }
}
