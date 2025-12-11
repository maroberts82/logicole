import {FinancialSystemRef} from './financial-system-ref.model';
import {OrganizationRef} from '@lc-app-models';

export class FundCode {
  public id: any;
  public code: string;
  public description: string;
  public isEquipmentVisible: boolean;
  public financialSystemRef: FinancialSystemRef;
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.code = obj && obj.code;
    this.description = obj && obj.description;
    this.isEquipmentVisible = obj && obj.isEquipmentVisible;
    this.financialSystemRef = obj && obj.financialSystemRef;
    this.managedByNodeRef = obj && obj.managedByNodeRef;

  }

}
