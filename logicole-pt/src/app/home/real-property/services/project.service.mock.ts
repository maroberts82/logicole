import {BehaviorSubject, Observable, of, Subject} from 'rxjs';
import {ProjectSummary} from '../project/models/project-summary.model';
import {Project} from '../project/models/project.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {FacilityRef} from '../models/facility-ref.model';
import {WorkOrderRef} from '../../work-orders/models/work-order-ref.model';
import {WorkOrder} from '../../work-orders/models/work-order.model';
import {BusinessContactRef} from '../../utilities/business-contacts/models/business-contact-ref.model';
import {ProjectBusinessContact} from '../project/models/project-business-contact';
import {ProjectImpact} from '../project/models/project-impact.model';
import {ZoneRef} from '../space/models/zone-ref.model';
import {ProjectFundSummary} from '../project/models/project-fund-summary.model';
import {ProjectConstructionFundDetail} from '../project/models/project-construction-fund-detail.model';

export class ProjectServiceMock {
  public ACTIVE: string = 'ACTIVE';
  public INACTIVE: string = 'INACTIVE';
  public ALL: string = 'ALL';


  public allProjectSummaries: ProjectSummary[] = [];
  public displayedProjectSummaries: ProjectSummary[] = [];
  public selectedProjectSummaries: ProjectSummary[] = [];
  public currentProjectPosition: number = 0;
  public currentProject: Project = new Project();
  public currentImpact: ProjectImpact = new ProjectImpact();
  public currentProjectChanged$: Subject<Project> = new Subject<Project>();
  public editingChanged$ = new BehaviorSubject<boolean>(false);
  public editingDescriptionChanged$ = new BehaviorSubject<boolean>(false);
  public editingJustificationChanged$ = new BehaviorSubject<boolean>(false);

  constructor() {
  }


  public compareObjectsById(): Observable<boolean> {
    return of(true);
  }

  public isAnyRoomSectionBeingEdited() {
  }

  public isAnyProjectSectionBeingEdited(): boolean {
    return false;
  }

  public loadRoomSummaries(selectedStatus: string) {
  }

  public saveProjectImpact(projectImpact: ProjectImpact): Observable<Project> {
    return of(new Project());
  }

  public removeProjectImpact(impactId: string): Observable<Project> {
    return of(new Project());
  }

  public getAllFundingFiscalYears(): Observable<string[]> {
    return of([]);
  }

  public setRoomActive(id): Observable<boolean> {
    return of(true);
  }

  public setRoomInactive(id): Observable<boolean> {
    return of(true);
  }

  public getZoneRefsByFacilityIds(facilityIds: string[]): Observable<ZoneRef[]> {
    return of([new ZoneRef()]);
  }

  public getProjectById(id): Observable<Project> {
    return of(new Project());
  }

  public getProjectByIds(ids): Observable<ProjectSummary[]> {
    return of([new ProjectSummary()]);
  }

  public getProjectSummariesByRoomId(roomId): Observable<ProjectSummary[]> {
    return of([new ProjectSummary()]);
  }

  public getAssetsByIds(facilityId: FacilityRef[]): Observable<AssetSummary[]> {
    return of([new AssetSummary()]);
  }

  public getEnvironmentalImpactOptions(): Observable<string[]> {
    return of([]);
  }

  public getAssociatedWorkOrdersByIds(associatedWorkOrderRefList: WorkOrderRef[]) {
    return of([new WorkOrder()]);
  }

  public getBusinessContactRefs(isActive?: boolean): Observable<BusinessContactRef[]> {
    return of ([new BusinessContactRef()]);
  }

  public getProjectContactByBusinessContactId(businessContactId: string): Observable<ProjectBusinessContact> {
    return of (new ProjectBusinessContact());
  }

  public getProjectContactsByIds(contactIds: string[]): Observable<ProjectBusinessContact[]> {
    return of ([new ProjectBusinessContact()]);
  }

  public isConfirmAssociatedRequirementBoxOpen(): Observable<boolean> {
    return of(false);
  }

  public setCurrentProject(project) {
    this.currentProject = new Project(project);
  }

  public getEditProject(project): Project {
    return new Project(project);
  }

  public isConfirmConstructionContractBoxOpen(): Observable<boolean> {
    return of(false);
  }

  public isConfirmChangeOrderBoxOpen(): Observable<boolean> {
    return of(false);
  }

  public isConfirmDeleteFacilitiesBoxOpen(): Observable<boolean> {
    return of(false);
  }

  public getDocumentTypes(): Observable<string[]> {
    return of();
  }

  public getProjectFundSummaries(projectId: string): Observable<ProjectFundSummary[]> {
    return of([new ProjectFundSummary()]);
  }

  public getConstructionFundingDetails(projectId: string): Observable<ProjectConstructionFundDetail[]> {
    return of([new ProjectConstructionFundDetail()]);
  }

  public getFiscalYearsFromProgrammedFunds(projectId: string, contractType: string): Observable<string[]> {
    return of([]);
  }
}
