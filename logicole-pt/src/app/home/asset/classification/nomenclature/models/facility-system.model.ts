import {OrganizationRef} from '@lc-app-models';

export class FacilitySystem {
  public id: string;
  public code: string;
  public description: string;
  public isActive: boolean;
  public managedByNodeRef: OrganizationRef;
}
