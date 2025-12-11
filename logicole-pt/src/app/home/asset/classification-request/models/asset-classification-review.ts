import {Comment, Note, OrganizationRef} from '@lc-app-models';
import {AssetClassificationReviewer} from './asset-classification-reviewer.model';
import {AssetClassificationComment} from './asset-classification-comment';

export class AssetClassificationReview {
  public serviceOrg: OrganizationRef;
  public approval: boolean;
  public responseDate: Date;
  public selectedReviewerId: string = '';
  public status: string = '';
  public reviewers: Array<AssetClassificationReviewer>;
  public comments: Array<AssetClassificationComment> = [];
}
