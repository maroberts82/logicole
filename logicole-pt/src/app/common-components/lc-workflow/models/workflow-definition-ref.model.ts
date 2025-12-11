export class WorkflowDefinitionRef {
  public name: string;

  constructor(obj?: any) {
    this.name = obj && obj.name;
  }
}
