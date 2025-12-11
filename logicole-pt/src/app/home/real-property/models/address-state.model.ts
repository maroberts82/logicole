export class AddressState {
  public code: string;
  public name: string;

  constructor(obj?: AddressState) {
    this.code = obj && obj.code || '';
    this.name = obj && obj.name || '';
  }
}
