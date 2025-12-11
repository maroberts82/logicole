export class HcpcsImplant {
  public id: string;
  public hcpcsCode: string;


  constructor(obj?: HcpcsImplant) {
    this.id = obj && obj.id;
    this.hcpcsCode = obj && obj.hcpcsCode;
  }
}
