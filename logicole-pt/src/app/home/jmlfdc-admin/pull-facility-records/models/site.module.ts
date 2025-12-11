export class DmlssSite {
  public dodaac: string;
  public hostname: string;
  public ip: string;

  constructor(obj?: DmlssSite) {
    this.dodaac = obj && obj.dodaac || '';
    this.hostname = obj && obj.hostname || '';
    this.ip = obj && obj.ip || '';
  }
}
