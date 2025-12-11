import {OrganizationTypeReference} from '@lc-app-models';

export class RequirementPriority {
  public nodeTypeRef: OrganizationTypeReference;
  public priority: number;

  constructor(obj?: RequirementPriority) {
    if (obj && obj.nodeTypeRef) {
      this.nodeTypeRef = new OrganizationTypeReference(obj.nodeTypeRef);
    } else {
      this.nodeTypeRef = new OrganizationTypeReference();
    }
    this.priority = obj && obj.priority || 0;
  }
}
