export class NetContentTextList {
  public id: string;
  public name: string;


  constructor(obj?: NetContentTextList) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
  }
}
