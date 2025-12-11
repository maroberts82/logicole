export class RoomMeasurement {
  public roomId: string = '';
  public size: number = 0;
  public sizeUnit: string = '';
  public perimeter: number = 0;
  public perimeterUnit: string = '';
  public ceilingHeight: number = 0;
  public ceilingHeightUnit: string = '';
  public length: number = 0;
  public lengthUnit: string = '';
  public width: number = 0;
  public widthUnit: string = '';
  public exteriorGrossArea: number = 0;
  public exteriorGrossAreaUnit: string = '';
  public usableHeight: number = 0;
  public usableHeightUnit: string = '';
  public interiorGrossArea: number = 0;
  public interiorGrossAreaUnit: string = '';
  public netArea: number = 0;
  public netAreaUnit: string = '';

  constructor(obj?: RoomMeasurement) {
    this.roomId = obj && obj.roomId || '';
    this.size = obj && obj.size || 0;
    this.sizeUnit = obj && obj.sizeUnit || '';
    this.perimeter = obj && obj.perimeter || 0;
    this.perimeterUnit = obj && obj.perimeterUnit || '';
    this.ceilingHeight = obj && obj.ceilingHeight || 0;
    this.ceilingHeightUnit = obj && obj.ceilingHeightUnit || '';
    this.length = obj && obj.length || 0;
    this.lengthUnit = obj && obj.lengthUnit || '';
    this.width = obj && obj.width || 0;
    this.widthUnit = obj && obj.widthUnit || '';
    this.exteriorGrossArea = obj && obj.exteriorGrossArea || 0;
    this.exteriorGrossAreaUnit = obj && obj.exteriorGrossAreaUnit || '';
    this.usableHeight = obj && obj.usableHeight || 0;
    this.usableHeightUnit = obj && obj.usableHeightUnit || '';
    this.interiorGrossArea = obj && obj.interiorGrossArea || 0;
    this.interiorGrossAreaUnit = obj && obj.interiorGrossAreaUnit || '';
    this.netArea = obj && obj.netArea || 0;
    this.netAreaUnit = obj && obj.netAreaUnit || '';
  }
}
