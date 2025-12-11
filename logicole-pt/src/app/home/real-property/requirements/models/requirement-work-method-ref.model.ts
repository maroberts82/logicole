export class RequirementWorkMethodRef {
  public id: string;
  public code: string;

  constructor(obj?: RequirementWorkMethodRef) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
  }
}
