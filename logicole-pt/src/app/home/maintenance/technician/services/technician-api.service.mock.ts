import {Observable, of} from 'rxjs';
import {JobClassRef, Technician, TechnicianTeamAssignment} from '@lc-maintenance-technician-models';
import {UserProfileRef} from '../../../../models/user-profile-ref.model';
import {delay} from 'rxjs/operators';
import {SearchInput} from '../../../../models/search-input.model';
import {SearchResult} from '../../../../models/search-result.model';
import {MaintenanceTeam} from '@lc-maintenance-team-models';

export class TechnicianApiServiceMock {

  private readonly technicians = [new Technician({
    id: 'test1',
    pkiDn: 'pkiDn',
    jobClassRef: new JobClassRef({id: 'id', code: 'code', description: 'description'}),
    employeeType: 'employee type',
    userProfileRefs: [],
    technicianNodes: [],
    rankGrade: 'rankGrade',
    title: 'title',
    email: 'email',
    workPhoneNumber: 'workPhoneNumber',
    fullName: 'fullName',
    notes: []
  })];

  public findById(id: string): Observable<Technician> {
    return of();
  }

  public createTechnician(technician: Technician): Observable<Technician> {
    return of(technician);
  }

  public updateTechnician(technician: Technician): Observable<Technician> {
    return of(technician);
  }

  public getJobClassRefs(): Observable<JobClassRef[]> {
    return of([]).pipe(delay(1));
  }

  public getEmployeeTypes(): Observable<string[]> {
    return of([]).pipe(delay(1));
  }

  public getPotentialTechnicianUserProfiles(): Observable<UserProfileRef[]> {
    return of([]).pipe(delay(1));
  }

  public geTechnicianSearchResults(searchInput: SearchInput): Observable<SearchResult<Technician>> {
    return of(new SearchResult({
      aggregations: [],
      limit: 1000,
      results: this.technicians,
      total: this.technicians.length
    }));
  }

  public getMaintenanceTeams(): Observable<MaintenanceTeam[]> {
    return of([]);
  }

  public getAvailableTeamsForAssignment(id: string): Observable<MaintenanceTeam[]> {
    return of([]);
  }

  public addTechnicianTeamAssignment(id: string, teamAssignment: TechnicianTeamAssignment): Observable<MaintenanceTeam> {
    return of(new MaintenanceTeam());
  }

  public updateTechnicianTeamAssignment(id: string, teamAssignment: TechnicianTeamAssignment): Observable<MaintenanceTeam> {
    return of(new MaintenanceTeam());
  }

  public removeTechnicianTeamAssignment(id: string, teamAssignment: TechnicianTeamAssignment): Observable<MaintenanceTeam> {
    return of(new MaintenanceTeam());
  }

  public getTechnicianTeamAssignments(): Observable<TechnicianTeamAssignment[]> {
    return of([]);
  }
}
