export class PriorityCode {
  public code: string;
  public description: string;
  public designator: string;
  public value: string;

  // PT only
  public displayText: string;

  constructor(obj?: PriorityCode) {
    this.code = obj && obj.code || '';
    this.description = obj && obj.description || '';
    this.designator = obj && obj.designator || '';
    this.value = obj && obj.value || '';
  }
}
