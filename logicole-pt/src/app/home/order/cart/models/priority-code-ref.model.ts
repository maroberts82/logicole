export class PriorityCodeRef {
  public id?: string;
  public code: string;
  public description: string;
  public designator: string;
  public value: string;

  constructor(obj?: PriorityCodeRef) {
    this.id = obj && obj.id;
    this.code = obj && obj.code;
    this.description = obj && obj.description;
    this.designator = obj && obj.designator;
    this.value = obj && obj.value;
  }
}
