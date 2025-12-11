package logicole.common.datamodels.abi.item;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonInclude;
import logicole.common.datamodels.abi.*;
import logicole.common.datamodels.asset.classification.NomenclatureRef;
import logicole.common.datamodels.organization.OrganizationRef;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Item extends AbiCatalogBase {

    public Boolean hasExpirationDate;
    public Boolean hasLotNumber;
    public Boolean hasManufactureDate;
    public Boolean isExtendableExpirationDate;
    public Boolean isGreenProduct;
    public Boolean isColdChainManaged;
    public Boolean isOneTimeBuy;
    public Boolean isSterile;
    public Boolean isHazardous;

    public OrganizationRef managedByNodeRef;
    public ControlledInventoryItemCodeRef controlledInventoryItemCodeRef = new ControlledInventoryItemCodeRef();
    public List<DestructionRef> destructionRefList = new ArrayList<>();
    public List<DmlssLink> dmlssLinks = new ArrayList<>();
    public List<RestrictionRef> restrictionRefList = new ArrayList<>();

    public Boolean isNetworkCapable = false;
    public List<NomenclatureRef> nomenclatureRefList = new ArrayList<>();


    public Item() {
        super();

        // TODO: When ABi is moved over to Catalog Area, the following
        // code to initialize packaging should be moved to the ABiCatalogBase
        // default constructor.
        this.packaging = new ArrayList<>();
        PackagingDetail defaultPackaging = new PackagingDetail();
        defaultPackaging.packageUnit = "EA";
        defaultPackaging.packageUnitText = "Each";
        defaultPackaging.packageUnitDescription = "Each of 1";
        defaultPackaging.packageQuantity = 1;
        this.packaging.add(defaultPackaging);
        this.packagingDescription = "Each of 1";
    }

    @BsonIgnore
    @JsonIgnore
    @Override
    public ItemRef getRef() {
        ItemRef ref = new ItemRef();
        ref.id = this.getId();
        ref.enterpriseProductIdentifier = enterpriseProductIdentifier;
        ref.commonModel = commonModel;
        ref.criticalItemCategoryRef = criticalItemCategoryRef;
        ref.deviceClassCode = deviceClassCode;
        ref.deviceClassText = deviceClassText;
        ref.deviceCode = deviceCode;
        ref.deviceText = deviceText;
        ref.longItemDescription = longItemDescription;
        ref.manufacturer = businessRef != null && businessRef.businessName != null ? businessRef.businessName : manufacturer;
        ref.manufacturerCatalogNumber = manufacturerCatalogNumber;
        ref.ndc = ndc;
        ref.productNoun = productNoun;
        ref.productType = productType;
        ref.productComposition = productComposition;
        ref.shortItemDescription = shortItemDescription;
        ref.commodityType = commodityType;
        ref.isHazardous = isHazardous;
        ref.isPreferredItem = this.isPreferredItem();
        ref.latexCode = latexCode;
        ref.catalogSource = catalogSource;
        ref.managedByNodeRef = managedByNodeRef;
        ref.isOneTimeBuy = isOneTimeBuy;
        ref.clinicalDescription = clinicalDescription;
        ref.unspscCommodity = unspscCommodity;
        ref.ecriStandardizedManufacturer = ecriStandardizedManufacturer;
        ref.age = age;
        ref.color = color;
        ref.gender = gender;
        ref.sizeShape = sizeShape;
        ref.flavor = flavor;
        ref.fragrance = fragrance;
        ref.packaging = packaging;
        ref.secondaryProductIdentifiers = secondaryProductIdentifiers;
        ref.productProperties = productProperties;
        ref.locations = locations;
        ref.searchTextValues = searchTextValues;
        ref.trademarkBrandnames = trademarkBrandnames;
        ref.nomenclatureRefList = nomenclatureRefList;
        ref.unspscCode = unspscCode;
        ref.productGroup = productGroup;
        ref.productSubstituteGroup = productSubstituteGroup;
        return ref;
    }

    @BsonIgnore
    @JsonIgnore
    public boolean isPreferredItem() {
        return !Objects.isNull(this.preferredProductIndicator) && this.preferredProductIndicator.equalsIgnoreCase("Y");
    }

}
