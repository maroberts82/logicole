import {FundingSourceRef} from './funding-source/funding-source-ref.model';

export class FundingNodeRef {
  public id: string;
  public name: string;
  public description: string;
  public fiscalYear: string;
  public fundingSourceRefs: FundingSourceRef[] = new Array<FundingSourceRef>();
  public target: number;

  constructor(obj?: FundingNodeRef) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
    this.description = obj && obj.description;
    this.fiscalYear = obj && obj.fiscalYear;
    this.fundingSourceRefs = obj && obj.fundingSourceRefs;
    this.target = obj && obj.target;
  }
}
