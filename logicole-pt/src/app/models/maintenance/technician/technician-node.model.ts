import {OrganizationRef} from '@lc-app-models';

export class TechnicianNode {
  public nodeRef: OrganizationRef;
  public arrivalDate: Date;
  public departureDate: Date;
  public isPrimary: boolean;
  public isActive: boolean;

  constructor(obj?: TechnicianNode) {
    this.nodeRef = obj && obj.nodeRef;
    this.arrivalDate = obj && obj.arrivalDate;
    this.departureDate = obj && obj.departureDate;
    this.isPrimary = obj && obj.isPrimary;
    this.isActive = obj && obj.isActive;
  }
}
