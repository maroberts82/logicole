export class RegulatoryComplianceSubject {
  public id: string;
  public name: string;

  constructor(obj?: RegulatoryComplianceSubject) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
  }
}
