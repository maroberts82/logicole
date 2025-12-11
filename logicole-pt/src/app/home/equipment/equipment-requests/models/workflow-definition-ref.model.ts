export class WorkflowDefinitionRef {
  public id: string;

  constructor(obj?: WorkflowDefinitionRef) {
    this.id = obj && obj.id || null;
  }
}
