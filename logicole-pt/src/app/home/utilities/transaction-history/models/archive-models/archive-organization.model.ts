import {OrganizationRef} from '@lc-app-models';

export class ArchiveOrganization {
  public name: string;
  public identifier: string;
  public archivedDate: Date;
  public managedByNodeRef: OrganizationRef;
  public displayName: string;

  constructor(obj?: ArchiveOrganization) {
    this.name = obj && obj.name || '';
    this.identifier = obj && obj.identifier || '';
    this.archivedDate = obj && obj.archivedDate || null;
    this.managedByNodeRef = obj && obj.managedByNodeRef || null;
  }

}
