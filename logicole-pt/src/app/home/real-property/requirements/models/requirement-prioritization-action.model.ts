import {OrganizationRef, OrganizationTypeReference} from '@lc-app-models';
import {RequirementPrioritization} from './requirement-prioritization.model';

export class RequirementPrioritizationAction {
  public nodeTypeRef: OrganizationTypeReference;
  public currentNodeRef: OrganizationRef;
  public programFiscalYear: string;
  public requirementPrioritization: RequirementPrioritization[] = [];
  public siteIds: string[];

  constructor(obj?: RequirementPrioritizationAction) {
    this.programFiscalYear = obj && obj.programFiscalYear || '';

    if (obj && obj.nodeTypeRef) {
      this.nodeTypeRef = new OrganizationTypeReference(obj.nodeTypeRef);
    } else {
      this.nodeTypeRef = new OrganizationTypeReference();
    }

    if (obj && obj.currentNodeRef) {
      this.currentNodeRef = new OrganizationRef(obj.currentNodeRef);
    } else {
      this.currentNodeRef = new OrganizationRef();
    }

    if (obj && obj.requirementPrioritization) {
      this.requirementPrioritization = [];
      for (let i = 0; i < obj.requirementPrioritization.length; i++) {
        this.requirementPrioritization.push(new RequirementPrioritization(obj.requirementPrioritization[i]));
      }
    } else {
      this.requirementPrioritization = [];
    }

    this.siteIds = obj && obj.siteIds || [];
  }
}
