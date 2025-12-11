export class Phone {
  public type: string;
  public number: string;

  constructor(obj?: any) {
    this.type = (obj && obj.hasOwnProperty('type')) ? obj.type : '';
    this.number = (obj && obj.hasOwnProperty('number')) ? obj.number : '';
  }

}
