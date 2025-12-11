export class ProjectEstimate {
  public estimateSource: string = '';
  public estimateSourceType: string = '';
  public estimateDate: Date;
  public estimatorName: string = '';
  public estimatorPhone: string = '';
  public estimatorEmail: string = '';
  public estimateDesignAmt: number;
  public estimateWorkAmt: number;
  public temporaryFacilityCostAmt: number;
  public equipmentCostAmt: number;
  public designStatus: string = '';

  // PT only
  public isMarkedForDelete: boolean = false;
  public isNewRecord: boolean = false;

  constructor(obj?: ProjectEstimate) {
    this.estimateSource = obj && obj.estimateSource || '';
    this.estimateSourceType = obj && obj.estimateSourceType || '';
    this.estimateDate = obj && obj.estimateDate || null;
    this.estimatorName = obj && obj.estimatorName || '';
    this.estimatorPhone = obj && obj.estimatorPhone || '';
    this.estimatorEmail = obj && obj.estimatorEmail || '';
    this.estimateDesignAmt = obj && obj.estimateDesignAmt || 0;
    this.estimateWorkAmt = obj && obj.estimateWorkAmt || 0;
    this.temporaryFacilityCostAmt = obj && obj.temporaryFacilityCostAmt || 0;
    this.equipmentCostAmt = obj && obj.equipmentCostAmt || 0;
    this.designStatus = obj && obj.designStatus || '';
  }
}
