package logicole.common.datamodels.abi.item;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import logicole.common.datamodels.abi.ABiCatalogRecordRef;
import logicole.common.datamodels.abi.PackagingDetail;
import logicole.common.datamodels.abi.ProductIdentifier;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.util.ObjectUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ItemRef extends ABiCatalogRecordRef {

    public String commodityType;
    public Boolean isHazardous;
    public Boolean isOneTimeBuy;
    public Boolean isPreferredItem;
    public String latexCode;
    public String catalogSource;
    public OrganizationRef managedByNodeRef;
    public String clinicalDescription;
    public String ecriStandardizedManufacturer;
    public String age;
    public String gender;
    public String sizeShape;
    public String color;
    public String flavor;
    public String fragrance;
    public List<PackagingDetail> packaging = new ArrayList<>();
    public List<ProductIdentifier> secondaryProductIdentifiers = new ArrayList<>();
    public List<String> productProperties = new ArrayList<>();
    public List<String> locations = new ArrayList<>();
    public List<String> trademarkBrandnames = new ArrayList<>();
    public List<NomenclatureRef> nomenclatureRefList = new ArrayList<>();
    public List<String> searchTextValues = new ArrayList<>();

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        if (!super.equals(o)) return false;
        ItemRef itemRef = (ItemRef) o;
        return Objects.equals(commodityType, itemRef.commodityType) && Objects.equals(isHazardous, itemRef.isHazardous) && Objects.equals(isOneTimeBuy, itemRef.isOneTimeBuy) && Objects.equals(isPreferredItem, itemRef.isPreferredItem) && Objects.equals(latexCode, itemRef.latexCode) && Objects.equals(catalogSource, itemRef.catalogSource) && Objects.equals(managedByNodeRef, itemRef.managedByNodeRef) && Objects.equals(clinicalDescription, itemRef.clinicalDescription) && Objects.equals(ecriStandardizedManufacturer, itemRef.ecriStandardizedManufacturer) && Objects.equals(age, itemRef.age) && Objects.equals(gender, itemRef.gender) && Objects.equals(sizeShape, itemRef.sizeShape) && Objects.equals(color, itemRef.color) && Objects.equals(flavor, itemRef.flavor) && Objects.equals(fragrance, itemRef.fragrance) && Objects.equals(packaging, itemRef.packaging) && Objects.equals(secondaryProductIdentifiers, itemRef.secondaryProductIdentifiers) && Objects.equals(productProperties, itemRef.productProperties) && Objects.equals(locations, itemRef.locations) && Objects.equals(trademarkBrandnames, itemRef.trademarkBrandnames) && Objects.equals(nomenclatureRefList, itemRef.nomenclatureRefList) && Objects.equals(searchTextValues, itemRef.searchTextValues);
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), commodityType, isHazardous, isOneTimeBuy, isPreferredItem, latexCode, catalogSource, managedByNodeRef, clinicalDescription, ecriStandardizedManufacturer, age, gender, sizeShape, color, flavor, fragrance, packaging, secondaryProductIdentifiers, productProperties, locations, trademarkBrandnames, nomenclatureRefList, searchTextValues);
    }
}
