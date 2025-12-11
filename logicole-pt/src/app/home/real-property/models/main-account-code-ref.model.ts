export class MainAccountCodeRef {
  public id: string;
  public code: string;
  public name: string;
  public hashValue: number;

  constructor(obj?: MainAccountCodeRef) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
    this.name = obj && obj.name || '';
    this.hashValue = obj && obj.hashValue || 0;
  }
}
