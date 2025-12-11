export class RequirementOverhead {
  public overheadType: string;
  public overheadCost: number;
  public overheadDescription: string;
  public overheadPercentage: number;
  public overheadAbsoluteValue: number;

  // PT only
  public isMarkedForDelete: boolean = false;
  public isNewRecord: boolean = false;

  constructor(obj?: RequirementOverhead) {
    this.overheadType = obj && obj.overheadType || null;
    this.overheadCost = obj && obj.overheadCost || null;
    this.overheadDescription = obj && obj.overheadDescription || '';
    this.overheadPercentage = obj && obj.overheadPercentage || null;
    this.overheadAbsoluteValue = obj && obj.overheadAbsoluteValue || null;

    // PT only
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
    this.isNewRecord = obj && obj.isNewRecord || false;
  }
}
