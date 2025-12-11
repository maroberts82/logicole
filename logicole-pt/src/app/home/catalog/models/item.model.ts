import {OrganizationRef, ProductDocument} from '@lc-app-models';
import {ItemIdentifier} from '../../abi-search/models/item-identifier';
import {ABiCatalogRecordRef} from '../../abi-search/models/abi-catalog-record-ref';
import {CriticalItemCategoryRef} from '../../jmlfdc-admin/abi-management/models/critical-item-category-record.model';
import {ItemSummary} from '../item-management/models/item-summary.model';
import {PackagingDetail} from './packaging-detail.model';
import {NomenclatureRef} from '../../asset/classification/nomenclature/models/nomenclature-ref.model';
import {BusinessRef} from './business-ref.model';

export class Item {
  public static readonly PRODUCT_STATUS_DEFAULT = 'Active';
  public static readonly ENT_PROD_ID_TYPE_DEFAULT = 'Provisional';

  public age: string;
  public brandGeneric: string;
  public brandName: string;
  public chargeableIndicator: string;
  public clinicalDescription: string;
  public color: string;
  public commodityType: string;
  public commonModel: string;
  public configurableItem: string;
  public criticalItemCategoryRef: CriticalItemCategoryRef;
  public customizableItem: string;
  public deaCode: string;
  public deviceClassCode: string;
  public deviceClassText: string;
  public deviceCode: string;
  public deviceText: string;
  public diameter: string;
  public disposableReusable: string;
  public dosageForm: string;
  public drugCategory: string;
  public drugStrength: string;
  public drugUnit: string;
  public ecriDeviceCode: string;
  public ecriGuid: string;
  public ecriStandardizedCatalogNumber: string;
  public ecriStandardizedManufacturer: string;
  public ecriStandardizedProduct: string;
  public ehrIndicator: string;
  public enterpriseProductIdentifier: string;
  public enterpriseProductIdentifierType: string;
  public flavor: string;
  public fragrance: string;
  public fullDescription: string;
  public gender: string;
  public genericId: string;
  public genericName: string;
  public hazardCode: string;
  public hcpcsCode: string;
  public hcpcsDescription: string;
  public hcpcsStatus: string;
  public id: string;
  public implant: string;
  public innerQuantity: string;
  public itemIdentifier: string;
  public labelName: string;
  public latexCode: string;
  public lengthWidthHeight2: string;
  public lengthWidthHeight: string;
  public locations: Array<string>;
  public longItemDescription: string;
  public managedByNodeRef: OrganizationRef;
  public manufacturer: string;
  public manufacturerCatalogNumber: string;
  public metricQuantity: string;
  public metricUnit: string;
  public miscellaneous: Array<string>;
  public mmcPreferredProductIdentifier: number;
  public mmcProductIdentifiers: Array<number>;
  public ndc: string;
  public netContentQuantity: number;
  public netContentText: string;
  public otherManufacturerNames: Array<string>;
  public packageType: string;
  public packaging: Array<PackagingDetail>;
  public packagingDescription: string;
  public preferredProductIndicator: string;
  public productComposition: Array<string>;
  public productDocumentation: Array<ProductDocument>;
  public productGroup: string;
  public productImages: Array<string>;
  public productNoun: string;
  public productProperties: Array<string>;
  public productSubstituteGroup: string;
  public productType: string;
  public productStatus: string;
  public productUrl: string;
  public secondaryProductIdentifiers: Array<ItemIdentifier>;
  public shortItemDescription: string;
  public sizeShape: string;
  public spDrugCode: string;
  public sterileNonsterile: string;
  public storageType: string;
  public trademarkBrandnames: Array<string>;
  public unspscClass: string;
  public unspscCode: number;
  public unspscCommodity: string;
  public unspscFamily: string;
  public unspscSegment: string;
  public upc: number;
  public volume: string;
  public weight: string;
  public catalogSource: string;

  public hasExpirationDate: boolean = false;
  public hasLotNumber: boolean = false;
  public hasManufactureDate: boolean = false;
  public isExtendableExpirationDate: boolean = false;
  public isGreenProduct: boolean = false;
  public isColdChainManaged: boolean = false;
  public isSterile: boolean = false;
  public isHazardous: boolean = false;

  public isNetworkCapable: boolean = false;
  public nomenclatureRefList: Array<NomenclatureRef>;

  public businessRef: BusinessRef = new BusinessRef();


  // TODO: NEED TO USE ABI CATALOG BASE
  public siteCount: number;

  constructor(obj?: Item) {
    this.id = obj && obj.id;
    this.itemIdentifier = obj && obj.itemIdentifier;
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier;
    this.enterpriseProductIdentifierType = obj && obj.enterpriseProductIdentifierType || Item.ENT_PROD_ID_TYPE_DEFAULT;
    this.criticalItemCategoryRef = obj && obj.criticalItemCategoryRef || new CriticalItemCategoryRef();
    this.clinicalDescription = obj && obj.clinicalDescription;
    this.longItemDescription = obj && obj.longItemDescription;
    this.shortItemDescription = obj && obj.shortItemDescription;
    this.fullDescription = obj && obj.fullDescription;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
    this.manufacturer = obj && obj.manufacturer;
    this.manufacturerCatalogNumber = obj && obj.manufacturerCatalogNumber;
    this.ndc = obj && obj.ndc;
    this.mmcProductIdentifiers = obj && obj.mmcProductIdentifiers || [];
    this.commodityType = obj && obj.commodityType;
    this.netContentText = obj && obj.netContentText;
    this.netContentQuantity = obj && obj.netContentQuantity;
    this.packagingDescription = obj && obj.packagingDescription;
    this.unspscCode = obj && obj.unspscCode;
    this.unspscSegment = obj && obj.unspscSegment;
    this.unspscFamily = obj && obj.unspscFamily;
    this.unspscClass = obj && obj.unspscClass;
    this.unspscCommodity = obj && obj.unspscCommodity;
    this.hcpcsCode = obj && obj.hcpcsCode;
    this.hcpcsDescription = obj && obj.hcpcsDescription;
    this.hcpcsStatus = obj && obj.hcpcsStatus;
    this.productNoun = obj && obj.productNoun;
    this.productType = obj && obj.productType;
    this.productStatus = obj && obj.productStatus || Item.PRODUCT_STATUS_DEFAULT;
    this.age = obj && obj.age;
    this.gender = obj && obj.gender;
    this.sizeShape = obj && obj.sizeShape;
    this.color = obj && obj.color;
    this.flavor = obj && obj.flavor;
    this.fragrance = obj && obj.fragrance;
    this.sterileNonsterile = obj && obj.sterileNonsterile;
    this.hazardCode = obj && obj.hazardCode;
    this.latexCode = obj && obj.latexCode;
    this.disposableReusable = obj && obj.disposableReusable;
    this.productUrl = obj && obj.productUrl;
    this.mmcPreferredProductIdentifier = obj && obj.mmcPreferredProductIdentifier;
    this.preferredProductIndicator = obj && obj.preferredProductIndicator;
    this.diameter = obj && obj.diameter;
    this.volume = obj && obj.volume;
    this.weight = obj && obj.weight;
    this.lengthWidthHeight = obj && obj.lengthWidthHeight;
    this.lengthWidthHeight2 = obj && obj.lengthWidthHeight2;
    this.productGroup = obj && obj.productGroup;
    this.productSubstituteGroup = obj && obj.productSubstituteGroup;
    this.brandGeneric = obj && obj.brandGeneric;
    this.deaCode = obj && obj.deaCode;
    this.dosageForm = obj && obj.dosageForm;
    this.drugCategory = obj && obj.drugCategory;
    this.drugStrength = obj && obj.drugStrength;
    this.drugUnit = obj && obj.drugUnit;
    this.innerQuantity = obj && obj.innerQuantity;
    this.metricQuantity = obj && obj.metricQuantity;
    this.metricUnit = obj && obj.metricUnit;
    this.genericId = obj && obj.genericId;
    this.genericName = obj && obj.genericName;
    this.brandName = obj && obj.brandName;
    this.labelName = obj && obj.labelName;
    this.packageType = obj && obj.packageType;
    this.spDrugCode = obj && obj.spDrugCode;
    this.storageType = obj && obj.storageType;
    this.implant = obj && obj.implant;
    this.upc = obj && obj.upc;
    this.deviceCode = obj && obj.deviceCode;
    this.deviceText = obj && obj.deviceText;
    this.deviceClassCode = obj && obj.deviceClassCode;
    this.deviceClassText = obj && obj.deviceClassText;
    this.commonModel = obj && obj.commonModel;
    this.ecriGuid = obj && obj.ecriGuid;
    this.ecriDeviceCode = obj && obj.ecriDeviceCode;
    this.ecriStandardizedProduct = obj && obj.ecriStandardizedProduct;
    this.ecriStandardizedCatalogNumber = obj && obj.ecriStandardizedCatalogNumber;
    this.ecriStandardizedManufacturer = obj && obj.ecriStandardizedManufacturer;
    this.chargeableIndicator = obj && obj.chargeableIndicator;
    this.ehrIndicator = obj && obj.ehrIndicator;
    this.configurableItem = obj && obj.configurableItem;
    this.customizableItem = obj && obj.customizableItem;
    this.productComposition = obj && obj.productComposition || [];
    this.productProperties = obj && obj.productProperties || [];
    this.locations = obj && obj.locations || [];
    this.miscellaneous = obj && obj.miscellaneous || [];
    this.productImages = obj && obj.productImages || [];
    this.trademarkBrandnames = obj && obj.trademarkBrandnames || [];
    this.otherManufacturerNames = obj && obj.otherManufacturerNames || [];
    this.secondaryProductIdentifiers = obj && obj.secondaryProductIdentifiers || [];
    this.productDocumentation = obj && obj.productDocumentation || [];
    this.catalogSource = obj && obj.catalogSource;

    this.hasExpirationDate = obj && obj.hasExpirationDate || false;
    this.hasLotNumber = obj && obj.hasLotNumber || false;
    this.hasManufactureDate = obj && obj.hasManufactureDate || false;
    this.isExtendableExpirationDate = obj && obj.isExtendableExpirationDate || false;
    this.isGreenProduct = obj && obj.isGreenProduct || false;
    this.isColdChainManaged = obj && obj.isColdChainManaged || false;
    this.isSterile = obj && obj.isSterile || false;
    this.isHazardous = obj && obj.isHazardous || false;

    this.isNetworkCapable = obj && obj.isNetworkCapable || false;
    this.nomenclatureRefList = obj && obj.nomenclatureRefList || [];

    this.packaging = obj && obj.packaging || this.createDefaultPackaging();
    this.packagingDescription = 'Each of 1';

    this.businessRef = obj && obj.businessRef || new BusinessRef();

    // TODO: REVISIT THIS AFTER USING AbiCatalogBase as base class
    this.siteCount = obj && obj.siteCount || 0;
  }

  private createDefaultPackaging(): Array<PackagingDetail> {
    // TODO: When ABi is moved over to Catalog Area, the following
    // code to initialize packaging should be moved to the ABiCatalogBase
    // default constructor.

    const packaging: Array<PackagingDetail> = [];
    const defaultPackaging: PackagingDetail = new PackagingDetail();
    defaultPackaging.packageUnit = 'EA';
    defaultPackaging.packageUnitText = 'Each';
    defaultPackaging.packageUnitDescription = 'Each of 1';
    defaultPackaging.packageQuantity = 1;
    packaging.push(defaultPackaging);
    return packaging;
  }
}
