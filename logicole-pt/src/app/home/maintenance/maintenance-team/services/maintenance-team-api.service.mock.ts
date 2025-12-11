import {Observable, of} from 'rxjs';
import {MaintenanceTeam} from '@lc-maintenance-team-models';
import {delay} from 'rxjs/operators';
import {TechnicianRef, TechnicianTeamAssignment} from '@lc-maintenance-technician-models';

export class MaintenanceTeamApiServiceMock {

  constructor() {
  }

  public findById(id: string): Observable<MaintenanceTeam> {
    return of(new MaintenanceTeam({id} as MaintenanceTeam));
  }

  public getMaintenanceTeams(): Observable<MaintenanceTeam[]> {
    return of([]).pipe(delay(1));
  }

  public createMaintenanceTeam(team: MaintenanceTeam): Observable<MaintenanceTeam> {
    return of(team);
  }

  public deleteMaintenanceTeamById(id: String): Observable<MaintenanceTeam> {
    return of(new MaintenanceTeam());
  }

  public updateMaintenanceTeam(team: MaintenanceTeam): Observable<MaintenanceTeam> {
    return of(new MaintenanceTeam());
  }

  public getAvailableTechniciansForAssignment(id: string): Observable<TechnicianRef[]> {
    return of([]);
  }

  public addTechnicianTeamAssignment(id: string, technicianAssignment: TechnicianTeamAssignment): Observable<MaintenanceTeam> {
    return of(new MaintenanceTeam());
  }

  public updateTechnicianTeamAssignment(id: string, technicianAssignment: TechnicianTeamAssignment): Observable<MaintenanceTeam> {
    return of(new MaintenanceTeam());
  }

  public removeTechnicianTeamAssignment(id: string, technicianAssignment: TechnicianTeamAssignment): Observable<MaintenanceTeam> {
    return of(new MaintenanceTeam());
  }

  public getTechnicianTeamAssignments(): Observable<TechnicianTeamAssignment[]> {
    return of([]);
  }
}
