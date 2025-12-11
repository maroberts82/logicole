import {Observable, of} from 'rxjs';
import {Project} from '../project/models/project.model';
import {ProjectSummary} from '../project/models/project-summary.model';
import {ProjectCapitalImprovement} from '../project/models/project-capital-improvement.model';
import {ProjectEstimate} from '../project/models/project-estimate.model';
import {ProjectDonate} from '../project/models/project-donate.model';
import {SearchInput} from '../../../models/search-input.model';
import {ProjectBusinessContact} from '../project/models/project-business-contact';
import {BusinessContactRef} from '../../utilities/business-contacts/models/business-contact-ref.model';
import {ProjectJournalAction} from '../project/models/project-journal-action-model';
import {ProjectMilestoneDue} from '../project/models/project-milestone-due-model';
import {WorkflowAction} from '../../../common-components/lc-workflow/models/workflow-action.model';

export class ProjectApiServiceMock {

  constructor() {
  }

  public getProjectSearchResultsAndAggregations(searchInput: SearchInput) {
    return of(new Project());
  }

  public getProjectSearchResultsAndAggregationsByRoomId(roomId: string, searchInput: SearchInput) {
    return of(new Project());
  }

  public setProjectActive(id: string): Observable<Project> {
    return of(new Project());
  }

  public setProjectInactive(id: string): Observable<boolean> {
    return of(false);
  }

  public createProject(project: Project): Observable<Project> {
    return of(new Project());
  }

  public getProjectSummaries(): Observable<ProjectSummary[]> {
    return of([new ProjectSummary()]);
  }

  public getProjectSummariesByFacilityId(facilityUid, selectedStatus): Observable<ProjectSummary[]> {
    return of([new ProjectSummary()]);
  }

  public getProjectById(id): Observable<Project> {
    return of(new Project());
  }

  public getAllFundingFiscalYears(): Observable<string[]> {
    return of([]);
  }

  public getProjectSummariesByRoomId(roomId): Observable<ProjectSummary[]> {
    return of([new ProjectSummary()]);
  }

  public getProjectsByFacilityId(facilityUid): Observable<Project[]> {
    return of([new Project()]);
  }

  public getAllProjectsByFacilityId(facilityId: string): Observable<ProjectSummary[]> {
    return of([new ProjectSummary()]);
  }

  public saveProjectCapitalImprovement(id: string, projectCapitalImprovement: ProjectCapitalImprovement) {
    return of(new ProjectSummary());
  }

  public saveProjectEstimate(projectId: string, projectEstimate: ProjectEstimate)  {
    return of(new ProjectEstimate());
  }

  public saveProjectDonate(projectId: string, projectDonate: ProjectDonate) {
    return of (new ProjectDonate());
  }

  public getProjectContactsByIds(contactIds: string[]): Observable<ProjectBusinessContact[]> {
    return of ([new ProjectBusinessContact()]);
  }

  public getBusinessContactRefs(isActive?: boolean): Observable<BusinessContactRef[]> {
    return of ([new BusinessContactRef()]);
  }

  public getProjectContactByBusinessContactId(businessContactId: string): Observable<ProjectBusinessContact> {
    return of (new ProjectBusinessContact());
  }

  public getProjectsByJournalActionInfo(): Observable<ProjectJournalAction[]> {
    return of ([new ProjectJournalAction()]);
  }

  public getProjectProjectedMilestoneDueDateInfo(): Observable<ProjectMilestoneDue[]> {
    return of ([new ProjectMilestoneDue()]);
  }

  public getWorkflowActions(projectId: string): Observable<WorkflowAction[]> {
    return of([]);
  }

  public getDocumentTypes(): Observable<string[]> {
    return of();
  }
}

