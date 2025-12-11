export class SlepLotStatus {
  public statusCode: number;
  public statusDescription: string;
  public isFdaLotStatus?: boolean;

  constructor(obj?: SlepLotStatus) {
    this.statusCode = obj && obj.statusCode || null;
    this.statusDescription = obj && obj.statusDescription || null;
    this.isFdaLotStatus = obj && obj.isFdaLotStatus || false;
  }
}
