export class RequirementFundingSourceRef {
  public id: string;
  public code: string;

  constructor(obj?: RequirementFundingSourceRef) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
  }
}
