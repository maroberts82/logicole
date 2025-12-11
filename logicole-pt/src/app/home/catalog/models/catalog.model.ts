import {SellerRef} from '../../fulfillment/models/seller-ref.model';
import {Item} from './item.model';
import {EnterpriseSourcingRef} from './enterprise-sourcing-ref.model';
import {CommodityCodeRef} from './commodity-code-ref.model';
import {ItemRef} from './item-ref.model';
import {ItemSummary} from '../item-management/models/item-summary.model';
import {BuyerRef} from 'app/home/order/models/buyer-ref.model';
import {CustomAttribute} from './custom-attribute.model';
import {PackagingDetail} from '../../jmlfdc-admin/abi-management/models/packaging-detail.model';
import {AssemblageRef} from '../../assemblage/models/assemblage-ref.model';

export class Catalog {
  public id: string;
  public catalogItemIdentifier: string;
  public isActive: boolean;
  public isPreferredSource: boolean;
  public isStandardized: boolean;
  public longDescription: string;
  public shortDescription: string;
  public itemPackaging: PackagingDetail;
  public buyerRef: BuyerRef;
  public commodityCodeRef: CommodityCodeRef;
  public itemRef: ItemRef;
  public sellerRef: SellerRef;
  public price: number;
  public priceEffectiveDate: Date;
  public priceExpireDate: Date;
  public pricingAgreementIdentifier: string;
  public pricingAgreementType: string;
  public sellerPackageQuantity: number;
  public sellerPackageUnit: string;
  public sellerPackageUnitText: string;
  public sellerProductIdentifier: string; // VIN (orderNumber)
  public customAttributes: Array<CustomAttribute>;
  public additionalCatalogItemIdentifiers: Array<String>;


  public sellerProductIdentifierType: string;
  public leadTimeDays: number;
  public minimumOrderQuantity: number;
  public maximumOrderQuantity: number;
  public multipleOrderQuantity: number;

  //
  // Removed/replaced in Release 2 Sprint 2
  // public String enterpriseSourcingIdentifier;
  // public EnterpriseSourcingRef enterpriseSourcingRef; //(use seller* fields)
  // public String enterpriseProductIdentifier;          //(use itemRef.enterpriseProductIdentifier)
  // public String packageUnitDescription              //(use itemPackaging.packageUnitDescription)
  // public Item item;                                   //(use itemRef)
  //

  // Removed for Release 2 Sprint 3
  // public enterpriseSourcingRef: EnterpriseSourcingRef;
  // public enterpriseSourcingIdentifier: string;
  // public enterpriseProductIdentifier: string;
  // public oneTimeBuy: boolean;
  // public item: Item;
  // public itemSummary: ItemSummary;
  // public assemblageRef: AssemblageRef;
  // public createdDate: Date;  // from Metadata?
  // public packageUnitDescription: string;
  // public text: string;
  // public orderQuantity: number = 1;


  constructor(obj?: Catalog) {
    this.id = obj && obj.id;
    this.catalogItemIdentifier = obj && obj.catalogItemIdentifier || '';
    this.isActive = obj && obj.isActive || false;
    this.isPreferredSource = obj && obj.isPreferredSource || false;
    this.isStandardized = obj && obj.isStandardized || false;
    this.longDescription = obj && obj.longDescription || '';
    this.shortDescription = obj && obj.shortDescription || '';
    this.itemPackaging = obj && obj.itemPackaging || new PackagingDetail();
    this.buyerRef = obj && obj.buyerRef || new BuyerRef();
    this.commodityCodeRef = obj && obj.commodityCodeRef || new CommodityCodeRef();
    this.itemRef = obj && obj.itemRef || new ItemRef();
    this.sellerRef = obj && obj.sellerRef || new SellerRef();
    this.price = obj && obj.price || 0;
    this.priceEffectiveDate = obj && obj.priceEffectiveDate || null;
    this.priceExpireDate = obj && obj.priceExpireDate || null;
    this.pricingAgreementIdentifier = obj && obj.pricingAgreementIdentifier || '';
    this.pricingAgreementType = obj && obj.pricingAgreementType || '';
    this.sellerPackageQuantity = obj && obj.sellerPackageQuantity || 0;
    this.sellerPackageUnit = obj && obj.sellerPackageUnit || '';
    this.sellerPackageUnitText = obj && obj.sellerPackageUnitText || '';
    this.sellerProductIdentifier = obj && obj.sellerProductIdentifier || '';
    this.customAttributes = obj && obj.customAttributes || [];
    this.additionalCatalogItemIdentifiers = obj && obj.additionalCatalogItemIdentifiers || [];
  }
}
