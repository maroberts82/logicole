import {OrganizationRef} from '@lc-app-models';

export class AssemblyCategory {
  public id: string;
  public code: string;
  public description: string;
  public managedByNodeRef: OrganizationRef;
}
