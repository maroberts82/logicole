import {OrganizationRef} from "@lc-app-models";

export class FacilityAttributeRef {
  public id: string;
  public code: string;
  public description: string;

  //PT only
  public managedByNodeRef: OrganizationRef;

  constructor(obj?: FacilityAttributeRef) {
    this.id = obj && obj.id || '';
    this.code = obj && obj.code || '';
    this.description = obj && obj.description || '';
    this.managedByNodeRef = obj && obj.managedByNodeRef || null;
  }
}
