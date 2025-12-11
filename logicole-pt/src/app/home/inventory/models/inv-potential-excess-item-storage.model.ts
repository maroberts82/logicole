export class InvPotentialExcessItemStorage {
  public itemStorageId: string;
  public onHandQty: number;
  public potentialExcessQty: number;
  public reportedExcessQty: number;
  public lotNumber: string;
  public expirationDate: Date;
  public revisedExpirationDate: Date;  // to be used in future when SLEP is integrated
  public manufacturedDate: Date;

  // used only by the PT
  public adjustmentToReportedExcessQty: number;

  constructor(obj?: InvPotentialExcessItemStorage) {
    this.itemStorageId = obj && obj.itemStorageId || '';
    this.onHandQty = obj && obj.onHandQty || 0;
    this.potentialExcessQty = obj && obj.potentialExcessQty || 0;
    this.reportedExcessQty = obj && obj.reportedExcessQty || 0;
    this.lotNumber = obj && obj.lotNumber || '';
    if (obj && obj.expirationDate) {
      this.expirationDate = new Date(obj.expirationDate);
    } else {
      this.expirationDate = null;
    }
    if (obj && obj.revisedExpirationDate) {
      this.revisedExpirationDate = new Date(obj.revisedExpirationDate);
    } else {
      this.revisedExpirationDate = null;
    }
    if (obj && obj.manufacturedDate) {
      this.manufacturedDate = new Date(obj.manufacturedDate);
    } else {
      this.manufacturedDate = null;
    }

    this.adjustmentToReportedExcessQty = obj && obj.adjustmentToReportedExcessQty || 0;
  }
}
