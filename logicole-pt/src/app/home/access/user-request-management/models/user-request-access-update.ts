import {OrganizationRef, OrganizationTypeReference} from '@lc-app-models';

export class UserRequestAccessUpdate {
  public id: string;
  public nodeTypeRef: OrganizationTypeReference;
  public scopeNodeRefs: OrganizationRef[] = [];
}
