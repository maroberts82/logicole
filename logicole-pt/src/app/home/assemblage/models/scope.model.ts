import {OrganizationRef} from '@lc-app-models';

export class Scope {

  public id: string = '';
  public managedByNodeRef: OrganizationRef = new OrganizationRef();
  public code: string = '';

}
