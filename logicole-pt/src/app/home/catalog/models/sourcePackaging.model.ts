export class SourcePackaging {
  public ipPackSerial: number;
  public burdenedPriceAmt: number;
  public ipPackLevel: number;
  public ipPackCd: string;
  public ipPackQty: number;
  public lowUomInd: string;
  public medAirBridgeInd: string;
  public packPriceAmt: number;
  public taxAmt: number;
  public sosCd: string;
  public sosSerial: number;

  constructor(obj?: any);
  constructor(obj: SourcePackaging){
    this.ipPackSerial = obj && obj.ipPackSerial || null;
    this.burdenedPriceAmt = obj && obj.burdenedPriceAmt || null;
    this.ipPackLevel = obj && obj.ipPackLevel || null;
    this.ipPackCd = obj && obj.ipPackCd || null;
    this.ipPackQty = obj && obj.ipPackQty || null;
    this.lowUomInd = obj && obj.lowUomInd || null;
    this.medAirBridgeInd = obj && obj.medAirBridgeInd || null;
    this.packPriceAmt = obj && obj.packPriceAmt || null;
    this.taxAmt = obj && obj.taxAmt || null;
    this.sosCd = obj && obj.sosCd || null;
    this.sosSerial = obj && obj.sosSerial || null;
  }
}
