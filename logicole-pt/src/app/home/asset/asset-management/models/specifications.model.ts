export class Specifications {
  public specificationUnit: string = '';
  public specificationValue: string = '';
  public isMarkedForDelete: boolean = false;

  constructor(obj?: any) {
    this.specificationUnit = (obj && obj.hasOwnProperty('specificationUnit')) ? obj.specificationUnit : '';
    this.specificationValue = (obj && obj.hasOwnProperty('specificationValue')) ? obj.specificationValue : '';
    this.isMarkedForDelete = (obj && obj.hasOwnProperty('isMarkedForDelete')) ? obj.isMarkedForDelete : false;
  }
}
