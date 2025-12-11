import {Product} from './product.model';
export class Offer {
  public id: string;
  public commodityClassName: string;
  public defaultIndicator: string;
  public defaultSource: string;
  public enterpriseItemIdentifier: string;
  public enterpriseProductIdentifier: string;
  public packageUnit: string;
  public packageQuantity: number;
  public effectiveDate: string;
  public expirationDate: string;
  public packageUnitDescription: string;
  public preferredPackagingIndicator: string;
  public preferredSourcingIndicator: string;
  public price: number;
  public pricingAgreementIdentifier: string;
  public pricingAgreementType: string;
  public sellerIdentifier: string;
  public sellerName: string;
  public sellerType: string;
  public sellerProductIdentifier: string;
  public product: Product;
  public organizationIdentifier: string;
  public productImage: any;
  public productDescription: string;   /* Added for demo, this field borrowed from product.shortItemDescription, ToDo:  remove in the future */
  public quantityRequested: number;  /* Added for demo, for adding to cart */
  public quantity: number;  /* Added for demo, for adding to cart */
  public genericName: string;  /* Added for demo */
  public manufacturer: string;  /* Added for demo */

  constructor(obj?: any);
  constructor(obj: Offer){
    this.id = obj && obj.id || null;
    this.enterpriseItemIdentifier = obj && obj.enterpriseItemIdentifier || null;
    this.defaultIndicator = obj && obj.defaultIndicator || '';
    this.defaultSource = obj && obj.defaultSource || '';
    this.commodityClassName = obj && obj.commodityClassName || null;
    this.packageUnit = obj && obj.packageUnit || null;
    this.packageQuantity = obj && obj.packageQuantity || null;
    this.effectiveDate = obj && obj.effectiveDate || null;
    this.expirationDate = obj && obj.expirationDate || null;
    this.packageUnitDescription = obj && obj.packageUnitDescription || null;
    this.price = obj && obj.price || null;
    this.pricingAgreementIdentifier = obj && obj.pricingAgreementIdentifier || null;
    this.pricingAgreementType = obj && obj.pricingAgreementType || null;
    this.sellerName = obj && obj.sellerName || null;
    this.sellerProductIdentifier = obj && obj.sellerProductIdentifier || null;
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || null;
    this.preferredPackagingIndicator = obj && obj.preferredPackagingIndicator || '';
    this.preferredSourcingIndicator = obj && obj.preferredSourcingIndicator || '';

    if (obj && obj.product) {
      this.product = new Product(obj.product);
    } else {
      this.product = new Product();
    }
    // this.product = obj && obj.product || new Product();
    this.organizationIdentifier = obj && obj.organizationIdentifier || null;
    this.productDescription = obj && obj.productDescription || null;
    this.genericName = obj && obj.genericName || null;
    this.manufacturer = obj && obj.manufacturer || null;
    this.productImage = obj && obj.productImage || false;
  }
}
