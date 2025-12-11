export class BusinessContactRef {
  public id: string = '';
  public name: string = '';
  public types: Array<string>;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.name = obj && obj.name || '';
    this.types = obj && obj.types || [];
  }
}
