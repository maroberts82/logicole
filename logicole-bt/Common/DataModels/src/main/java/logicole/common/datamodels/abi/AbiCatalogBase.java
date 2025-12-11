package logicole.common.datamodels.abi;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.ref.IReferencedData;
import logicole.common.general.constants.DateAndTime;
import logicole.common.general.util.string.StringUtil;
import org.bson.codecs.pojo.annotations.BsonIgnore;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Objects;


public abstract class AbiCatalogBase extends PersistedEntity implements Serializable, IReferencedData {

    private static final long serialVersionUID = 1L;

    public String enterpriseProductIdentifier;
    public String clinicalDescription;
    public String shortItemDescription;
    public String longItemDescription;
    public String fullDescription;
    public String manufacturer;
    public String manufacturerCatalogNumber;
    public String ndc;
    public Integer ghxProductIdentifier;
    public String commodityType;
    public String productStatus;
    public String recordStatus;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.DATE_TIME_PATTERN)
    public Date publishedDate;
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = DateAndTime.DATE_TIME_PATTERN)
    public Date updatedDate;
    public String approvedBy;
    public String approvalNote;
    public Integer unspscCode;
    public String unspscSegment;
    public String unspscFamily;
    public String unspscClass;
    public String unspscCommodity;
    public String hcpcsCode;
    public String hcpcsDescription;
    public String hcpcsStatus;
    public String productNoun;
    public String productType;
    public String age;
    public String gender;
    public String sizeShape;
    public String color;
    public String flavor;
    public String fragrance;
    public String sterileNonsterile;
    public String hazardCode;
    public String latexCode;
    public String offMarket;
    public String disposableReusable;
    public String productUrl;
    public Integer mmcPreferredProductIdentifier;
    public String diameter;
    public String volume;
    public String weight;
    public String lengthWidthHeight;
    public String lengthWidthHeight2;
    public String brandGeneric;
    public String deaCode;
    public String dosageForm;
    public String drugCategory;
    public String drugStrength;
    public String drugUnit;
    public Integer genericId;
    public String genericName;
    public String spDrugCode;
    public Integer upc;
    public String ecriDeviceCode;
    public String ecriStandardizedProduct;
    public String ecriStandardizedCatalogNumber;
    public String ecriStandardizedManufacturer;
    public String ghxManufacturer;
    public String scriptproManufacturer;
    public String catalogSource;
    public String enterpriseProductIdentifierType;
    public String productSubstituteGroup;
    public String productGroup;
    public String ecriGuid;
    public String mergedTo;
    public String packagingDescription;
    public String netContentText;
    public Double netContentQuantity;
    public String inUseIndicator;
    public String chargeableIndicator;
    public String ehrIndicator;
    public Integer siteCount;
    public String preferredProductIndicator;
    public String ghxStandardizedCatalogNumber;
    public String storageType;
    public String implant;
    public String deviceCode;
    public String deviceText;
    public String deviceClassCode;
    public String deviceClassText;
    public String commonModel;
    public Integer equipmentCount;
    public String configurableItem;
    public String customizableItem;
    public Double innerQuantity;
    public String brandName;
    public String labelName;
    public String metricUnit;
    public Double metricQuantity;
    public String packageType;

    public List<Integer> mmcProductIdentifiers = new ArrayList<>();
    public List<String> productComposition = new ArrayList<>();
    public List<String> productProperties = new ArrayList<>();
    public List<String> locations = new ArrayList<>();
    public List<String> miscellaneous = new ArrayList<>();
    public List<String> productImages = new ArrayList<>();
    public List<String> trademarkBrandnames = new ArrayList<>();
    public List<String> otherManufacturerNames = new ArrayList<>();
    public List<String> searchTextValues = new ArrayList<>();
    public List<ProductIdentifier> secondaryProductIdentifiers = new ArrayList<>();
    public List<PackagingDetail> packaging = new ArrayList<>();
    public List<ProductDocument> productDocumentation = new ArrayList<>();
    public BusinessRef businessRef = new BusinessRef();
    public CriticalItemCategoryRef criticalItemCategoryRef = new CriticalItemCategoryRef();

    public AbiCatalogBase() {
    }

    public AbiCatalogBase(AbiCatalogBase source) {
        this.age = source.age;
        this.approvalNote = source.approvalNote;
        this.approvedBy = source.approvedBy;
        this.brandGeneric = source.brandGeneric;
        this.businessRef = source.businessRef;
        this.catalogSource = source.catalogSource;
        this.clinicalDescription = source.clinicalDescription;
        this.color = source.color;
        this.commodityType = source.commodityType;
        this.deaCode = source.deaCode;
        this.diameter = source.diameter;
        this.disposableReusable = source.disposableReusable;
        this.dosageForm = source.dosageForm;
        this.drugCategory = source.drugCategory;
        this.drugStrength = source.drugStrength;
        this.drugUnit = source.drugUnit;
        this.ecriDeviceCode = source.ecriDeviceCode;
        this.ecriGuid = source.ecriGuid;
        this.ecriStandardizedCatalogNumber = source.ecriStandardizedCatalogNumber;
        this.ecriStandardizedManufacturer = source.ecriStandardizedManufacturer;
        this.ecriStandardizedProduct = source.ecriStandardizedProduct;
        this.enterpriseProductIdentifier = source.enterpriseProductIdentifier;
        this.enterpriseProductIdentifierType = source.enterpriseProductIdentifierType;
        this.flavor = source.flavor;
        this.fragrance = source.fragrance;
        this.fullDescription = source.fullDescription;
        this.gender = source.gender;
        this.genericId = source.genericId;
        this.genericName = source.genericName;
        this.ghxManufacturer = source.ghxManufacturer;
        this.ghxProductIdentifier = source.ghxProductIdentifier;
        this.preferredProductIndicator = source.preferredProductIndicator;
        this.ghxStandardizedCatalogNumber = source.ghxStandardizedCatalogNumber;
        this.hazardCode = source.hazardCode;
        this.hcpcsCode = source.hcpcsCode;
        this.hcpcsDescription = source.hcpcsDescription;
        this.hcpcsStatus = source.hcpcsStatus;
        this.criticalItemCategoryRef = source.criticalItemCategoryRef;
        this.inUseIndicator = source.inUseIndicator;
        this.chargeableIndicator = source.chargeableIndicator;
        this.ehrIndicator = source.ehrIndicator;
        this.latexCode = source.latexCode;
        this.offMarket = source.offMarket;
        this.lengthWidthHeight = source.lengthWidthHeight;
        this.lengthWidthHeight2 = source.lengthWidthHeight2;
        this.longItemDescription = source.longItemDescription;
        this.manufacturer = source.manufacturer;
        this.manufacturerCatalogNumber = source.manufacturerCatalogNumber;
        this.mergedTo = source.mergedTo;
        this.mmcPreferredProductIdentifier = source.mmcPreferredProductIdentifier;
        this.ndc = source.ndc;
        this.netContentQuantity = source.netContentQuantity;
        this.netContentText = source.netContentText;
        this.packagingDescription = source.packagingDescription;
        this.productGroup = source.productGroup;
        this.productNoun = source.productNoun;
        this.productStatus = source.productStatus;
        this.productSubstituteGroup = source.productSubstituteGroup;
        this.productType = source.productType;
        this.productUrl = source.productUrl;
        this.publishedDate = source.publishedDate;
        this.recordStatus = source.recordStatus;
        this.scriptproManufacturer = source.scriptproManufacturer;
        this.shortItemDescription = source.shortItemDescription;
        this.siteCount = source.siteCount;
        this.sizeShape = source.sizeShape;
        this.spDrugCode = source.spDrugCode;
        this.sterileNonsterile = source.sterileNonsterile;
        this.unspscClass = source.unspscClass;
        this.unspscCode = source.unspscCode;
        this.unspscCommodity = source.unspscCommodity;
        this.unspscFamily = source.unspscFamily;
        this.unspscSegment = source.unspscSegment;
        this.upc = source.upc;
        this.updatedDate = source.updatedDate;
        this.volume = source.volume;
        this.weight = source.weight;
        this.storageType = source.storageType;
        this.implant = source.implant;
        this.deviceCode = source.deviceCode;
        this.deviceText = source.deviceText;
        this.deviceClassCode = source.deviceClassCode;
        this.deviceClassText = source.deviceClassText;
        this.commonModel = source.commonModel;
        this.equipmentCount = source.equipmentCount;
        this.configurableItem = source.configurableItem;
        this.customizableItem = source.customizableItem;
        this.innerQuantity = source.innerQuantity;
        this.brandName = source.brandName;
        this.labelName = source.labelName;
        this.metricUnit = source.metricUnit;
        this.metricQuantity = source.metricQuantity;
        this.packageType = source.packageType;
        this.businessRef = source.businessRef;

        if (Objects.nonNull(source.mmcProductIdentifiers)) {
            this.mmcProductIdentifiers.addAll(source.mmcProductIdentifiers);
        }
        if (Objects.nonNull(source.productComposition)) {
            this.productComposition.addAll(source.productComposition);
        }
        if (Objects.nonNull(source.productProperties)) {
            this.productProperties.addAll(source.productProperties);
        }
        if (Objects.nonNull(source.locations)) {
            this.locations.addAll(source.locations);
        }
        if (Objects.nonNull(source.miscellaneous)) {
            this.miscellaneous.addAll(source.miscellaneous);
        }
        if (Objects.nonNull(source.productImages)) {
            this.productImages.addAll(source.productImages);
        }
        if (Objects.nonNull(source.trademarkBrandnames)) {
            this.trademarkBrandnames.addAll(source.trademarkBrandnames);
        }
        if (Objects.nonNull(source.otherManufacturerNames)) {
            this.otherManufacturerNames.addAll(source.otherManufacturerNames);
        }
        if (Objects.nonNull(source.packaging)) {
            source.packaging.forEach((pddo) -> this.packaging.add(new PackagingDetail(pddo)));
        }
        if (Objects.nonNull(source.productDocumentation)) {
            source.productDocumentation.forEach((pddo) -> this.productDocumentation.add(new ProductDocument(pddo)));
        }
        if (Objects.nonNull(source.secondaryProductIdentifiers)) {
            source.secondaryProductIdentifiers.forEach((pido) -> this.secondaryProductIdentifiers.add(new ProductIdentifier(pido)));
        }
        if (Objects.nonNull(source.searchTextValues)) {
            this.searchTextValues.addAll(source.searchTextValues);
        }
    }

    @BsonIgnore
    @JsonIgnore
    @Override
    public ABiCatalogRecordRef getRef() {
        ABiCatalogRecordRef ref = new ABiCatalogRecordRef();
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
        ref.businessRef = businessRef;
        return ref;
    }

}
