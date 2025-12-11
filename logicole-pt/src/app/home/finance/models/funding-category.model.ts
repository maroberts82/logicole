import { Balances } from './balances.model';
import {CommodityCodeRef} from '../../catalog/models/commodity-code-ref.model';

export class FundingCategory {
  public id: string;
  public name: string;
  public description: string;
  public financialCommodityCode: string;
  public financialCommodityCodeType: string;
  public objectClassCode: string;
  public resourceCode: string;
  public target: number;
  public status: string;
  public balances: Balances;
  public commodityCodeRef: CommodityCodeRef;

  //PT Only
  public parentTarget: number = 0.0;
}
