export class OfferSummary {
  public id: string;
  public customerIdentifier: string;
  public organizationIdentifier: string;
  public siteItemIdentifier: string;
  public enterpriseProductIdentifier: string;
  public manufacturer: string;
  public manufacturerCatalogNumber: string;
  public sellerName: string;
  public packageUnitDescription: string;
  public price: number;
  public longItemDescription: string;
  public hcpcsCode: string;
  public unspscCode: number;
  public isEhrCatalogItem: boolean;

  // PT Display
  public unitPrice: string = '';
  public ehrEnabledString: string = '';
}
