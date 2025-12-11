export class RequirementJustification {
  public id: string;
  public justification: string;

  constructor(obj?: RequirementJustification) {
    this.id = obj && obj.id || '';
    this.justification = obj && obj.justification || '';
  }
}
