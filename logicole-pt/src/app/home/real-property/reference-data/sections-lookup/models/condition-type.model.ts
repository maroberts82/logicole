export class ConditionType {
  public minIndex: number;
  public maxIndex: number;
  public displayText: string;
  public type: string;
  public name: string;

  constructor(obj?: ConditionType) {
    this.name = obj && obj.name || null;
    this.minIndex = obj && obj.minIndex || null;
    this.maxIndex = obj && obj.maxIndex || null;
    this.displayText = obj && obj.displayText || null;
    this.type = obj && obj.type || null;
  }
}
