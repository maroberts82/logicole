export class MainAccountCode {
  public id: string;
  public code: string;
  public description: string;

  constructor(obj?: MainAccountCode) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.description = obj && obj.description || null;
  }
}
