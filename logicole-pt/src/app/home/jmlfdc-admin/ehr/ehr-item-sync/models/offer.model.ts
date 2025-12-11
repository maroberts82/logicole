import {Product} from '@lc-app-models';

export class Offer {
  public id: string = '';
  public commodityClassName: string = '';
  public customerIdentifier: string = '';
  public customerName: string = '';
  public defaultIndicator: string = '';
  public defaultSource: string = '';

  public effectiveDate: Date;

  public ehrAddedDate: Date;
  public ehrDeletedDate: Date;
  public isEhrCatalogItem: boolean;
  public ehrPackageQuantity: number;
  public ehrPackageUnit: string = '';
  public ehrUpdateDate: Date;
  public ehrPrice: number;

  public enterpriseItemIdentifier: string = '';
  public enterpriseProductIdentifier: string = '';

  public expirationDate: Date;
  public gtin: string = '';
  public maximumOrderQuantity: number;
  public minimumOrderQuantity: number;
  public multipleOrderQuantity: number;
  public nsn: string = '';
  public organizationIdentifier: string = '';
  public organizationName: string = '';
  public packageQuantity: number;
  public packageUnit: string = '';
  public packageUnitDescription: string = '';
  public preferredPackagingIndicator: string = '';
  public preferredSourcingIndicator: string = '';
  public previousEnterpriseProductIdentifier: string = '';
  public price: number;
  public pricingAgreementIdentifier: string = '';
  public pricingAgreementType: string = '';
  public productIdentifier: string = '';
  public sellerIdentifier: string = '';
  public sellerName: string = '';
  public sellerProductIdentifier: string = '';
  public sellerProductIdentifierType: string = '';
  public sellerType: string = '';
  public siteAddedDate: Date;
  public siteIpPackSerial: number;
  public siteItemIdentifier: string = '';
  public siteUpdatedDate: Date;
  public product: Product = new Product();
}
