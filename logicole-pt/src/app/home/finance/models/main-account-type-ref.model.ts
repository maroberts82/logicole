export class MainAccountTypeRef {
  public id: any;
  public code: string;
  public description: string;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.code = obj && obj.code;
    this.description = obj && obj.description;
  }
}
