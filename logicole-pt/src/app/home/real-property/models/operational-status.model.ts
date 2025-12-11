export class OperationalStatus {
  public id: string;
  public code: string;
  public title: string;
  public definition: string;

  constructor(obj?: OperationalStatus) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
    this.title = obj && obj.title || '';
    this.definition = obj && obj.definition || '';
  }
}
