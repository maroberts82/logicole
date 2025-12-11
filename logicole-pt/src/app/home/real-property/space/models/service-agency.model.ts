export class ServiceAgency {
  public code: string;
  public name: string;

  constructor(obj?: ServiceAgency) {
    this.code = obj && obj.code || null;
    this.name = obj && obj.name || null;
  }
}
