import {ReviewResult} from './review-result.model';
import {ReviewUser} from './review-user.model';
import {Comment} from '@lc-app-models';

export class Review {
  public id: any;
  public comments: Array<Comment>;
  public elementName: string;
  public roleId: any;
  public selectedUserId: string;
  public reviewDisplayName: string;
  public reviewResult: ReviewResult;
  public reviewStatus: string;
  public reviewUsers: Array<ReviewUser>;

  constructor(obj?: any) {
    this.id = obj && obj.id || '';
    this.comments = obj && obj.comments || [];
    this.elementName = obj && obj.elementName || '';
    this.roleId = obj && obj.roleId || '';
    this.reviewDisplayName = obj && obj.reviewDisplayName || '';
    this.selectedUserId = obj && obj.selectedUserId || '';
    this.reviewResult = obj && obj.reviewResult || new ReviewResult();
    this.reviewStatus = obj && obj.reviewStatus || '';
    this.reviewUsers = obj && obj.reviewUsers || [];
  }
}
