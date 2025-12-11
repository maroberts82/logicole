import {CommodityCodeRef} from '../../catalog/models/commodity-code-ref.model';

export class AssemblageItemRef {

  public id: string = '';
  public minimumQuantityAllowance: number;
  public isCommingled: boolean;
  public commodityCodeRef: CommodityCodeRef;
  public expirationType: string = '';

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.minimumQuantityAllowance = obj && obj.minimumQuantityAllowance || 0;
    this.isCommingled = obj && obj.isCommingled;
    this.commodityCodeRef = obj && obj.commodityCodeRef || new CommodityCodeRef();
    this.expirationType = obj && obj.expirationType || '';
  }
}
