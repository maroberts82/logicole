export class RequirementDescription {
  public id: string;
  public description: string;

  constructor(obj?: RequirementDescription) {
    this.id = obj && obj.id || '';
    this.description = obj && obj.description || '';
  }
}
