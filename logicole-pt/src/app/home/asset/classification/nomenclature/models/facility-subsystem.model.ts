import {OrganizationRef} from '@lc-app-models';

export class FacilitySubsystem {
  public id: string;
  public code: string;
  public description: string;
  public isActive: boolean;
  public managedByNodeRef: OrganizationRef;
}
