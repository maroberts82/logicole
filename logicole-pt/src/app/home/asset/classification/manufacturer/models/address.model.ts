export class Address {
  public title: string;
  public line1: string;
  public line2: string;
  public city: string;
  public state: string;
  public zip: string;
  public country: string;

  constructor(obj?: any) {
    this.title = obj && obj.title || '';
    this.line1 = obj && obj.line1 || '';
    this.line2 = obj && obj.line2 || '';
    this.city = obj && obj.city || '';
    this.state = obj && obj.state || '';
    this.zip = obj && obj.zip || '';
    this.country = obj && obj.country || '';
  }
}
