import {FinancialSystemRef} from './financial-system-ref.model';
import {OrganizationRef} from '@lc-app-models';

export class CommodityCode {
  public id: string;
  public code: string;
  public type: string;
  public name: string;
  public commodityClassName: string;
  public commodityType: string;
  public usageType: string[];
  public objectClassCode: string;
  public objectSubClassCode: string;
  public financialSystemRef: FinancialSystemRef;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.code = obj && obj.code;
    this.type = obj && obj.type;
    this.name = obj && obj.name;
    this.commodityClassName = obj && obj.commodityClassName;
    this.commodityType = obj && obj.commodityType;
    this.usageType = obj && obj.usageType || [];
    this.objectClassCode = obj && obj.objectClassCode;
    this.objectSubClassCode = obj && obj.objectSubClassCode;
    this.financialSystemRef = obj && obj.financialSystemRef;
    this.managedByNodeRef = (obj && obj.managedByNodeRef);
  }
}
