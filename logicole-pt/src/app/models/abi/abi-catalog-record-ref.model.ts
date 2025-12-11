import {CriticalItemCategoryRef} from './critical-item-category-ref.model';

export class ABiCatalogRecordRef {
  public id: string;
  public enterpriseProductIdentifier: string;
  public shortItemDescription: string;
  public commonModel: string;
  public criticalItemCategoryRef: CriticalItemCategoryRef;
  public manufacturer: string;
  public productNoun: string;
  public productType: string;
  public manufacturerCatalogNumber: string;
  public ndc: string;
  public productComposition: string;
  public longItemDescription: string;
  public deviceText: string;
  public deviceCode: string;
  public deviceClassCode: string;
  public deviceClassText: string;

  constructor(obj?: ABiCatalogRecordRef) {
    this.id = obj && obj.id;
    this.enterpriseProductIdentifier = obj && obj.enterpriseProductIdentifier;
    this.shortItemDescription = obj && obj.shortItemDescription;
    this.commonModel = obj && obj.commonModel;
    this.criticalItemCategoryRef = obj && obj.criticalItemCategoryRef || new CriticalItemCategoryRef();
    this.manufacturer = obj && obj.manufacturer;
    this.productNoun = obj && obj.productNoun;
    this.productType = obj && obj.productType;
    this.manufacturerCatalogNumber = obj && obj.manufacturerCatalogNumber;
    this.ndc = obj && obj.ndc;
    this.productComposition = obj && obj.productComposition;
    this.longItemDescription = obj && obj.longItemDescription;
    this.deviceText = obj && obj.deviceText;
    this.deviceCode = obj && obj.deviceCode;
    this.deviceClassCode = obj && obj.deviceClassCode;
    this.deviceClassText = obj && obj.deviceClassText;
  }
}
