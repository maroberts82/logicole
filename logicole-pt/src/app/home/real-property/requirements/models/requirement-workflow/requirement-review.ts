import {ReviewUser} from './review-user';

export class RequirementReview {
  public reviewId: string;
  public reviewDisplayName: string;
  public reviewer: ReviewUser;
  public candidateReviewers: Array<ReviewUser> = [];
  public isSkipped: boolean;
  public reviewOptions: Array<string> = [];
  public reviewSelection: string;
  public reviewStatus: string;
  public reviewComment: string;
  public dateUpdated: Date;
}
