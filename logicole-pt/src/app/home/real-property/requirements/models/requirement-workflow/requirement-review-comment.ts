import {Comment} from '../../../../../models/comment.model';

export class RequirementReviewComment extends Comment{
  public workflowStep: string;
  public isMarkedForDelete: boolean = false; // PT only

  constructor(obj?: any) {
    super(obj);
    this.workflowStep = obj && obj.workflowStep || '';
  }
}
