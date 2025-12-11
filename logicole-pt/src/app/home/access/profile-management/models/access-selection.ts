import {OrganizationTypeReference} from '../../../../models/organization-type-ref.model';

export class AccessSelection {
  public nodeTypeSelected: OrganizationTypeReference;
  public scopeSelectedList: Array<any>;
  public scopeCovers: Array<any>;

  constructor(obj?: any) {
    this.nodeTypeSelected = obj && obj.nodeTypeSelected || null;
    this.scopeSelectedList = obj && obj.scopeSelectedList || [];
    this.scopeCovers = obj && obj.scopeCovers || [];
  }
}
