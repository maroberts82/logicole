export class ProjectJustification {
  public id: string;
  public justification: string;

  constructor(obj?: ProjectJustification) {
    this.id = obj && obj.id || '';
    this.justification = obj && obj.justification || '';
  }
}
