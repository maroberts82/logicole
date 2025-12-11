export class SpecialtyRef {
  public id: string;
  public code: string;
  public name: string;

  constructor(obj?: SpecialtyRef) {
    this.id = obj && obj.id;
    this.code = obj && obj.code;
    this.name = obj && obj.name;
  }
}
