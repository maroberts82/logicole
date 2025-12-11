import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {MaintenanceTeam} from '@lc-maintenance-team-models';
import {TechnicianRef, TechnicianTeamAssignment} from '@lc-maintenance-technician-models';

@Injectable({
  providedIn: 'root'
})
export class MaintenanceTeamApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.MAINTENANCE_TEAM_API, logger, http, authenticationService, loaderService);
  }

  public findById(id: string): Observable<MaintenanceTeam> {
    return this.get(`findById?id=${id}`);
  }

  public getMaintenanceTeams(): Observable<MaintenanceTeam[]> {
    return this.get(`getMaintenanceTeams`);
  }

  public createMaintenanceTeam(team: MaintenanceTeam): Observable<MaintenanceTeam> {
    return this.post(`createMaintenanceTeam`, team);
  }

  public deleteMaintenanceTeamById(id: String): Observable<MaintenanceTeam> {
    return this.get(`deleteMaintenanceTeamById?id=${id}`);
  }

  public updateMaintenanceTeam(team: MaintenanceTeam): Observable<MaintenanceTeam> {
    return this.post(`updateMaintenanceTeam`, team);
  }

  public getTechnicianTeamAssignments(id: string): Observable<TechnicianTeamAssignment[]> {
    return this.get(`getTechnicianTeamAssignments?id=${id}`);
  }

  public getAvailableTechniciansForAssignment(id: string): Observable<TechnicianRef[]> {
    return this.get(`getAvailableTechniciansForAssignment?id=${id}`);
  }

  public addTechnicianTeamAssignment(id: string, technicianAssignment: TechnicianTeamAssignment): Observable<MaintenanceTeam> {
    return this.post(`addTechnicianTeamAssignment?id=${id}&isLead=${technicianAssignment.isTeamLead}`, technicianAssignment.technicianRef);
  }

  public updateTechnicianTeamAssignment(id: string, technicianAssignment: TechnicianTeamAssignment): Observable<MaintenanceTeam> {
    return this.post(`updateTechnicianTeamAssignment?id=${id}`, technicianAssignment);
  }

  public removeTechnicianTeamAssignment(id: string, technicianAssignment: TechnicianTeamAssignment): Observable<MaintenanceTeam> {
    return this.post(`removeTechnicianTeamAssignment?id=${id}`, technicianAssignment);
  }
}
