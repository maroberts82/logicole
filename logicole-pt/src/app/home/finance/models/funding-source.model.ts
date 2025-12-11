import {FinancialSystemRef} from './financial-system-ref.model';
import {SLOA} from './SLOA.model';
import {FundingSourceField} from './funding-source-field.model';
import {OrganizationRef} from '@lc-app-models';
import {Metadata} from '../../../models/metadata.model';

export class FundingSource {
  public id: string;
  public name: string;
  public description: string;
  public owningOrg: OrganizationRef = new OrganizationRef();
  public status: string;
  public type: string;
  public subType: string;
  public duration: number;
  public beginDate: Date;
  public endDate: Date;
  public startFiscalYear: string;
  public endFiscalYear: string;
  public expirationDate: string;
  public memorandumReason: string;
  public target: number = 0;
  public financialSystemRef: FinancialSystemRef = new FinancialSystemRef();
  public sloa: SLOA = new SLOA();
  public financialSystemFields: Array<FundingSourceField> = [];
  public isEditable: boolean = true;
  public cumulativeFundAmount: number = 0;
  public retiredDate: Date;
  public fundIdentification: string;
  public _metadata: Metadata;
}
