export class AddressCountry {
  public code: string;
  public name: string;

  constructor(obj?: AddressCountry) {
    this.code = obj && obj.code || '';
    this.name = obj && obj.name || '';
  }
}
