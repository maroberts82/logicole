export class AddressCity {
  public code: string;
  public name: string;

  constructor(obj?: AddressCity) {
    this.code = obj && obj.code || '';
    this.name = obj && obj.name || '';
  }
}
