export class Capacity {
  public capacityUnit: string = '';
  public capacityValue: string = '';
  public isMarkedForDelete: boolean = false;

  constructor(obj?: any) {
    this.capacityUnit = (obj && obj.hasOwnProperty('capacityUnit')) ? obj.capacityUnit : '';
    this.capacityValue = (obj && obj.hasOwnProperty('capacityValue')) ? obj.capacityValue : '';
    this.isMarkedForDelete = (obj && obj.hasOwnProperty('isMarkedForDelete')) ? obj.isMarkedForDelete : false;
  }
}
