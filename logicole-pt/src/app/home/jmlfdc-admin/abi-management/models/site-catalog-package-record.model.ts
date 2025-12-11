
export class Package {
  public id: string;
  public ipPackSerial: number;
  public ipPackCd: string;
  public ipPackQty: number;



  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.ipPackSerial = obj && obj.ipPackSerial;
    this.ipPackCd = obj && obj.ipPackCd;
    this.ipPackQty = obj && obj.ipPackQty;

  }
}
