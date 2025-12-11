import {TechnicianRef} from './technician-ref.model';
import {MaintenanceTeamRef} from '@lc-maintenance-team-models';

export class TechnicianTeamAssignment {
  public id: string;
  public technicianRef: TechnicianRef;
  public maintenanceTeamRef: MaintenanceTeamRef;
  public dateAssigned: Date;
  public isTeamLead: boolean;
  public isPrimaryAssignment: boolean;

  public isMarkedForEdit: boolean;
  public isMarkedForDelete: boolean;

  constructor(obj?: TechnicianTeamAssignment) {
    this.technicianRef = obj && obj.technicianRef;
    this.maintenanceTeamRef = obj && obj.maintenanceTeamRef;
    this.dateAssigned = obj && obj.dateAssigned;
    this.isTeamLead = obj && obj.isTeamLead;
    this.isPrimaryAssignment = obj && obj.isPrimaryAssignment;
  }
}
