export class ConditionCodeRef {
  public id: string;
  public code: string;
  public name: string;
  public hashValue: number;

  constructor(obj?: ConditionCodeRef) {
    this.id = obj && obj.id || null;
    this.code = obj && obj.code || null;
    this.name = obj && obj.name || null;
    this.hashValue = obj && obj.hashValue || 0;
  }
}
