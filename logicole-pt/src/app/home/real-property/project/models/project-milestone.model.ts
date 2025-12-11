import {MilestoneRef} from './milestone-ref.model';
import {v4 as uuid} from 'uuid';

export class ProjectMilestone {
  public milestoneRef: MilestoneRef;
  public startDate: Date;
  public projectedCompletionDate: Date;
  public percentComplete: number;
  public actualCompletionDate: Date;

  // PT only
  public isMarkedForDelete: boolean = false;
  public isNewRecord: boolean = false;
  public hasDateError: boolean = false;
  public hasCompletionDateError: boolean = false;
  public hasMilestoneDuplicateError: boolean = false;
  public ptId: string = '';

  constructor(obj?: ProjectMilestone) {
    this.milestoneRef = obj && obj.milestoneRef || null;
    this.startDate = obj && obj.startDate || null;
    this.projectedCompletionDate = obj && obj.projectedCompletionDate || null;
    this.percentComplete = obj && obj.percentComplete || 0;
    this.ptId = obj && obj.ptId || uuid();
    this.actualCompletionDate = obj && obj.actualCompletionDate || null;

    this.isNewRecord = obj && obj.isNewRecord || false;
    this.hasDateError = obj && obj.hasDateError || false;
    this.hasMilestoneDuplicateError = obj && obj.hasMilestoneDuplicateError || false;
    this.isMarkedForDelete = obj && obj.isMarkedForDelete || false;
  }
}
