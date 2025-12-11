import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../services/api.service';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {LoggerService} from '@lc-logger-service';
import {Project} from '../project/models/project.model';
import {SearchInput} from '../../../models/search-input.model';
import {Attachment} from '@lc-app-models';
import {WorkOrder} from 'app/home/work-orders/models/work-order.model';
import {ProjectRef} from '../project/models/project-ref.model';
import {ProjectSummary} from '../project/models/project-summary.model';
import {RequirementSummary} from '../requirements/models/requirement-summary.model';
import {FacilityRef} from '../models/facility-ref.model';
import {ZoneRef} from '../space/models/zone-ref.model';
import {ProjectAudit} from '../project/models/project-audit.model';
import {ProjectClassification} from '../project/models/project-classification.model';
import {ProjectProgramPlans} from '../project/models/project-program-plans.model';
import {ProjectDescription} from '../project/models/project-description.model';
import {ProjectJustification} from '../project/models/project-justification.model';
import {ProjectRequest} from '../project/models/project-request.model';
import {SpaceRef} from '../space/models/space-ref.model';
import {RequirementRef} from '../requirements/models/requirement-ref.model';
import {EnvironmentalImpactSummary} from '../../work-orders/models/environmental-impact-summary.model';
import {ProjectAssign} from '../project/models/project-assign.model';
import {ProjectMilestone} from '../project/models/project-milestone.model';
import {ProjectImpact} from '../project/models/project-impact.model';
import {ProjectContract} from '../project/models/project-contract.model';
import {ProjectHeader} from '../project/models/project-header.model';
import {AssetRef} from '../../asset/asset-management/models/asset-ref.model';
import {ProjectCapitalImprovement} from '../project/models/project-capital-improvement.model';
import {ProjectEstimate} from '../project/models/project-estimate.model';
import {WorkOrderRef} from '../../work-orders/models/work-order-ref.model';
import {ProjectDonate} from '../project/models/project-donate.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {ProjectChecklist} from '../project/models/project-checklist.model';
import {ProjectBusinessContact} from '../project/models/project-business-contact';
import {BusinessContactRef} from '../../utilities/business-contacts/models/business-contact-ref.model';
import {Journal} from '../../../models/journal.model';
import {SectionSummary} from '../section/models/section-summary.model';
import {BulkUpdateResults} from '../models/bulk-update-results';
import {ProjectAddition} from '../project/models/project-addition.model';
import {ProjectDashboardInfo} from '../../dashboard/models/project-dashboard-info';
import {ProjectJournalAction} from '../project/models/project-journal-action-model';
import {ProjectMilestoneDue} from '../project/models/project-milestone-due-model';
import {WorkflowApiService} from '../../../common-components/lc-workflow/models/workflow-api.service';
import {WorkflowStepSummary} from '../../../common-components/lc-workflow/models/workflow-step-summary.model';
import {WorkflowItem} from '../../../common-components/lc-workflow/models/workflow-item';
import {WorkflowAction} from '../../../common-components/lc-workflow/models/workflow-action.model';
import {ProjectWorkflowActionInput} from '../project/models/project-workflow-action-input.model';
import {CustomFieldValue} from '../../../models/custom-field-value.model';
import {ProjectWorkOrder} from '../project/models/project-work-order.model';
import {ProjectChangeOrder} from '../project/models/project-change-order.model';
import {ProjectBulkUpdate} from '../project/models/project-bulk-update.model';
import {Requirement} from '../requirements/models/requirement.model';
import {ProjectReviewComment} from '../project/components/project-workflow/project-review-comment';
import {BusinessContact} from '../../utilities/business-contacts/models/business-contact.model';
import {CommodityCodeRef} from '../../catalog/models/commodity-code-ref.model';
import {RealPropertyProjectFund} from '../models/real-property-project-fund.model';
import {ProjectFundSummary} from '../project/models/project-fund-summary.model';
import {ProjectConstructionFundDetail} from '../project/models/project-construction-fund-detail.model';
import {OrganizationCodeRef} from '../models/organization-code-ref.model';
import {ProcessingBalance} from '../../finance/models/processing-balance.model';
import {ProjectPriority} from '../project/models/project-priority.model';
import {RealPropertyFundingNodeSummary} from '../models/real-property-funding-node-summary.model';
import {ProjectContractResult} from '../project/models/project-contract-result.model';

@Injectable({
  providedIn: 'root'
})
export class ProjectApiService extends ApiService implements WorkflowApiService {
  public serviceName: string = 'Project Api Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.PROJECT_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public getProjectSearchResultsAndAggregations(searchInput: SearchInput) {
    return this.post('getProjectSearchResults', searchInput);
  }

  public getProjectSearchResultsAndAggregationsByRoomId(roomId: string, searchInput: SearchInput) {
    return this.post('getProjectSearchResultsByRoomId?roomId=' + roomId, searchInput);
  }

  // retrieve Project Details
  public getProjectById(id): Observable<Project> {
    return this.get('getProjectById?id=' + id);
  }

  public getProjectBulkUpdatesByIds(ids: string[]): Observable<ProjectBulkUpdate[]> {
    return this.post('getProjectBulkUpdatesByIds', ids);
  }

  public getProjectByIds(projects: ProjectRef[]): Observable<ProjectSummary[]> {
    return this.post('getProjectByIds', projects);
  }

  public getProjectsByFacilityIds(project: Project): Observable<ProjectSummary[]> {
    return this.post('getProjectsByFacilityIds', project);
  }

  public getRequirementsByIds(requirementIds: string[]): Observable<Requirement[]> {
    return this.post('getRequirementsByIds', requirementIds);
  }

  public getRequirementSummariesByProject(project: Project): Observable<RequirementSummary[]> {
    return this.post('getRequirementSummariesByProject', project);
  }

  public getZoneRefsByFacilityIds(facilityIds: string[]): Observable<ZoneRef[]> {
    return this.post('getZoneRefsByFacilityIds', facilityIds);
  }

  public getAvailableWorkOrdersByProjectFacilityIds(facilityIds: string[]): Observable<WorkOrder[]> {
    return this.post('getAvailableWorkOrdersByProjectFacilityIds', facilityIds);
  }

  public getProjectContactsByIds(contacts: ProjectBusinessContact[]): Observable<ProjectBusinessContact[]> {
    return this.post('getProjectContactsByIds', contacts);
  }

  public getSectionSummariesByRequirementIds(requirementIds: string[]): Observable<SectionSummary[]> {
    return this.post('getSectionSummariesByRequirementIds', requirementIds);
  }

  public getBusinessContactRefs(isActive?: boolean): Observable<BusinessContactRef[]> {
    return this.get('getBusinessContactRefs?isActive=' + (isActive == null ? '' : (isActive ? 'true' : 'false')));
  }

  public getProjectContactByBusinessContactId(businessContactId: string): Observable<BusinessContact> {
    return this.post('getProjectContactByBusinessContactId', businessContactId);
  }

  public getAvailableRequirementsForProject(project: Project): Observable<RequirementSummary[]> {
    return this.post('getAvailableRequirementsForProject', project);
  }


  public setProjectActive(id: string, active: boolean, cascade: boolean): Observable<Project> {
    return this.get('updateProjectActive?id=' + id + '&isActive=' + (active ? 'true' : 'false') + '&cascade=' + (cascade ? 'true' : 'false'));
  }

  public bulkSetProjectsActive(ids: string[], isActive: boolean, cascade: boolean): Observable<BulkUpdateResults> {
    return this.post('bulkUpdateProjectsActive?isActive=' + (isActive ? 'true' : 'false') + '&cascade=' + (cascade ? 'true' : 'false'), ids);
  }

  public saveProjectContacts(id: string, contacts: ProjectBusinessContact[]): Observable<ProjectBusinessContact[]> {
    return this.post('saveProjectContacts?id=' + id, contacts);
  }

  public saveProjectImpact(id: string, projectImpact: ProjectImpact): Observable<Project> {
    return this.post('saveProjectImpact?id=' + id, projectImpact);
  }

  public saveProjectChangeOrder(id: string, projectChangeOrder: ProjectChangeOrder): Observable<Project> {
    return this.post('updateProjectChangeOrders?id=' + id, projectChangeOrder);
  }

  public removeProjectImpact(id: string, impactId: string): Observable<Project> {
    return this.get('removeProjectImpact?id=' + id + '&impactId=' + impactId);
  }

  public removeProjectChangeOrder(id: string, changeOrderId: string): Observable<Project> {
    return this.get('removeProjectChangeOrder?id=' + id + '&changeOrderId=' + changeOrderId);
  }

  public saveProjectAudit(id: string, project: ProjectAudit): Observable<Project> {
    return this.post('updateProjectAudit?id=' + id, project);
  }

  public saveProjectClassification(id: string, project: ProjectClassification): Observable<Project> {
    return this.post('updateProjectClassification?id=' + id, project);
  }

  public saveProjectPriority(id: string, project: ProjectPriority[]): Observable<Project> {
    return this.post('updateProjectPriority?id=' + id, project);
  }

  public saveProjectProgramPlans(id: string, project: ProjectProgramPlans): Observable<Project> {
    return this.post('updateProjectProgramPlans?id=' + id, project);
  }

  public saveProjectDescription(project: ProjectDescription) {
    return this.post('updateProjectDescription', project);
  }

  public saveProjectJustification(project: ProjectJustification): Observable<Project> {
    return this.post('updateProjectJustification', project);
  }

  public saveProjectRequestInfo(id: string, project: ProjectRequest) {
    return this.post('updateProjectRequestInfo?id=' + id, project);
  }

  public saveProjectAdditional(id: string, project: ProjectAddition): Observable<Project> {
    return this.post('updateProjectAdditional?id=' + id, project);
  }

  public getAllCustomFieldValues(id: string): Observable<CustomFieldValue[]> {
    return this.get(`getAllCustomFieldValues?id=${id}`);
  }

  public saveCustomFieldValues(id: string, customFieldValues: CustomFieldValue[]): Observable<CustomFieldValue[]> {
    return this.post(`saveCustomFieldValues?id=${id}`, customFieldValues);
  }

  public saveProjectRooms(projectId: string, spaceRefs: SpaceRef[]): Observable<Project> {
    return this.post('updateProjectRooms?id=' + projectId, spaceRefs);
  }

  public saveProjectZones(projectId: string, zoneRefs: ZoneRef[]): Observable<Project> {
    return this.post('updateProjectZones?id=' + projectId, zoneRefs);
  }

  public saveProjectRequirements(id: string, projectRequirements: RequirementRef[]): Observable<Project> {
    return this.post('updateProjectRequirements?id=' + id, projectRequirements);
  }

  public saveEnvironmentalImpacts(projectId: string, environmentalImpactSummary: EnvironmentalImpactSummary) {
    return this.post('updateProjectEnvironmentalImpacts?id=' + projectId, environmentalImpactSummary);
  }

  public saveProjectAssociatedProjects(id: string, projects: ProjectRef[]): Observable<Project> {
    return this.post('updateProjectAssociatedProjects?id=' + id, projects);
  }

  public saveProjectAssignments(projectId: string, assignments: ProjectAssign[]) {
    return this.post('updateProjectAssignments?id=' + projectId, assignments);
  }

  public saveProjectMilestones(id: string, projectMilestones: ProjectMilestone[]): Observable<Project> {
    return this.post('updateProjectMilestones?id=' + id, projectMilestones);
  }

  public saveProjectChecklist(id: string, projectChecklist: ProjectChecklist[]): Observable<Project> {
    return this.post('updateProjectChecklist?id=' + id, projectChecklist);
  }

  public saveProjectContracts(id: string, projectContracts: ProjectContract[], contractType: string): Observable<ProjectContractResult> {
    return this.post('updateProjectContracts?id=' + id + '&contractType=' + contractType, projectContracts);
  }

  public saveProjectAttachment(projectId: string, attachment: Attachment): Observable<Attachment> {
    return this.post('saveProjectAttachment?projectId=' + projectId, attachment);
  }

  public saveProjectHeader(projectHeader: ProjectHeader) {
    return this.post('updateProjectHeader', projectHeader);
  }

  public removeProjectAttachment(projectId: string, fileId: string): Observable<boolean> {
    return this.get('removeProjectAttachment?projectId=' + projectId + '&fileId=' + fileId);
  }

  public getMaxProjectAttachmentSize(): Observable<number> {
    return this.get('getMaxProjectAttachmentSize');
  }

  public createProject(project: Project): Observable<Project> {
    return this.post('createProject', project);
  }

  public getProjectSummariesByRoomId(roomId: string): Observable<ProjectSummary[]> {
    return this.get('getProjectSummariesByRoomId?roomId=' + roomId);
  }

  public getAllProjectsByFacilityId(facilityId: string): Observable<ProjectSummary[]> {
    return this.get('getAllProjectsByFacilityId?facilityId=' + facilityId);
  }

  public saveProjectAssets(projectId: string, assets: AssetRef[]): Observable<Project> {
    return this.post('updateProjectAssets?id=' + projectId, assets);
  }

  public saveProjectCapitalImprovement(id: string, projectCapitalImprovement: ProjectCapitalImprovement): Observable<Project> {
    return this.post('updateProjectCapitalImprovement?id=' + id, projectCapitalImprovement);
  }

  public getEnvironmentalImpactOptions(): Observable<string[]> {
    return this.get(`getEnvironmentalImpactOptions`);
  }

  public saveProjectEstimate(id: string, projectEstimate: ProjectEstimate[]): Observable<Project> {
    return this.post('updateProjectEstimate?id=' + id, projectEstimate);
  }

  public saveAssociatedWorkOrders(id: string, workOrderRefs: WorkOrderRef[]): Observable<Project> {
    return this.post('saveAssociatedWorkOrders?id=' + id, workOrderRefs);
  }

  public saveProjectDonate(projectId: string, projectDonate: ProjectDonate): Observable<Project> {
    return this.post('updateProjectDonate?id=' + projectId, projectDonate);
  }

  public getAssetsByIds(assetList: AssetRef[]): Observable<AssetSummary> {
    return this.post('getAssetsByIds', assetList);
  }

  public getRpeAssetsByFacilityIds(facilityIds: FacilityRef[]): Observable<AssetSummary[]> {
    return this.post('getRpeAssetsByFacilityIds', facilityIds);
  }

  public getAssociatedWorkOrdersByIds(associatedWorkOrderIdList: String[]): Observable<ProjectWorkOrder[]> {
    return this.post('getAssociatedWorkOrdersByIds', associatedWorkOrderIdList);
  }

  public getProjectJournals(projectId: string): Observable<Journal[]> {
    return this.get(`getProjectJournals?projectId=${projectId}`);
  }

  public saveProjectJournal(projectId: string, journal: Journal): Observable<Project> {
    return this.post('saveProjectJournal?projectId=' + projectId, journal);
  }

  public deleteProjectJournal(projectId: string, journalId: string): Observable<Project> {
    return this.get(`deleteProjectJournal?projectId=${projectId}&journalId=${journalId}`);
  }

  public getProjectDashboardStats(): Observable<ProjectDashboardInfo> {
    return this.get(`getProjectDashboardStats`);
  }

  public getProjectsByJournalActionInfo(): Observable<ProjectJournalAction[]> {
    return this.get(`getProjectsByJournalActionInfo`);
  }

  public getProjectProjectedMilestoneDueDateInfo(): Observable<ProjectMilestoneDue[]> {
    return this.get(`getProjectProjectedMilestoneDueDateInfo`);
  }

  public buildWorkflowStepSummary(workflowItem: WorkflowItem): Observable<WorkflowStepSummary[]> {
    return this.get(`buildWorkflowStepSummary?projectId=${(<Project>workflowItem).id}`);
  }

  public takeAction(workflowItem: WorkflowItem, workflowAction: WorkflowAction): Observable<WorkflowItem> {
    return this.post(workflowAction.apiEndpointName, workflowItem);
  }

  public addToWorkflow(projectId: string): Observable<Project> {
    return this.get('addToWorkflow?projectId=' + projectId);
  }

  public getWorkflowActions(projectId: string): Observable<WorkflowAction[]> {
    return this.get('getWorkflowActions?projectId=' + projectId);
  }

  public executeWorkflowAction(actionInput: ProjectWorkflowActionInput): Observable<Project> {
    return this.post('executeWorkflowAction', actionInput);
  }

  public fundsRequestedWorkflow(projectId: string, fundsRequested: RealPropertyProjectFund[]): Observable<Project> {
    return this.post('fundsRequestedWorkflow?projectId=' + projectId, fundsRequested);
  }

  public fundsProgrammedWorkflow(projectId: string, fundsProgrammed: RealPropertyProjectFund[]): Observable<Project> {
    return this.post('fundsProgrammedWorkflow?projectId=' + projectId, fundsProgrammed);
  }

  public addComment(projectId: string, comment: ProjectReviewComment): Observable<ProjectReviewComment[]> {
    return this.post('addComment?projectId=' + projectId, comment);
  }

  public saveComment(projectId: string, comment: ProjectReviewComment): Observable<ProjectReviewComment[]> {
    return this.post('saveComment?projectId=' + projectId, comment);
  }

  public removeComment(projectId: string, comment: ProjectReviewComment): Observable<ProjectReviewComment[]> {
    return this.post('removeComment?projectId=' + projectId, comment);
  }

  public getDocumentTypes(): Observable<string[]> {
    return this.get('getDocumentTypes');
  }

  public getAllFundingFiscalYears(): Observable<string[]> {
    return this.get('getAllFundingFiscalYears');
  }

  public getProjectFundingNodeStatuses(projectId: string, fundType: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.get(`getProjectFundingNodeStatuses?projectId=${projectId}&fundType=${fundType}`);
  }

  public getProjectFundingNodeSummaries(organizationNodeId: string, fiscalYear: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.get(`getProjectFundingNodeSummaries?organizationNodeId=${organizationNodeId}&fiscalYear=${fiscalYear}`);
  }

  public getExpenseFundingNodeSummaries(projectFundingNodeId: string, fiscalYear: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.get(`getExpenseFundingNodeSummaries?projectFundingNodeId=${projectFundingNodeId}&fiscalYear=${fiscalYear}`);
  }

  public getCommodityCodeRefs(organizationNodeId: string): Observable<CommodityCodeRef[]> {
    return this.get(`getCommodityCodeRefs?organizationNodeId=${organizationNodeId}`);
  }

  public saveRequestFunds(projectId: string, requestFundList: RealPropertyProjectFund[]): Observable<Project> {
    return this.post(`saveRequestFunds?projectId=${projectId}`, requestFundList);
  }

  public saveProgrammedFunds(projectId: string, programmedFundList: RealPropertyProjectFund[]): Observable<Project> {
    return this.post(`saveProgrammedFunds?projectId=${projectId}`, programmedFundList);
  }

  public getProjectFundSummaries(projectId: string): Observable<ProjectFundSummary[]> {
    return this.get(`getProjectFundSummaries?projectId=${projectId}`);
  }

  public getConstructionFundingDetails(projectId: string): Observable<ProjectConstructionFundDetail[]> {
    return this.get(`getConstructionFundingDetails?projectId=${projectId}`);
  }

  public getFiscalYearsForProgrammedFunds(projectId: string, contractType: string): Observable<string[]> {
    return this.get(`getFiscalYearsForProgrammedFunds?projectId=${projectId}&contractType=${contractType}`);
  }

  public getProjectCentersForProgrammedFunds(projectId: string, contractType: string, fiscalYear: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.get(`getProjectCentersForProgrammedFunds?projectId=${projectId}&contractType=${contractType}&fiscalYear=${fiscalYear}`);
  }

  public getExpenseCentersForProgrammedFunds(projectId: string, contractType: string, fiscalYear: string, projectFundingNodeId: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.get(`getExpenseCentersForProgrammedFunds?projectId=${projectId}&contractType=${contractType}&fiscalYear=${fiscalYear}&projectFundingNodeId=${projectFundingNodeId}`);
  }

  public getCommodityCodesForProgrammedFunds(projectId: string, contractType: string, fiscalYear: string, projectFundingNodeId: string, expenseFundingNodeId: string): Observable<CommodityCodeRef[]> {
    return this.get(`getCommodityCodesForProgrammedFunds?projectId=${projectId}&contractType=${contractType}&fiscalYear=${fiscalYear}&projectFundingNodeId=${projectFundingNodeId}&expenseFundingNodeId=${expenseFundingNodeId}`);
  }

  public getOrganizationCodesForProgrammedFunds(projectId: string, contractType: string, fiscalYear: string, projectFundingNodeId: string,
                                                expenseFundingNodeId: string, commodityCodeId: string): Observable<OrganizationCodeRef[]> {
    return this.get('getOrganizationCodesForProgrammedFunds?projectId=' + projectId + '&contractType=' + contractType
      + '&fiscalYear=' + fiscalYear + '&projectFundingNodeId=' + projectFundingNodeId + '&expenseFundingNodeId=' + expenseFundingNodeId
      + '&commodityCodeId=' + commodityCodeId);
  }

  public getFiscalYearsFromProgrammedFunds(projectId: string, contractType: string): Observable<string[]> {
    return this.get(`getFiscalYearsFromProgrammedFunds?projectId=${projectId}&contractType=${contractType}`);
  }

  public getProjectCentersFromProgrammedFunds(projectId: string, fiscalYear: string, contractType: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.get(`getProjectCentersFromProgrammedFunds?projectId=${projectId}&fiscalYear=${fiscalYear}&contractType=${contractType}`);
  }

  public getExpenseCentersFromProgrammedFunds(projectId: string, fiscalYear: string, projectFundingNodeId: string, contractType: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.get(`getExpenseCentersFromProgrammedFunds?projectId=${projectId}&fiscalYear=${fiscalYear}&projectFundingNodeId=${projectFundingNodeId}&contractType=${contractType}`);
  }

  public getCommodityCodesFromProgrammedFunds(projectId: string, fiscalYear: string, projectFundingNodeId: string, expenseFundingNodeId: string, contractType: string): Observable<CommodityCodeRef[]> {
    return this.get(`getCommodityCodesFromProgrammedFunds?projectId=${projectId}&fiscalYear=${fiscalYear}&projectFundingNodeId=${projectFundingNodeId}&expenseFundingNodeId=${expenseFundingNodeId}&contractType=${contractType}`);
  }

  public getOrganizationCodesFromProgrammedFunds(projectId: string, fiscalYear: string, projectFundingNodeId: string, expenseFundingNodeId: string, commodityCodeId: string, contractType: string):
    Observable<OrganizationCodeRef[]> {
    return this.get('getOrganizationCodesFromProgrammedFunds?projectId=' + projectId + '&fiscalYear=' + fiscalYear + '&projectFundingNodeId='
      + projectFundingNodeId + '&expenseFundingNodeId=' + expenseFundingNodeId
      + '&commodityCodeId=' + commodityCodeId + '&contractType=' + contractType);
  }
}
