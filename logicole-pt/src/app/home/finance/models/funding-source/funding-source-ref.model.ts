
import {FinancialSystemRef} from '../financial-system-ref.model';
import {SLOA} from '../SLOA.model';
import {OrganizationRef} from '../../../../models/organization-ref.model';

export class FundingSourceRef {
  public id: string;
  public name: string;
  public type: string;
  public subType: string;
  public financialSystemRef: FinancialSystemRef = new FinancialSystemRef;
  public sloa: SLOA = new SLOA();
  public beginDate: Date;
  public endDate: Date;
  public startFiscalYear: string;
  public endFiscalYear: string;
  public owningOrg: OrganizationRef;
  public status: string;

  constructor(obj?: FundingSourceRef) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
    this.type = obj && obj.type;
    this.subType = obj && obj.subType;
    this.financialSystemRef = obj && obj.financialSystemRef;
    this.sloa = obj && obj.sloa || new SLOA();
    this.beginDate = obj && obj.beginDate;
    this.endDate = obj && obj.endDate;
    this.startFiscalYear = obj && obj.startFiscalYear;
    this.endFiscalYear = obj && obj.endFiscalYear;
    this.owningOrg = obj && obj.owningOrg;
    this.status = obj && obj.status;
  }
}

