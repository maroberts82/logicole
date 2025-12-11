import {WorkflowUser} from './workflow-user';
export interface WorkflowReview {
  reviewId: string;
  reviewDisplayName: string;
  reviewer: WorkflowUser;
  candidateReviewers: Array<WorkflowUser>;
  isSkipped: boolean;
  reviewOptions: Array<string>;
  reviewSelection: string;
  reviewStatus: string;
  reviewComment: string;
  dateUpdated: Date;
}
