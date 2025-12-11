export class HazardTypeRef {
  public id: string;
  public name: string;
  public hashValue: number;

  constructor(obj?: any) {
    this.id = (obj && obj.hasOwnProperty('id')) ? obj.id : null;
    this.name = (obj && obj.hasOwnProperty('name')) ? obj.name : null;
    this.hashValue = (obj && obj.hasOwnProperty('hashValue')) ? obj.hashValue : 0;
  }
}
