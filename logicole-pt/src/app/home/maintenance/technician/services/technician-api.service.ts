import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HttpClient} from '@angular/common/http';
import {AuthenticationService} from '@lc-services/*';
import {ApiConstants} from '@lc-constants/*';
import {LoaderService} from '../../../../services/loader.service';
import {ApiService} from '../../../../services/api.service';
import {Observable} from 'rxjs';
import {JobClassRef, MasterTrainingRecord, Technician, TechnicianTeamAssignment} from '@lc-maintenance-technician-models';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchResult} from '../../../../models/search-result.model';
import {Note, UserProfile} from '@lc-app-models';
import {map} from 'rxjs/operators';
import {MaintenanceTeam} from '@lc-maintenance-team-models';

@Injectable({
  providedIn: 'root'
})
export class TechnicianApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.TECHNICIAN_API, logger, http, authenticationService, loaderService);
  }

  public findById(id: string): Observable<Technician> {
    return this.get(`findById?id=${id}`);
  }

  public createTechnician(technician: Technician): Observable<Technician> {
    return this.post(`createTechnician`, technician);
  }

  public updateTechnician(technician: Technician): Observable<Technician> {
    return this.post(`updateTechnician`, technician);
  }

  public getJobClassRefs(): Observable<JobClassRef[]> {
    return this.get(`getJobClassRefs`);
  }

  public getEmployeeTypes(): Observable<string[]> {
    return this.get(`getEmployeeTypes`);
  }

  public getPotentialTechnicianUserProfiles(): Observable<UserProfile[]> {
    return this.get(`getPotentialTechnicianUserProfiles`);
  }

  public getTechnicianSearchResults(searchInput: SearchInput): Observable<SearchResult<Technician>> {
    return this.post('getTechnicianSearchResults', searchInput);
  }

  public addNote(id: string, note: Note): Observable<Technician> {
    return this.post(`addNote?id=${id}`, note)
      .pipe(map(technician => this.mapTechnician(technician)));
  }

  public saveNote(id: string, note: Note): Observable<Technician> {
    return this.post(`saveNote?id=${id}`, note)
      .pipe(map(technician => this.mapTechnician(technician)));
  }

  public removeNote(id: string, note: Note): Observable<Technician> {
    return this.post(`removeNote?id=${id}`, note)
      .pipe(map(technician => this.mapTechnician(technician)));
  }

  private mapTechnician(technician: Technician): Technician {
    return Object.assign(new Technician(), technician);
  }

  public getMaintenanceTeams(): Observable<MaintenanceTeam[]> {
    return this.get(`getMaintenanceTeams`);
  }

  public getTechnicianTeamAssignments(id: string): Observable<TechnicianTeamAssignment[]> {
    return this.get(`getTechnicianTeamAssignments?id=${id}`);
  }

  public getAvailableTeamsForAssignment(id: string): Observable<MaintenanceTeam[]> {
    return this.get(`getAvailableTeamsForAssignment?id=${id}`);
  }

  public addTechnicianTeamAssignment(id: string, teamAssignment: TechnicianTeamAssignment): Observable<MaintenanceTeam> {
    return this.post(`addTechnicianTeamAssignment?id=${id}&isPrimary=${teamAssignment.isPrimaryAssignment}`, teamAssignment.maintenanceTeamRef);
  }

  public updateTechnicianTeamAssignment(id: string, teamAssignment: TechnicianTeamAssignment): Observable<MaintenanceTeam> {
    return this.post(`updateTechnicianTeamAssignment?id=${id}`, teamAssignment);
  }

  public removeTechnicianTeamAssignment(id: string, teamAssignment: TechnicianTeamAssignment): Observable<MaintenanceTeam> {
    return this.post(`removeTechnicianTeamAssignment?id=${id}`, teamAssignment);
  }

  public getMasterTrainingRecords(): Observable<MasterTrainingRecord[]> {
    return this.get(`getMasterTrainingRecords`);
  }

  public createMasterTrainingRecord(masterTrainingRecord: MasterTrainingRecord): Observable<MasterTrainingRecord> {
    return this.post(`createMasterTrainingRecord`, masterTrainingRecord);
  }

  public updateMasterTrainingRecord(masterTrainingRecord: MasterTrainingRecord): Observable<MasterTrainingRecord> {
    return this.post(`updateMasterTrainingRecord`, masterTrainingRecord);
  }

  public deleteMasterTrainingRecordById(id: string): Observable<void> {
    return this.get(`deleteMasterTrainingRecordById?id=${id}`);
  }
}
