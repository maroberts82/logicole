export class RoomDiscrepancy {
  public roomNumber: string = '';
  public localName: string = '';

  public discrepancyType: string = '';

  public floorPlanArea: number = 0;
  public floorPlanPerimeter: number = 0;
  public floorPlanAreaUnit: string = '';
  public floorPlanPerimeterUnit: string = '';
  
  public databaseArea: number = 0;
  public databasePerimeter: number = 0;
  public databaseAreaUnit: string = '';
  public databasePerimeterUnit: string = '';

  public areaDifference: number = 0;
  public perimeterDifference: number = 0;

  public selected: boolean = false;

  constructor(obj?: RoomDiscrepancy) {
    this.roomNumber = obj && obj.roomNumber || '';
    this.localName = obj && obj.localName || '';

    this.discrepancyType = obj && obj.discrepancyType || '';

    this.floorPlanArea = obj && obj.floorPlanArea || 0;
    this.floorPlanPerimeter = obj && obj.floorPlanPerimeter || 0;
    this.floorPlanAreaUnit = obj && obj.floorPlanAreaUnit || '';
    this.floorPlanPerimeterUnit = obj && obj.floorPlanPerimeterUnit || '';

    this.databaseArea = obj && obj.databaseArea || 0;
    this.databasePerimeter = obj && obj.databasePerimeter || 0;
    this.databaseAreaUnit = obj && obj.databaseAreaUnit || '';
    this.databasePerimeterUnit = obj && obj.databasePerimeterUnit || '';

    this.areaDifference = obj && obj.areaDifference || 0;
    this.perimeterDifference = obj && obj.perimeterDifference || 0;
    this.selected = obj && obj.selected || false;
  }
}
