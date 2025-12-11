import {Review} from './review.model';
import {OrganizationRef, OrganizationTypeReference} from '@lc-app-models';

export class WorkflowLevelProcessing {
  public id: any;
  public nodeRef: OrganizationRef;
  public nodeTypeRef: OrganizationTypeReference;
  public autoApproveAfterReviews: boolean;
  public levelId: number;
  public levelName: string;
  public status: string;
  public reviews: Array<Review>;

  constructor(obj?: Partial<WorkflowLevelProcessing>) {
    this.id = obj && obj.id || '';
    this.nodeRef = obj?.nodeRef ?? new OrganizationRef();
    this.nodeTypeRef = obj?.nodeTypeRef ?? new OrganizationTypeReference();
    this.autoApproveAfterReviews = obj && obj.autoApproveAfterReviews || false;
    this.levelId = obj && obj.levelId || null;
    this.levelName = obj && obj.levelName || '';
    this.status = obj && obj.status || '';
    this.reviews = obj && obj.reviews || [];
  }
}
