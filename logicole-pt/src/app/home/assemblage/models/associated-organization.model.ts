import {OrganizationRef} from '@lc-app-models';

export class AssociatedOrganization {

  public id: string = '';
  public managedByNodeRef: OrganizationRef = new OrganizationRef();
  public code: string = '';
  public name: string = '';

}
