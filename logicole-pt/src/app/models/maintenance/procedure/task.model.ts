export class Task {
  public taskId: string;
  public statement: string;
  public text: string;

  public isMarkedForDelete: boolean;

  constructor(obj?: Task) {
    this.taskId = obj && obj.taskId;
    this.statement = obj && obj.statement;
    this.text = obj && obj.text;
  }
}
