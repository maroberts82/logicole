export class ManufacturerRef {
  public id: string = '';
  public manufacturerName: string = '';
  public manufacturerCode: string = '';

  /*PT only*/
  public manufacturerNameCode: string = '';

  constructor(obj?: ManufacturerRef) {
    this.id = obj && obj.id || '';
    this.manufacturerName = obj && obj.manufacturerName || '';
    this.manufacturerCode = obj && obj.manufacturerCode || '';
  }
}
