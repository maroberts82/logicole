import {OrganizationRef} from '@lc-app-models';

export class EquipmentReportingCode {

  public id: string = '';
  public managedByNodeRef: OrganizationRef = new OrganizationRef();
  public code: string = '';
  public text: string = '';

}
