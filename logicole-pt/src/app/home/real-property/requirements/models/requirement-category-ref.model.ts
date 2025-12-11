export class RequirementCategoryRef {
  public id: string;
  public code: string;

  constructor(obj?: RequirementCategoryRef) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
  }
}
