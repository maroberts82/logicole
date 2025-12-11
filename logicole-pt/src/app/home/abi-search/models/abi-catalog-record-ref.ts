import {CriticalItemCategoryRef} from '../../jmlfdc-admin/abi-management/models/critical-item-category-record.model';

export class ABiCatalogRecordRef {
  public enterpriseProductIdentifier: string;
  public shortItemDescription: string;
  public criticalItemCategoryRef: CriticalItemCategoryRef;
  public manufacturer: string;
  public productNoun: string;
  public productType: string;
  public longItemDescription: string;
  public productComposition: string;
  public manufacturerCatalogNumber: string;
  public ndc: string;

  constructor();
  constructor(obj?: ABiCatalogRecordRef) {
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier || '';
    this.shortItemDescription = obj && obj.shortItemDescription || '';
    this.criticalItemCategoryRef = obj && obj.criticalItemCategoryRef || null;
    this.manufacturer = obj && obj.manufacturer || '';
    this.productNoun = obj && obj.productNoun || '';
    this.productType = obj && obj.productType || '';
    this.longItemDescription = obj && obj.longItemDescription || '';
    this.productComposition = obj && obj.productComposition || '';
    this.manufacturerCatalogNumber = obj && obj.manufacturerCatalogNumber || '';
    this.ndc = obj && obj.ndc || '';
  }
}
