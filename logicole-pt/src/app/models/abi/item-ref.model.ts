import {ABiCatalogRecordRef} from './abi-catalog-record-ref.model';

export class ItemRef extends ABiCatalogRecordRef {
  public commodityType: string;
  public isHazardous: boolean;
  public isPreferredItem: boolean;
  public latexCode: string;
  public ndc: string;
  public preferredProductIndicator: string;

  constructor(obj?: ItemRef) {
    super(obj);
    this.commodityType = obj && obj.commodityType;
    this.isHazardous = obj && obj.isHazardous;
    this.isPreferredItem = obj && obj.isPreferredItem;
    this.latexCode = obj && obj.latexCode;
    this.ndc = obj && obj.ndc;
    this.preferredProductIndicator = obj && obj.preferredProductIndicator;
  }
}
