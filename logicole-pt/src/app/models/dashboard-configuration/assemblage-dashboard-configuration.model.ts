export class AssemblageDashboardConfiguration {

  public assemblageInventoriesDueIn30Days: boolean;
  public assemblageInventoriesDueIn60Days: boolean;
  public assemblageInventoriesDueIn90Days: boolean;
  public assemblageInventoriesDueIn180Days: boolean;
  public assemblageInventoriesDueIn12Months: boolean;
  public assemblageInventoriesDueIn24Months: boolean;
  public assemblagesWithPastDueInventories: boolean;
  public assemblagesWithoutBuildControlNumber: boolean;
  public assemblagesWithoutInventoryCycle: boolean;
  public assemblagesWithoutFundLog: boolean;

  constructor(obj?: any) {
    this.assemblageInventoriesDueIn30Days = obj && obj.assemblageInventoriesDueIn30Days || false;
    this.assemblageInventoriesDueIn60Days = obj && obj.assemblageInventoriesDueIn60Days || false;
    this.assemblageInventoriesDueIn90Days = obj && obj.assemblageInventoriesDueIn90Days || false;
    this.assemblageInventoriesDueIn180Days = obj && obj.assemblageInventoriesDueIn180Days || false;
    this.assemblageInventoriesDueIn12Months = obj && obj.assemblageInventoriesDueIn12Months || false;
    this.assemblageInventoriesDueIn24Months = obj && obj.assemblageInventoriesDueIn24Months || false;
    this.assemblagesWithPastDueInventories = obj && obj.assemblagesWithPastDueInventories || false;
    this.assemblagesWithoutBuildControlNumber = obj && obj.assemblagesWithoutBuildControlNumber || false;
    this.assemblagesWithoutInventoryCycle = obj && obj.assemblagesWithoutInventoryCycle || false;
    this.assemblagesWithoutFundLog = obj && obj.assemblagesWithoutFundLog || false;
  }
}
