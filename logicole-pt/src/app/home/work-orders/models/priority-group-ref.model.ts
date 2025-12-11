export class PriorityGroupRef {
  public id: string;
  public name: string;
  public priority: number;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.name = obj && obj.name;
    this.priority = obj && obj.priority;
  }
}
