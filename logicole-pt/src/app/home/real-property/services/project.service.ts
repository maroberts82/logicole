import {Injectable} from '@angular/core';
import {BehaviorSubject, Observable, Subject} from 'rxjs';
import {ArraySortPipePipe} from '../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../pipes/string-array-case-insensitive-sort.pipe';
import {LoggerService} from 'app/services/logger/logger.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../services/util.service';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchInput} from '../../../models/search-input.model';
import {RouteConstants} from '@lc-constants/*';
import {ProjectSummary} from '../project/models/project-summary.model';
import {Project} from '../project/models/project.model';
import {ProjectApiService} from './project-api.service';
import {Attachment, MessageBoxConfiguration} from '@lc-app-models';
import {ProjectDescription} from '../project/models/project-description.model';
import {ProjectMilestone} from '../project/models/project-milestone.model';
import {ZoneRef} from '../space/models/zone-ref.model';
import {ProjectRef} from '../project/models/project-ref.model';
import {RequirementSummary} from '../requirements/models/requirement-summary.model';
import {WorkOrder} from '../../work-orders/models/work-order.model';
import {ProjectAudit} from '../project/models/project-audit.model';
import {ProjectClassification} from '../project/models/project-classification.model';
import {ProjectProgramPlans} from '../project/models/project-program-plans.model';
import {ProjectJustification} from '../project/models/project-justification.model';
import {SpaceRef} from '../space/models/space-ref.model';
import {tap, takeUntil} from 'rxjs/operators';
import {ProjectAssign} from '../project/models/project-assign.model';
import {RequirementRef} from '../requirements/models/requirement-ref.model';
import {ProjectImpact} from '../project/models/project-impact.model';
import {ProjectContract} from '../project/models/project-contract.model';
import {AssetRef} from '../../asset/asset-management/models/asset-ref.model';
import {ProjectCapitalImprovement} from '../project/models/project-capital-improvement.model';
import {WorkOrderRef} from '../../work-orders/models/work-order-ref.model';
import {ProjectHeader} from '../project/models/project-header.model';
import {ProjectEstimate} from '../project/models/project-estimate.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {FacilityRef} from '../models/facility-ref.model';
import {ProjectChecklist} from '../project/models/project-checklist.model';
import {BusinessContactRef} from '../../utilities/business-contacts/models/business-contact-ref.model';
import {ProjectBusinessContact} from '../project/models/project-business-contact';
import {Journal} from '../../../models/journal.model';
import {SectionSummary} from '../section/models/section-summary.model';
import {ProjectAddition} from '../project/models/project-addition.model';
import {ProjectWorkOrder} from '../project/models/project-work-order.model';
import {ProjectChangeOrder} from '../project/models/project-change-order.model';
import {ProjectChangeOrderFunding} from '../project/models/project-change-order-funding.model';
import {Requirement} from '../requirements/models/requirement.model';
import {BusinessContact} from 'app/home/utilities/business-contacts/models/business-contact.model';
import {CommodityCodeRef} from '../../catalog/models/commodity-code-ref.model';
import {RealPropertyProjectFund} from '../models/real-property-project-fund.model';
import {ProjectFundSummary} from '../project/models/project-fund-summary.model';
import {ProjectConstructionFundDetail} from '../project/models/project-construction-fund-detail.model';
import {OrganizationCodeRef} from '../models/organization-code-ref.model';
import {ProjectPriority} from '../project/models/project-priority.model';
import {RealPropertyFundingNodeSummary} from '../models/real-property-funding-node-summary.model';
import {ProjectContractResult} from '../project/models/project-contract-result.model';

@Injectable({
  providedIn: 'root'
})
export class ProjectService {
  public refreshProjectManagementDataRequired$ = new BehaviorSubject<boolean>(false);
  public refreshJournalActionStats$ = new BehaviorSubject<boolean>(false);
  public refreshMilestoneDueStats$ = new BehaviorSubject<boolean>(false);
  public currentProjectChanged$: Subject<Project> = new Subject<Project>();

  public areProjectsLoading: boolean = false;

  public ACTIVE: string = 'ACTIVE';
  public INACTIVE: string = 'INACTIVE';
  public ALL: string = 'ALL';

  public allProjectSummaries: ProjectSummary[] = [];
  public displayedProjectSummaries: ProjectSummary[] = [];
  public selectedProjectSummaries: ProjectSummary[] = [];
  public currentProjectPosition: number = 0;
  public currentImpact: ProjectImpact;
  public currentChangeOrder: ProjectChangeOrder;
  public zoneRefs: ZoneRef[];
  public requirementRefListToSend: RequirementRef[] = [];
  public constructionContractsToEdit: ProjectContract[] = [];

  public displayImpactDetails: boolean = false;
  public editingChanged$: Subject<boolean> = new Subject<boolean>();
  public descriptionBoxClicked: boolean = false;
  public justificationBoxClicked: boolean = false;
  public isProjectJournalTabActive: boolean = false;
  public removeFacilities: boolean = false;

  public projectBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: false,
    showCloseButton: true,
    showLargeModal: true,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  public associatedRequirementsBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  public constructionContractBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  public changeOrderBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  public facilitiesBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  private openAssociatedRequirementsBox$: Subject<boolean> = new Subject<boolean>();
  private openConstructionContractBox$: Subject<boolean> = new Subject<boolean>();
  private openChangeOrderBox$: Subject<boolean> = new Subject<boolean>();
  private openFacilities$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private utilService: UtilService,
              private arraySortPipe: ArraySortPipePipe,
              private stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              public projectsApiService: ProjectApiService,
              public notificationService: NotificationService,
              private navigationService: StateNavigationService) {
    this.logger.debug(`starting ProjectService`);
  }

  public compareObjectsById(o1: any, o2: any) {
    return o1 && o2 ? o1.id === o2.id : o1 === o2;
  }

  public getProjectFacilityIds(project: Project): string[] {
    const facilityIds: string[] = [];
    project.facilityRefList.forEach(facilityRef => {
      facilityIds.push(facilityRef.id);
    });
    return facilityIds;
  }

  public getProjectSearchResultsAndAggregations(searchText: string, searchCriteria: SearchCriterion[], searchRoomId: string) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;

    if (searchRoomId) {
      return this.projectsApiService.getProjectSearchResultsAndAggregationsByRoomId(searchRoomId, searchInput);
    } else {
      return this.projectsApiService.getProjectSearchResultsAndAggregations(searchInput);
    }
  }

  public goToProject(projectSummary: ProjectSummary): void {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_PROJECT_DETAILS, {
      id: projectSummary.id,
    });
  }

  public getProjectById(id): Observable<Project> {
    return this.projectsApiService.getProjectById(id);
  }

  public getProjectByIds(ids: ProjectRef[]): Observable<ProjectSummary[]> {
    return this.projectsApiService.getProjectByIds(ids);
  }

  public getProjectsByFacilityIds(project: Project): Observable<ProjectSummary[]> {
    return this.projectsApiService.getProjectsByFacilityIds(project);
  }

  public getRequirementsByIds(requirementIds: string[]): Observable<Requirement[]> {
    return this.projectsApiService.getRequirementsByIds(requirementIds);
  }

  public getRequirementSummariesByProject(project: Project): Observable<RequirementSummary[]> {
    return this.projectsApiService.getRequirementSummariesByProject(project);
  }

  public getZoneRefsByFacilityIds(facilityIds: string[]): Observable<ZoneRef[]> {
    return this.projectsApiService.getZoneRefsByFacilityIds(facilityIds);
  }

  public getAvailableWorkOrders(project: Project): Observable<WorkOrder[]> {
    const facilityIds: string[] = [];
    if (project.facilityRefList != null) {
      project.facilityRefList.forEach(function (facilityRef) {
        facilityIds.push(facilityRef.id);
      });

      if (facilityIds.length > 0) {
        return this.projectsApiService.getAvailableWorkOrdersByProjectFacilityIds(facilityIds);
      }
    }
  }

  public getSectionSummariesByRequirementIds(requirementIds: string[]): Observable<SectionSummary[]> {
    return this.projectsApiService.getSectionSummariesByRequirementIds(requirementIds);
  }

  public getBusinessContactRefs(isActive?: boolean): Observable<BusinessContactRef[]> {
    return this.projectsApiService.getBusinessContactRefs(isActive);
  }

  public getProjectContactByBusinessContactId(businessContactId: string): Observable<BusinessContact> {
    return this.projectsApiService.getProjectContactByBusinessContactId(businessContactId);
  }

  public getProjectContactsByIds(contacts: ProjectBusinessContact[]): Observable<ProjectBusinessContact[]> {
    return this.projectsApiService.getProjectContactsByIds(contacts);
  }

  public getProjectSummariesByRoomId(roomId): Observable<ProjectSummary[]> {
    return this.projectsApiService.getProjectSummariesByRoomId(roomId);
  }

  public getAvailableRequirementsForProject(project: Project): Observable<RequirementSummary[]> {
    return this.projectsApiService.getAvailableRequirementsForProject(project);
  }

  public displaySingleProject(projectSummary: ProjectSummary): void {
    this.isProjectJournalTabActive = false;
    this.selectedProjectSummaries = [];
    this.goToProject(projectSummary);
  }

  public setCurrentImpact(impact: ProjectImpact) {
    this.currentImpact = new ProjectImpact(impact);
  }

  public setCurrentChangeOrder(changeOrder: ProjectChangeOrder) {
    this.currentChangeOrder = new ProjectChangeOrder(changeOrder);
    if (this.currentChangeOrder.changeOrderFundingList.length === 0) {
      this.currentChangeOrder.changeOrderFundingList.push(new ProjectChangeOrderFunding());
    }
  }

  public setProjectActive(id: string, active: boolean, cascade: boolean): Observable<Project> {
    return this.projectsApiService.setProjectActive(id, active, cascade);
  }

  public saveProjectContacts(contacts: ProjectBusinessContact[], id: string): Observable<ProjectBusinessContact[]> {
    return this.projectsApiService.saveProjectContacts(id, contacts);
  }

  public saveProjectImpact(projectImpact: ProjectImpact, id: string): Observable<Project> {
    return this.projectsApiService.saveProjectImpact(id, projectImpact);
  }

  public saveProjectChangeOrder(projectChangeOrder: ProjectChangeOrder, id: string): Observable<Project> {
    return this.projectsApiService.saveProjectChangeOrder(id, projectChangeOrder);
  }

  public removeProjectImpact(impactId: string, id: string): Observable<Project> {
    return this.projectsApiService.removeProjectImpact(id, impactId);
  }

  public removeProjectChangeOrder(changeOrderId: string, id: string): Observable<Project> {
    return this.projectsApiService.removeProjectChangeOrder(id, changeOrderId);
  }

  public setAssociatedRequirementsBox(isOpen: boolean, projectId: string, buttonType?: string) {
    if (!isOpen) {
      if (buttonType) {
        switch (buttonType) {
          case 'Yes' :
            this.saveProjectRequirements(projectId, this.requirementRefListToSend)
              .subscribe(project => {
                this.currentProjectChanged$.next(project);
              });
            break;
          case 'No' :
            break;
        }
      }
    }
    this.openAssociatedRequirementsBox$.next(isOpen);
  }

  public isConfirmAssociatedRequirementBoxOpen(): Observable<boolean> {
    return this.openAssociatedRequirementsBox$.asObservable();
  }

  public setConstructionContractBox(isOpen: boolean, projectId: string, buttonType?: string) {
    if (!isOpen) {
      if (buttonType) {
        switch (buttonType) {
          case 'Yes' :
            this.saveProjectContracts(this.constructionContractsToEdit, 'Construction', projectId)
              .subscribe(result => {
                this.currentProjectChanged$.next(result.project);
              });
            break;
          case 'No' :
            break;
        }
      }
    }
    this.openConstructionContractBox$.next(isOpen);
  }

  public isConfirmConstructionContractBoxOpen(): Observable<boolean> {
    return this.openConstructionContractBox$.asObservable();
  }

  public setChangeOrderBox(isOpen: boolean, projectId: string, buttonType?: string) {
    if (!isOpen) {
      if (buttonType) {
        switch (buttonType) {
          case 'Yes' :
            this.removeProjectChangeOrder(this.currentChangeOrder.id, projectId).pipe(
            ).subscribe(project => {
              this.currentProjectChanged$.next(project);
              this.notificationService.successMsg('Change order removed successfully');
              });
            break;
          case 'No' :
            break;
        }
      }
    }
    this.openChangeOrderBox$.next(isOpen);
  }

  public isConfirmChangeOrderBoxOpen(): Observable<boolean> {
    return this.openChangeOrderBox$.asObservable();
  }

  public setFacilitiesBox(isOpen: boolean, projectId: string, buttonType?: string) {
    if (!isOpen) {
      if (buttonType) {
        switch (buttonType) {
          case 'Yes' :
            this.removeFacilities = true;
            break;
          case 'No' :
            this.removeFacilities = false;
            break;
        }
      }
    }
    this.openFacilities$.next(isOpen);
  }

  public isConfirmDeleteFacilitiesBoxOpen(): Observable<boolean> {
    return this.openFacilities$.asObservable();
  }

  public saveProjectAudit(project: Project): Observable<Project> {
    const req: ProjectAudit = new ProjectAudit();
    req.lastAuditBy = project.projectAudit.lastAuditBy;
    req.lastAuditDate = project.projectAudit.lastAuditDate;
    return this.projectsApiService.saveProjectAudit(project.id, req)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public saveProjectClassification(project: Project): Observable<Project> {
    const req: ProjectClassification = new ProjectClassification();
    req.id = project.id;
    req.typeRefList = project.projectClassification.typeRefList;
    req.rpirTypeRefList = project.projectClassification.rpirTypeRefList;
    req.codeRefList = project.projectClassification.codeRefList;
    req.workOrderNumber = project.projectClassification.workOrderNumber;
    return this.projectsApiService.saveProjectClassification(project.id, req)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public saveProjectPriority(projectId: string, priority: ProjectPriority[]): Observable<Project> {
    return this.projectsApiService.saveProjectPriority(projectId, priority)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public saveProjectProgramPlans(project: Project): Observable<Project> {
    const req: ProjectProgramPlans = new ProjectProgramPlans();
    req.id = project.id;
    req.designFiscalYear = project.projectClassification.designFiscalYear;
    req.workFiscalYear = project.projectClassification.workFiscalYear;
    req.estimatedStartDate = project.estimatedStartDate;
    req.estimatedEndDate = project.estimatedEndDate;
    req.projectCancelDate = project.projectCancelDate;
    req.projectCompleteDate = project.projectCompleteDate;
    return this.projectsApiService.saveProjectProgramPlans(project.id, req)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public saveProjectDescription(project: Project): Observable<Project> {
    const req: ProjectDescription = new ProjectDescription();
    req.id = project.id;
    req.description = project.description;
    return this.projectsApiService.saveProjectDescription(req)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public saveProjectJustification(project: Project): Observable<Project> {
    const req: ProjectJustification = new ProjectJustification();
    req.id = project.id;
    req.justification = project.justification;
    return this.projectsApiService.saveProjectJustification(req)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public saveProjectRequestInfo(project: Project): Observable<Project> {
    return this.projectsApiService.saveProjectRequestInfo(project.id, project.projectRequest)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public saveProjectAdditional(project: Project): Observable<Project> {
    const req: ProjectAddition = new ProjectAddition();
    req.tagRefList = project.tagRefList;
    return this.projectsApiService.saveProjectAdditional(project.id, req)
      .pipe(
        tap(result => {
          this.notificationService.successMsg('Additional information saved successfully.');
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public saveProjectRooms(spaceRefs: SpaceRef[], id: string): Observable<Project> {
    return this.projectsApiService.saveProjectRooms(id, spaceRefs)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public saveProjectZones(zoneRefs: ZoneRef[], id: string): Observable<Project> {
    return this.projectsApiService.saveProjectZones(id, zoneRefs)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public saveProjectAssignments(assignments: ProjectAssign[], id: string): Observable<Project> {
    return this.projectsApiService.saveProjectAssignments(id, assignments);
  }

  public saveEnvironmentalImpacts(project: Project): Observable<Project> {
    return this.projectsApiService.saveEnvironmentalImpacts(project.id, project.environmentalImpactSummary)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
          this.notificationService.successMsg('Environmental Impacts were successfully saved');
        }, _ => {
          this.notificationService.errorMsg('There was an issue saving the Environmental Impacts');
        })
      );
  }

  public saveProjectRequirements(id: string, listToSend: RequirementRef[]): Observable<Project> {
    return this.projectsApiService.saveProjectRequirements(id, listToSend)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public saveProjectAssociatedProjects(listToSend: ProjectRef[], id: string): Observable<Project> {
    return this.projectsApiService.saveProjectAssociatedProjects(id, listToSend)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public saveProjectMilestones(milestones: ProjectMilestone[], id: string): Observable<Project> {
    return this.projectsApiService.saveProjectMilestones(id, milestones);
  }

  public saveProjectChecklist(checklist: ProjectChecklist[], id: string): Observable<Project> {
    return this.projectsApiService.saveProjectChecklist(id, checklist)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public saveProjectContracts(listToSend: ProjectContract[], contractType: string, id: string): Observable<ProjectContractResult> {
    return this.projectsApiService.saveProjectContracts(id, listToSend, contractType ).pipe(
      tap(result => {
        this.currentProjectChanged$.next(result.project);
        this.notificationService.successMsg(contractType + ' contract saved successfully.');
      }, _ => {
        this.notificationService.errorMsg(contractType + ' contract could not be saved.');
      })
    );
  }

  public saveProjectAttachment(id: string, attachment: Attachment) {
    return this.projectsApiService.saveProjectAttachment(id, attachment);
  }

  public removeProjectAttachment(fileId: string, id: string): Observable<boolean> {
    return this.projectsApiService.removeProjectAttachment(id, fileId);
  }

  public getMaxProjectAttachmentSize(): Observable<number> {
    return this.projectsApiService.getMaxProjectAttachmentSize();
  }

  public createProject(project: Project): Observable<Project> {
    return this.projectsApiService.createProject(project)
      .pipe(
        tap(createdProject => {
          this.navigationService.navigateToStateWithDataParameters(RouteConstants.REAL_PROPERTY_PROJECT_DETAILS, {
            'id': null,
            'project': createdProject,
          }).then(_ => {
            this.notificationService.successMsg('Project ' + project.projectNumber + ' has been created');
          });
        }, _ => {
          this.notificationService.errorMsg('Project ' + project.projectNumber + ' could not be created');
        })
      );
  }

  public saveProjectAssets(listToSend: AssetRef[], id: string): Observable<Project> {
    return this.projectsApiService.saveProjectAssets(id, listToSend)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }


  public saveProjectCapitalImprovement(project: Project): Observable<Project> {
    const req: ProjectCapitalImprovement = new ProjectCapitalImprovement();
    req.capitalImproveReasonRef = project.capitalImprovement.capitalImproveReasonRef;
    req.estimatedUsefulQuantity = project.capitalImprovement.estimatedUsefulQuantity;
    req.recordedCost = project.capitalImprovement.recordedCost;
    req.placedInServiceDate = project.capitalImprovement.placedInServiceDate;
    return this.projectsApiService.saveProjectCapitalImprovement(project.id, req)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public saveAssociatedWorkOrders(workOrderRefs: WorkOrderRef[], id: string): Observable<Project> {
    return this.projectsApiService.saveAssociatedWorkOrders(id, workOrderRefs)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
          this.notificationService.successMsg('Associated work orders saved successfully');
        })
      );
  }

  public saveProjectHeader(projectHeader: ProjectHeader): Observable<Project> {
    return this.projectsApiService.saveProjectHeader(projectHeader);
  }

  public getEnvironmentalImpactOptions(): Observable<string[]> {
    return this.projectsApiService.getEnvironmentalImpactOptions();
  }

  public saveEstimateDetails(projectEstimate: ProjectEstimate[], id: string): Observable<Project> {
    return this.projectsApiService.saveProjectEstimate(id, projectEstimate)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public saveProjectDonate(project: Project): Observable<Project> {
    return this.projectsApiService.saveProjectDonate(project.id, project.projectDonate)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public getAssociatedWorkOrdersByIds(associatedWorkOrderRefList: WorkOrderRef[]): Observable<ProjectWorkOrder[]> {
    const workOrderIds: string[] = associatedWorkOrderRefList.map(workOrderRef => workOrderRef.id);
    return this.projectsApiService.getAssociatedWorkOrdersByIds(workOrderIds);
  }

  public getAssetsByIds(assetList: AssetRef[]): Observable<AssetSummary> {
    return this.projectsApiService.getAssetsByIds(assetList);
  }

  public getRpeAssetsByFacilityIds(facilityIds: FacilityRef[]): Observable<AssetSummary[]> {
    return this.projectsApiService.getRpeAssetsByFacilityIds(facilityIds);
  }

  public getProjectJournals(projectId: string, destroy$: Subject<boolean>): Observable<Journal[]> {
    return this.projectsApiService.getProjectJournals(projectId)
      .pipe(
        takeUntil(destroy$)
      );
  }

  public saveProjectJournal(projectId: string, journal: Journal, destroy$: Subject<boolean>): Observable<Project> {
    return this.projectsApiService.saveProjectJournal(projectId, journal)
      .pipe(
        takeUntil(destroy$)
      );
  }

  public deleteProjectJournal(projectId: string, journalId: string, destroy$: Subject<boolean>): Observable<Project> {
    return this.projectsApiService.deleteProjectJournal(projectId, journalId)
      .pipe(
        takeUntil(destroy$)
      );
  }

  public getEditProject(project: Project): Project {
    return this.utilService.deepCopy(project);
  }

  public getDocumentTypes(): Observable<string[]> {
    return this.projectsApiService.getDocumentTypes();
  }

  public getAllFundingFiscalYears(): Observable<string[]> {
    return this.projectsApiService.getAllFundingFiscalYears();
  }

  public getProjectFundingNodeStatuses(projectId: string, fundType: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.projectsApiService.getProjectFundingNodeStatuses(projectId, fundType);
  }

  public getProjectFundingNodeSummaries(organizationNodeId: string, fiscalYear: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.projectsApiService.getProjectFundingNodeSummaries(organizationNodeId, fiscalYear);
  }

  public getExpenseFundingNodeSummaries(projectFundingNodeId: string, fiscalYear: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.projectsApiService.getExpenseFundingNodeSummaries(projectFundingNodeId, fiscalYear);
  }

  public getCommodityCodeRefs(organizationNodeId: string): Observable<CommodityCodeRef[]> {
    return this.projectsApiService.getCommodityCodeRefs(organizationNodeId);
  }

  public saveRequestFunds(projectId: string, requestFundList: RealPropertyProjectFund[]): Observable<Project> {
    return this.projectsApiService.saveRequestFunds(projectId, requestFundList)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public saveProgrammedFunds(projectId: string, programmedFundList: RealPropertyProjectFund[]): Observable<Project> {
    return this.projectsApiService.saveProgrammedFunds(projectId, programmedFundList)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public fundsRequestedWorkflow(projectId: string, fundsRequested: RealPropertyProjectFund[]): Observable<Project> {
    return this.projectsApiService.fundsRequestedWorkflow(projectId, fundsRequested)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public fundsProgrammedWorkflow(projectId: string, fundsProgrammed: RealPropertyProjectFund[]): Observable<Project> {
    return this.projectsApiService.fundsProgrammedWorkflow(projectId, fundsProgrammed)
      .pipe(
        tap(result => {
          this.currentProjectChanged$.next(result);
        })
      );
  }

  public getProjectFundSummaries(projectId: string): Observable<ProjectFundSummary[]> {
    return this.projectsApiService.getProjectFundSummaries(projectId);
  }

  public getConstructionFundingDetails(projectId: string): Observable<ProjectConstructionFundDetail[]> {
    return this.projectsApiService.getConstructionFundingDetails(projectId);
  }

  public getFiscalYearsForProgrammedFunds(projectId: string, contractType: string): Observable<string[]> {
    return this.projectsApiService.getFiscalYearsForProgrammedFunds(projectId, contractType);
  }

  public getProjectCentersForProgrammedFunds(projectId: string, contractType: string, fiscalYear: string): Observable<RealPropertyFundingNodeSummary[]> {
      return this.projectsApiService.getProjectCentersForProgrammedFunds(projectId, contractType, fiscalYear);
  }

  public getExpenseCentersForProgrammedFunds(projectId: string, contractType: string, fiscalYear: string, projectFundingNodeId: string): Observable<RealPropertyFundingNodeSummary[]> {
      return this.projectsApiService.getExpenseCentersForProgrammedFunds(projectId, contractType, fiscalYear, projectFundingNodeId);
  }

  public getCommodityCodesForProgrammedFunds(projectId: string, contractType: string, fiscalYear: string, projectFundingNodeId: string, expenseFundingNodeId: string): Observable<CommodityCodeRef[]> {
      return this.projectsApiService.getCommodityCodesForProgrammedFunds(projectId, contractType, fiscalYear, projectFundingNodeId, expenseFundingNodeId);
  }

  public getOrganizationCodesForProgrammedFunds(projectId: string, contractType: string, fiscalYear: string, projectFundingNodeId: string,
                                                expenseFundingNodeId: string, commodityCodeId: string): Observable<OrganizationCodeRef[]> {
    return this.projectsApiService.getOrganizationCodesForProgrammedFunds(projectId, contractType, fiscalYear, projectFundingNodeId, expenseFundingNodeId, commodityCodeId);
  }

  public getFiscalYearsFromProgrammedFunds(projectId: string, contractType: string): Observable<string[]> {
    return this.projectsApiService.getFiscalYearsFromProgrammedFunds(projectId, contractType);
  }

  public getProjectCentersFromProgrammedFunds(projectId: string, fiscalYear: string, contractType: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.projectsApiService.getProjectCentersFromProgrammedFunds(projectId, fiscalYear, contractType);
  }

  public getExpenseCentersFromProgrammedFunds(projectId: string, fiscalYear: string, projectFundingNodeId: string, contractType: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.projectsApiService.getExpenseCentersFromProgrammedFunds(projectId, fiscalYear, projectFundingNodeId, contractType);
  }

  public getCommodityCodesFromProgrammedFunds(projectId: string, fiscalYear: string, projectFundingNodeId: string, expenseFundingNodeId: string, contractType: string): Observable<CommodityCodeRef[]> {
    return this.projectsApiService.getCommodityCodesFromProgrammedFunds(projectId, fiscalYear, projectFundingNodeId, expenseFundingNodeId, contractType);
  }

  public getOrganizationCodesFromProgrammedFunds(projectId: string, fiscalYear: string, projectFundingNodeId: string, expenseFundingNodeId: string, commodityCodeId: string, contractType: string):
    Observable<OrganizationCodeRef[]> {
    return this.projectsApiService.getOrganizationCodesFromProgrammedFunds(projectId, fiscalYear, projectFundingNodeId, expenseFundingNodeId, commodityCodeId, contractType);
  }
}
