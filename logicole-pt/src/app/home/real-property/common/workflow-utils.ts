import {WorkflowReview} from '../../../models/workflow/workflow-review';

export class WorkflowUtils {
  public getBackgroundColor(review: WorkflowReview): string {
    if (review.reviewSelection){
      if (review.reviewSelection === 'Recommend Approve') {
        return 'text-success';
      } else if (review.reviewSelection === 'Note Concern') {
        return 'text-danger';
      } else {
        return 'text-info';
      }
    }
    return null;
  }

  public getIcon(review: WorkflowReview): string {
    if (!review.reviewSelection){
      return '';
    }

    if (review.reviewSelection === 'Recommend Approve') {
      return 'text-success';
    } else if (review.reviewSelection === 'Note Concern') {
      return 'text-danger';
    } else {
      return 'text-info';
    }
  }
}
