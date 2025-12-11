export class AddressCounty {
  public code: string;
  public name: string;

  constructor(obj?: AddressCounty) {
    this.code = obj && obj.code || '';
    this.name = obj && obj.name || '';
  }
}
