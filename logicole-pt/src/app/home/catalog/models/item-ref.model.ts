import {OrganizationRef} from '@lc-app-models';

export class ItemRef {
  public id: string;
  public enterpriseProductIdentifier: string;
  public isHazardous: boolean;
  public isPreferredItem: boolean;
  public longItemDescription: string;
  public shortItemDescription: string;
  public manufacturer: string;
  public manufacturerCatalogNumber: string;
  public preferredProductIndicator: string;
  public commodityType: string;
  public ndc: string;
  public productNoun: string;
  public productType: string;
  public productImages: any[] = [];
  public latexCode: string;
  public managedByNodeRef: OrganizationRef;
  public productSubstituteGroup: string;
  public productGroup: string;
  public unspscCommodity: string;
  public deviceText: string;
  public deviceCode: string;



// for PT
  public image: any;

  constructor(obj?: ItemRef) {
    this.id = obj && obj.id || '';
    this.isHazardous = obj && obj.isHazardous;
    this.isPreferredItem = obj && obj.isPreferredItem;
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.shortItemDescription = obj && obj.shortItemDescription || '';
    this.longItemDescription = obj && obj.longItemDescription || '';
    this.manufacturer = obj && obj.manufacturer || '';
    this.manufacturerCatalogNumber = obj && obj.manufacturerCatalogNumber || '';
    this.commodityType = obj && obj.commodityType || '';
    this.ndc = obj && obj.ndc || '';
    this.productNoun = obj && obj.productNoun || '';
    this.productType = obj && obj.productType || '';
    this.latexCode = obj && obj.latexCode || '';
    this.managedByNodeRef = obj && obj.managedByNodeRef || null;
    this.productSubstituteGroup = obj && obj.productSubstituteGroup || '';
    this.productGroup = obj && obj.productGroup || '';
    this.unspscCommodity = obj && obj.unspscCommodity || '';
    this.deviceText = obj && obj.deviceText || '';
    this.deviceCode = obj && obj.deviceCode || '';
  }
}
