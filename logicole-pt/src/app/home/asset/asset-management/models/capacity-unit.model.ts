import {OrganizationRef} from '@lc-app-models';

export class CapacityUnit {
  public id: string = '';
  public capacityUnitText: string = '';
  public managedByNodeRef: OrganizationRef = new OrganizationRef();
}
