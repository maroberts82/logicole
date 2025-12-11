export class RequirementValidation {
  public validationDate: Date;
  public validationSource: string;

  constructor(obj?: RequirementValidation) {
    this.validationDate = obj && obj.validationDate || null;
    this.validationSource = obj && obj.validationSource || '';
  }
}
