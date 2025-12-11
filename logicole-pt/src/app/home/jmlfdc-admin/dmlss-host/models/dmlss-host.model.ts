export class DmlssHost {
  public id: string;
  public dodaac: string;
  public hostname: string;
  public ip: string;
  public isFacilitySyncEnabled: boolean;
  public isRPFuncEnabled: boolean = true;

  // PT Display fields
  public sqlConnectionStatus: string = '';
  public sqlErrorMessage: string = '';
  public sqlLastConnectionAttempt: Date;

  public httpConnectionStatus: string = '';
  public httpErrorMessage: string = '';
  public httpLastConnectionAttempt: Date;

  constructor(obj?: DmlssHost) {
    this.id = obj && obj.id || '';
    this.dodaac = obj && obj.dodaac || '';
    this.hostname = obj && obj.hostname || '';
    this.ip = obj && obj.ip || '';
    this.isFacilitySyncEnabled = obj && obj.isFacilitySyncEnabled || false;
    this.isRPFuncEnabled = obj && obj.isRPFuncEnabled || true;
  }
}

