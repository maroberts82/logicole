
export class ProjectChecklist {
  public checklistDescription: string;
  public checklistStatus: string;
  public checklistDate: Date;

  // PT only
  public isNewRecord: boolean = false;
  public isMarkedForDelete: boolean = false;

  constructor(obj?: ProjectChecklist) {
    this.checklistDescription = obj?.checklistDescription;
    this.checklistStatus = obj?.checklistStatus;
    this.checklistDate = obj?.checklistDate || null;

    this.isNewRecord = obj?.isNewRecord || false;
    this.isMarkedForDelete = obj?.isMarkedForDelete || false;
  }
}
