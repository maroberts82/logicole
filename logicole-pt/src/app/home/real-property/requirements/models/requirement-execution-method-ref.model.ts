export class RequirementExecutionMethodRef {
  public id: string;
  public code: string;

  constructor(obj?: RequirementExecutionMethodRef) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
  }
}
