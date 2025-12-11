import {SourcePackaging} from './sourcePackaging.model';
export class Sources {
  public sosSerial: number;
  public sosCd: string;
  public sosTypeCd: string;
  public supplierNm: string;
  public typeItemId: string;
  public vendItemNum: string;
  public deleteInd: string;
  public commercialSosInd: string;
  public rptPvUsageInd: string;
  public lpInd: string;
  public pvStocked: string;
  public ipPackSerial: number;
  public dropShipFeeInd: string;
  public dropShipOnlyInd: string;
  public packaging: Array<SourcePackaging>;

  constructor(obj?: any);
  constructor(obj: Sources){
    this.sosSerial = obj && obj.sosSerial || null;
    this.sosCd = obj && obj.sosCd || null;
    this.sosTypeCd = obj && obj.sosTypeCd || null;
    this.supplierNm = obj && obj.supplierNm || null;
    this.typeItemId = obj && obj.typeItemId || null;
    this.vendItemNum = obj && obj.vendItemNum || null;
    this.deleteInd = obj && obj.deleteInd || null;
    this.commercialSosInd = obj && obj.commercialSosInd || null;
    this.rptPvUsageInd = obj && obj.rptPvUsageInd || null;
    this.lpInd = obj && obj.lpInd || null;
    this.pvStocked = obj && obj.pvStocked || null;
    this.ipPackSerial = obj && obj.ipPackSerial || null;
    this.dropShipFeeInd = obj && obj.dropShipFeeInd || null;
    this.dropShipOnlyInd = obj && obj.dropShipOnlyInd || null;
    this.packaging = obj && obj.packaging || [];
  }
}
