export class MainAccountRef {
  public id: string;
  public code: string;
  public departmentRegularCode: string;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.code = obj && obj.code;
    this.departmentRegularCode = obj && obj.departmentRegularCode;
  }
}
