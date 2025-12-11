import {OrganizationRef} from '@lc-app-models';
import {FundingNodeRef} from '../../finance/models/funding-node-ref.model';
import {RealPropertyFunding} from '../../real-property/models/real-property-funding.model';
import {RealPropertyFundingNodeSummary} from '../../real-property/models/real-property-funding-node-summary.model';

export class CmmsExpenseCenter {
  public id: string;
  public expenseCenterId: string;
  public expenseCenterDescription: string;
  public fiscalYear: string;
  public managedByNodeRef: OrganizationRef;
  public isDefault: boolean;
  public projectFundingNodeRef: FundingNodeRef;
  public expenseFundingNodeRef: FundingNodeRef;

  // PT only
  public projectCenterSelectedOption: RealPropertyFundingNodeSummary;
  public expenseCenterSelectedOption: RealPropertyFundingNodeSummary;
  public projectCenterSelectedOptionFormatted: string;
  public expenseCenterSelectedOptionFormatted: string;
  public isDefaultFormatted: string;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.expenseCenterId = obj && obj.expenseCenterId;
    this.expenseCenterDescription = obj && obj.expenseCenterDescription;
    this.fiscalYear = obj && obj.fiscalYear;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
    this.isDefault = obj && obj.isDefault || false;
    this.projectFundingNodeRef = obj && obj.projectFundingNodeRef ? new FundingNodeRef(obj.projectFundingNodeRef) : null;
    this.expenseFundingNodeRef = obj && obj.expenseFundingNodeRef ? new FundingNodeRef(obj.expenseFundingNodeRef) : null;
    this.isDefaultFormatted = obj && obj.isDefaultFormatted;
  }

}
