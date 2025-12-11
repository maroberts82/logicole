export class ProjectPriority {
  public projectPriorityType: string = '';
  public priorityNumber: number;
  public priorityValue: string;

  public isNewRecord: boolean = false;
  public isMarkedForDelete: boolean = false;

  constructor(obj?: ProjectPriority) {
    this.projectPriorityType = obj && obj.projectPriorityType || '';
    this.priorityValue = obj && obj.priorityValue || '';
    this.priorityNumber = obj && obj.priorityNumber || 0 ;
  }
}
