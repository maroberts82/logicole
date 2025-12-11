export class DmlssHostRef {
  public id: string;
  public dodaac: string;
  public hostname: string;
  public ip: string;

  constructor(obj?: DmlssHostRef) {
    this.id = obj && obj.id || '';
    this.dodaac = obj && obj.dodaac || '';
    this.hostname = obj && obj.hostname || '';
    this.ip = obj && obj.ip || '';
  }
}
