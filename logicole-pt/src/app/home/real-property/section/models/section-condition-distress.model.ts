export class SectionConditionDistress {
  public subcomponentName: string = '';
  public subcomponentUomCode: string = '';
  public subcomponentQuantity: number = 0;
  public distressText: string = '';
  public distressSeverityText: string = '';
  public distressQuantity: number = 0;
  public densityPercentText: string = '';
  public criticalIndicator: string = '';
  public emergencyServiceCallInd: string = '';
  public emergencyServiceCallNumber: string = '';
  public emergencyServiceCallDate: Date;

  // PT only
  public isNewRecord: boolean = false;
  public isMarkedForDelete: boolean = false;

  constructor(obj?: SectionConditionDistress) {
    this.subcomponentName = obj && obj.subcomponentName || '';
    this.subcomponentUomCode = obj && obj.subcomponentUomCode || '';
    this.subcomponentQuantity = obj && obj.subcomponentQuantity || 0;
    this.distressText = obj && obj.distressText || '';
    this.distressSeverityText = obj && obj.distressSeverityText || '';
    this.distressQuantity = obj && obj.distressQuantity || 0;
    this.densityPercentText = obj && obj.densityPercentText || '';
    this.criticalIndicator = obj && obj.criticalIndicator || '';
    this.emergencyServiceCallInd = obj && obj.emergencyServiceCallInd || '';
    this.emergencyServiceCallNumber = obj && obj.emergencyServiceCallNumber || '';
    this.emergencyServiceCallDate = obj && obj.emergencyServiceCallDate || null;

    // PT only
    this.isNewRecord = obj && obj.isNewRecord || false;
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
  }

  public getServerObject(): any {
    const { isNewRecord, isMarkedForDelete, ...rest } = this;
    return rest;
  }
}
