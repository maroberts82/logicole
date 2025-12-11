export class SiteRef {
  public id: string;
  public name: string;
  public rpsuid: string;
  public hashValue: number;

  constructor(obj?: SiteRef) {
    this.id = obj && obj.id || null;
    this.name = obj && obj.name || null;
    this.rpsuid = obj && obj.rpsuid || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
