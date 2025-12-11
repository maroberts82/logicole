import {SellerRef} from '../../fulfillment/models/seller-ref.model';
import {ItemRef} from './item-ref.model';

export class EnterpriseSourcing {
  public id: string;
  public enterpriseSourcingIdentifier: string;
  public enterpriseProductIdentifier: string;
  public gtin: string;
  public maximumOrderQuantity: number;
  public minimumOrderQuantity: number;
  public multipleOrderQuantity: number;
  public nsn: string;
  public packageQuantity: number;
  public packageUnit: string;
  public packageUnitText: string;
  public packageUnitDescription: string;
  public price: number;
  public pricingAgreementIdentifier: string;
  public pricingAgreementType: string;
  public sellerPackageQuantity: number;
  public sellerPackageUnit: string;
  public sellerProductIdentifier: string;
  public sellerProductIdentifierType: string;
  public sellerRef: SellerRef;
  public itemRef: ItemRef;

  constructor(obj?: EnterpriseSourcing) {
    this.id = obj && obj.id;
    this.enterpriseSourcingIdentifier = obj && obj.enterpriseSourcingIdentifier;
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier;
    this.gtin = obj && obj.gtin;
    this.maximumOrderQuantity = obj && obj.maximumOrderQuantity || null;
    this.minimumOrderQuantity = obj && obj.minimumOrderQuantity || null;
    this.multipleOrderQuantity = obj && obj.multipleOrderQuantity || null;
    this.nsn = obj && obj.nsn || null;
    this.packageQuantity = obj && obj.packageQuantity || 0;
    this.packageUnit = obj && obj.packageUnit || null;
    this.packageUnitText = obj && obj.packageUnitText || null;
    this.packageUnitDescription = obj && obj.packageUnitDescription;
    this.price = obj && obj.price;
    this.pricingAgreementIdentifier = obj && obj.pricingAgreementIdentifier;
    this.pricingAgreementType = obj && obj.pricingAgreementType;
    this.sellerPackageQuantity = obj && obj.sellerPackageQuantity || null;
    this.sellerPackageUnit = obj && obj.sellerPackageUnit;
    this.sellerProductIdentifierType = obj && obj.sellerProductIdentifierType;
    this.sellerProductIdentifier = obj && obj.sellerProductIdentifier;
    this.sellerRef = obj && obj.sellerRef || new SellerRef();
    this.itemRef = obj && obj.itemRef || new ItemRef();
  }
}
