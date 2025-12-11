import {OrganizationRef} from '@lc-app-models';

export class Tag {
  public id: string;
  public name: string;
  public businessArea: string;
  public tagManagedByNodeRef: OrganizationRef = new OrganizationRef();
}
