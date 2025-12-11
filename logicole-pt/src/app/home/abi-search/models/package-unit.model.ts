export class PackageUnit {
  public id: string;
  public ansiPackUnit: string;
  public dodPackUnit: string;
  public packText: string;
  public isPackUnit: boolean;
  public isSizeUnit: boolean;
  public isWeightUnit: boolean;

  constructor(obj?: PackageUnit) {
    this.id = obj && obj.id;
    this.ansiPackUnit = obj && obj.ansiPackUnit;
    this.dodPackUnit = obj && obj.dodPackUnit;
    this.packText = obj && obj.packText;
    this.isPackUnit = obj && obj.isPackUnit;
    this.isSizeUnit = obj && obj.isSizeUnit;
    this.isWeightUnit = obj && obj.isWeightUnit;
  }
}
