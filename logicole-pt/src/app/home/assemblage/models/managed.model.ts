import {OrganizationRef} from '@lc-app-models';

export class Managed {

  public id: string = '';
  public managedByNodeRef: OrganizationRef = new OrganizationRef();
  public code: string = '';
}
