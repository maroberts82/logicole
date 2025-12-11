import {OrganizationRef} from '@lc-app-models';
import {FundingNodeRef} from '../../finance/models/funding-node-ref.model';

export class AssemblageFinanceData {

  public organizationRef: OrganizationRef;
  public fiscalYear: string;
  public fundNumber: string;
  public projectCenter: string;
  public fundType: string;
  public fundSource: string;
  public expirationDate: string;

  public direct: FundingNodeRef;
  public sales: FundingNodeRef;
  public expenseCenters: FundingNodeRef[];

  constructor(obj?: any) {
    this.organizationRef = obj && obj.id || null;
    this.fiscalYear = obj && obj.fiscalYear || '';
    this.fundNumber = obj && obj.fundNumber || '';
    this.projectCenter = obj && obj.projectCenter || '';
    this.fundType = obj && obj.fundType || '';
    this.fundSource = obj && obj.fundSource || '';
    this.expirationDate = obj && obj.expirationDate || '';
    this.direct = obj && obj.direct || null;
    this.sales = obj && obj.sales || null;
    this.expenseCenters = obj && obj.expenseCenters || null;
  }
}
