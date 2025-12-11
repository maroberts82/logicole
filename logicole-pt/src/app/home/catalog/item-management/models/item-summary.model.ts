import {OrganizationRef} from '@lc-app-models';

export class ItemSummary {
  public id: string = '';
  public enterpriseProductIdentifier: string = ``;
  public longItemDescription: string = '';
  public manufacturer: string = '';
  public manufacturerCatalogNumber: string = '';
  public ndc: string = '';
  public nsn: string = '';
  public commodityType: string = '';
  public productNoun: string = '';
  public productType: string = '';
  public productGroup: string;
  public productSubstituteGroup: string;
  public isPreferredItem: boolean;
  public productImages: any[] = [];
  public brandGeneric: string = '';
  public brandName: string = '';
  public genericName: string = '';
  public latexCode: string = '';
  public catalogSource: string = '';
  public managedByNodeRef: OrganizationRef;
  public totalCatalogRecords: number;
  public preferredProductIndicator:string;

  // PT only
  public selected: boolean = false;
  public image: any;

  constructor(obj?: ItemSummary) {
    this.id = obj && obj.id || '';
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.longItemDescription = obj && obj.longItemDescription || '';
    this.manufacturer = obj && obj.manufacturer || '';
    this.manufacturerCatalogNumber = obj && obj.manufacturerCatalogNumber || '';
    this.ndc = obj && obj.ndc || '';
    this.nsn = obj && obj.nsn || '';
    this.commodityType = obj && obj.commodityType || '';
    this.productNoun = obj && obj.productNoun || '';
    this.productType = obj && obj.productType || '';
    this.productGroup = obj && obj.productGroup;
    this.productSubstituteGroup = obj && obj.productSubstituteGroup;
    this.isPreferredItem = obj && obj.isPreferredItem || false ;
    this.brandGeneric = obj && obj.brandGeneric || '';
    this.brandName = obj && obj.brandName || '';
    this.genericName = obj && obj.genericName || '';
    this.latexCode = obj && obj.latexCode || '';
    this.catalogSource = obj && obj.catalogSource || '';
    this.managedByNodeRef = obj && obj.managedByNodeRef;
    this.totalCatalogRecords = obj && obj.totalCatalogRecords|| 0;
    this.preferredProductIndicator = obj && obj.preferredProductIndicator||'N';

    // PT only
    this.selected = obj && obj.selected || false;
  }
}
