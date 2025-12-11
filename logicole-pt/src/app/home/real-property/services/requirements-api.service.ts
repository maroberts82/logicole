import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {AuthenticationService} from '@lc-services/*';
import {LoggerService} from '@lc-logger-service';
import {ApiService} from '../../../services/api.service';
import {LoaderService} from '../../../services/loader.service';
import {RequirementHeader} from '../requirements/models/requirement-header.model';
import {RequirementRequest} from '../requirements/models/requirement-request.model';
import {RequirementDescription} from '../requirements/models/requirement-description.model';
import {RequirementJustification} from '../requirements/models/requirement-justification.model';
import {RequirementClassification} from '../requirements/models/requirement-classification.model';
import {RequirementProgram} from '../requirements/models/requirement-program.model';
import {RequirementArea} from '../requirements/models/requirement-area.model';
import {RequirementAudit} from '../requirements/models/requirement-audit.model';
import {SpaceRef} from '../space/models/space-ref.model';
import {RequirementRef} from '../requirements/models/requirement-ref.model';
import {RequirementEstimateHeader} from '../requirements/models/requirement-estimate-header.model';
import {RequirementOverhead} from '../requirements/models/requirement-overhead.model';
import {Requirement} from '../requirements/models/requirement.model';
import {Attachment, Note} from '@lc-app-models';
import {Observable} from 'rxjs';
import {SearchInput} from '../../../models/search-input.model';
import {RequirementSummary} from '../requirements/models/requirement-summary.model';
import {AssetRef} from '../../asset/asset-management/models/asset-ref.model';
import {ZoneRef} from '../space/models/zone-ref.model';
import {Project} from '../project/models/project.model';
import {RequirementValidation} from '../requirements/models/requirement-validation.model';
import {WorkOrder} from '../../work-orders/models/work-order.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {SectionRef} from '../section/models/section-ref.model';
import {Section} from '../section/models/section.model';
import {SectionSummary} from '../section/models/section-summary.model';
import {WorkflowApiService} from '../../../common-components/lc-workflow/models/workflow-api.service';
import {WorkflowItem} from '../../../common-components/lc-workflow/models/workflow-item';
import {WorkflowStepSummary} from '../../../common-components/lc-workflow/models/workflow-step-summary.model';
import {WorkflowAction} from '../../../common-components/lc-workflow/models/workflow-action.model';
import {map} from 'rxjs/operators';
import {Journal} from '../../../models/journal.model';
import {RequirementReview} from '../requirements/models/requirement-workflow/requirement-review';
import {RequirementAdditional} from '../requirements/models/requirement-additional.model';
import {BulkUpdateResults} from '../models/bulk-update-results';
import {RequirementReviewComment} from '../requirements/models/requirement-workflow/requirement-review-comment';
import {RequirementEstimateCost} from '../requirements/models/requirement-estimate-cost.model';
import {FacilityRef} from '../models/facility-ref.model';
import {RequirementDashboardInfo} from '../../dashboard/models/requirement-dashboard-info';
import {RequirementJournalAction} from '../requirements/models/requirement-journal-action-model';
import {RequirementRequestAction} from '../requirements/models/requirement-request-action';
import {CustomFieldValue} from '../../../models/custom-field-value.model';
import {RequirementReviewSummary} from '../requirements/models/requirement-workflow/requirement-review-summary';
import {RequirementPrioritizationAction} from '../requirements/models/requirement-prioritization-action.model';
import {RequirementPackage} from '../requirements/models/requirement-package.model';
import {RequirementWorkflowActionInput} from '../requirements/models/requirement-workflow/requirement-workflow-action-input.model';
import {DaForm4283Form} from '../requirements/models/da-form-4283-form.model';
import {DdForm1391Form} from '../requirements/models/dd-form-1391-form.model';
import {CommodityCodeRef} from '../../catalog/models/commodity-code-ref.model';
import {RealPropertyProjectFund} from '../models/real-property-project-fund.model';
import {OrganizationCodeRef} from '../models/organization-code-ref.model';
import {RealPropertyFundingNodeSummary} from '../models/real-property-funding-node-summary.model';

@Injectable({
  providedIn: 'root'
})

export class RequirementsApiService extends ApiService implements WorkflowApiService {
  public serviceName: string = 'Requirement Api Service';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.REQUIREMENTS_API, logger, http, authenticationService, loaderService);
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public createRequirement(requirement: Requirement): Observable<Requirement> {
    return this.post('createRequirement', requirement);
  }

  public generate1391(requirementId: string, facilityId: string) {
    return this.post('generate1391?requirementId=' + requirementId + '&facilityId=' + facilityId, {}, false, 'arraybuffer');
  }

  public getRequirementsSearchResultsAndAggregations(searchInput: SearchInput) {
    return this.post('getRequirementSearchResults', searchInput);
  }

  public getRequirementsSearchResultsAndAggregationsByRoomId(roomId: string, searchInput: SearchInput) {
    return this.post('getRequirementSearchResultsByRoomId?roomId=' + roomId, searchInput);
  }

  public getRequirementsSummaryByFacilityId(facilityId, recordStatus) {
    return this.get('getRequirementsSummaryByFacilityId?facilityId=' + facilityId + '&selectedStatus=' + recordStatus);
  }

  public getMaxRequirementAttachmentSize() {
    return this.get('getMaxRequirementAttachmentSize');
  }

  public getRequirementById(requirementId): Observable<Requirement> {
    return this.get('getRequirementById?id=' + requirementId)
      .pipe(map(req => this.mapReqToBeWorkItem(req)));
  }

  public getRequirementSummaryById(requirementId: string): Observable<RequirementSummary> {
    return this.get('getRequirementSummaryById?id=' + requirementId);
  }

  public getProgramFiscalYears(): Observable<string[]> {
    return this.get('getRequirementProgramFiscalYears');
  }

  public getUnfundedRequirements(fiscalYear: string): Observable<RequirementPrioritizationAction> {
    return this.get('getUnfundedRequirementsByProgramFiscalYear?programFiscalYear=' + fiscalYear);
  }

  public saveRequirementPrioritization(requirementPrioritizationAction: RequirementPrioritizationAction): Observable<RequirementPrioritizationAction> {
    return this.post('saveRequirementPrioritization', requirementPrioritizationAction);
  }

  private mapReqToBeWorkItem(req: Requirement): Requirement {
    return Object.assign(new Requirement(), req);
  }

  public getAssetsByIds(assetList: AssetRef[]): Observable<AssetSummary[]> {
    return this.post('getAssetsByIds', assetList);
  }

  public getRpeAssetsByFacilityId(facilityId: string): Observable<AssetSummary[]> {
    return this.get('getRpeAssetsByFacilityId?facilityId=' + facilityId);
  }

  public getRequirementSummariesByEquipmentId(equipmentId: string): Observable<RequirementSummary[]> {
    return this.get('getRequirementSummariesByEquipmentId?equipmentId=' + equipmentId);
  }

  public getRequirementSummariesByRoomId(roomId: string): Observable<RequirementSummary[]> {
    return this.get('getRequirementSummariesByRoomId?roomId=' + roomId);
  }

  public generateDaForm4283Form(requirementIds: string[]): Observable<DaForm4283Form[]> {
    return this.post('generateDaForm4283Form', requirementIds);
  }

  public generateDdForm1391Form(requirementIds: string[]): Observable<DdForm1391Form[]> {
    return this.post('generateDdForm1391Form', requirementIds);
  }

  public getRequirementsList(list: RequirementSummary[]): Observable<Requirement[]> {
    return this.post('getRequirementsList', list);
  }

  public getRequirementNotes(requirementId) {
    return this.get('getRequirementNotes?requirementId=' + requirementId);
  }

  public removeNote(requirementId: string, noteId: string) {
    return this.get('deleteRequirementNote?requirementId=' + requirementId + '&noteId=' + noteId);
  }

  public removeRequirementAttachment(requirementId: string, fileId: string) {
    return this.get('removeRequirementAttachment?requirementId=' + requirementId + '&fileId=' + fileId);
  }

  public getRequirementPackagesByPackageId(requirementId: string): Observable<RequirementPackage[]> {
    return this.get('getRequirementPackagesByPackageId?requirementId=' + requirementId);
  }

  public getAssocFacilityRefsForPackage(packageId: string): Observable<FacilityRef[]> {
    return this.get('getAssocFacilityRefsForPackage?packageId=' + packageId);
  }

  public getAvailableRequirementsToPackage(requirementId: string): Observable<RequirementSummary[]> {
    return this.get('getAvailableRequirementsToPackage?requirementId=' + requirementId);
  }

  public deletePackage(requirementId: string) {
    return this.get('deletePackage?requirementId=' + requirementId);
  }

  public deleteRequirement(id: string) {
    return this.get(`deleteRequirement?id=${id}`);
  }

  public getAllCustomFieldValues(id: string): Observable<CustomFieldValue[]> {
    return this.get(`getAllCustomFieldValues?id=${id}`);
  }

  public saveCustomFieldValues(id: string, customFieldValues: CustomFieldValue[]): Observable<CustomFieldValue[]> {
    return this.post(`saveCustomFieldValues?id=${id}`, customFieldValues);
  }

  public saveRequirementArea(requirement: RequirementArea): Observable<Requirement> {
    return this.post('updateRequirementArea', requirement);
  }

  public saveRequirementAttachment(requirementId: string, attachment: Attachment) {
    return this.post('saveRequirementAttachment?requirementId=' + requirementId, attachment);
  }

  public saveRequirementAudit(requirement: RequirementAudit): Observable<Requirement> {
    return this.post('updateRequirementAudit', requirement);
  }

  public saveRequirementAdditional(requirement: RequirementAdditional): Observable<Requirement> {
    return this.post('updateRequirementAdditional', requirement);
  }

  public saveRequirementClassification(requirement: RequirementClassification): Observable<Requirement> {
    return this.post('updateRequirementClassification', requirement);
  }

  public saveRequirementDescription(requirement: RequirementDescription): Observable<Requirement> {
    return this.post('updateRequirementDescription', requirement);
  }

  public saveRequirementHeader(requirement: RequirementHeader): Observable<Requirement> {
    return this.post('updateRequirementHeader', requirement);
  }

  public saveRequirementJustification(requirement: RequirementJustification): Observable<Requirement> {
    return this.post('updateRequirementJustification', requirement);
  }

  public saveRequirementProgram(requirement: RequirementProgram): Observable<Requirement> {
    return this.post('updateRequirementProgram', requirement);
  }

  public saveRequirementRequest(requirement: RequirementRequest): Observable<Requirement> {
    return this.post('updateRequirementRequest', requirement);
  }

  public saveRequirementAssets(requirementId: string, assets: AssetRef[]): Observable<Requirement> {
    return this.post('updateRequirementAssets?id=' + requirementId, assets);
  }

  public saveRequirementSections(requirementId: string, sections: SectionRef[]): Observable<Requirement> {
    return this.post('updateRequirementSections?id=' + requirementId, sections);
  }

  public saveRequirementRooms(requirementId: string, rooms: SpaceRef[]) {
    return this.post('updateRequirementRooms?id=' + requirementId, rooms);
  }

  public saveRequirementZones(requirementId: string, zones: ZoneRef[]) {
    return this.post('updateRequirementZones?id=' + requirementId, zones);
  }

  public saveRequirementPackage(id: string, selectedRequirements: RequirementRef[]): Observable<Requirement> {
    return this.post('updatePackageRequirements?id=' + id, selectedRequirements);
  }

  public saveRequirementNote(requirementId: string, note: Note) {
    return this.post('saveRequirementNote?requirementId=' + requirementId, note);
  }

  public saveRequirementEstimateHeader(requirement: RequirementEstimateHeader): Observable<Requirement> {
    return this.post('updateEstimateHeader', requirement);
  }

  public saveRequirementEstimateList(requirement: RequirementEstimateCost): Observable<Requirement> {
    return this.post('updateCostEstimates', requirement);
  }

  public saveRequirementOverhead(requirementId: string, requirement: RequirementOverhead[]): Observable<Requirement> {
    return this.post('updateOverhead?id=' + requirementId, requirement);
  }

  public saveRequirementValidation(requirementId: string, requirement: RequirementValidation): Observable<Requirement> {
    return this.post('updateValidation?id=' + requirementId, requirement);
  }

  public saveImpactNotProvided(id: string, text: string): Observable<Requirement> {
    return this.post('updateImpactNotProvided?id=' + id, text);
  }

  public saveCurrentSituation(id: string, text: string) {
    return this.post('updateCurrentSituation?id=' + id, text);
  }

  public saveRequirementExplanation(id: string, text: string) {
    return this.post('updateRequirementExplanation?id=' + id, text);
  }

  public saveHazmatInfo(id: string, text: string) {
    return this.post('updateHazmatInfo?id=' + id, text);
  }

  public saveProjectExplanation(id: string, text: string) {
    return this.post('updateProjectExplanation?id=' + id, text);
  }

  public saveEconomicAnalysis(id: string, text: string) {
    return this.post('updateEconomicAnalysis?id=' + id, text);
  }

  public savePhasingSummary(id: string, text: string) {
    return this.post('updatePhasingSummary?id=' + id, text);
  }

  public saveOtherProposedProjects(id: string, text: string) {
    return this.post('updateOtherProposedProjects?id=' + id, text);
  }

  public createRequirementFromAsset(assetId: string): Observable<Requirement> {
    return this.get('createRequirementFromAsset?assetId=' + assetId);
  }

  public createProjectFromRequirement(requirementId: string): Observable<Project> {
    return this.get('createProjectFromRequirement?requirementId=' + requirementId);
  }

  public createProjectFromPackage(packageId: string): Observable<Project> {
    return this.get('createProjectFromPackage?packageId=' + packageId);
  }

  public createWorkOrderFromRequirement(requirementId: string): Observable<WorkOrder> {
    return this.get('createWorkOrderFromRequirement?requirementId=' + requirementId);
  }

  public getRpeAssetsByRequirementId(requirementId: string): Observable<AssetSummary[]> {
    return this.get('getRpeAssetsByRequirementId?requirementId=' + requirementId);
  }

  public getSectionById(sectionId: string): Observable<Section[]> {
    return this.get('getSectionById?sectionId=' + sectionId);
  }

  public getSectionsByIds(sectionRefList: SectionRef[]): Observable<Section[]> {
    return this.post('getSectionsByIds', sectionRefList);
  }

  public getSectionSummariesByFacilityIds(facilityIds: string[]): Observable<SectionSummary[]> {
    return this.post('getSectionSummariesByFacilityIds', facilityIds);
  }

  public bulkSetRequirementsActive(ids: string[], isActive: boolean, cascade: boolean): Observable<BulkUpdateResults> {
    return this.post('bulkUpdateRequirementsActive?isActive=' + (isActive ? 'true' : 'false') + '&cascade=' + (cascade ? 'true' : 'false'), ids);
  }

  public addToWorkflow(requirementId: string): Observable<Requirement> {
    return this.get('addToWorkflow?requirementId=' + requirementId);
  }

  public executeReqWorkflowAction(actionInput: RequirementWorkflowActionInput): Observable<Requirement> {
    return this.post('executeReqWorkflowAction', actionInput);
  }

  public startWorkflow(requirementId: string): Observable<Requirement>  {
    return this.get('startWorkflow?requirementId=' + requirementId);
  }

  public submitWorkflow(requirementId: string): Observable<Requirement> {
    return this.get('submitWorkflow?requirementId=' + requirementId);
  }

  public approveWorkflow(requirementId: string): Observable<Requirement> {
    return this.get('approveWorkflow?requirementId=' + requirementId);
  }

  public cancelWorkflow(workflowActionInput: RequirementWorkflowActionInput): Observable<Requirement> {
    return this.post('cancelWorkflow', workflowActionInput);
  }

  public higherApprovalWorkflow(requirementId: string): Observable<Requirement> {
    return this.get('higherApprovalWorkflow?requirementId=' + requirementId);
  }

  public denyWorkflow(workflowActionInput: RequirementWorkflowActionInput): Observable<Requirement> {
    return this.post('denyWorkflow', workflowActionInput);
  }

  public holdWorkflow(requirementId: string): Observable<Requirement> {
    return this.get('holdWorkflow?requirementId=' + requirementId);
  }

  public resumeWorkflow(requirementId: string): Observable<Requirement> {
    return this.get('resumeWorkflow?requirementId=' + requirementId);
  }

  public retractWorkflow(requirementId: string): Observable<Requirement> {
    return this.get('retractWorkflow?requirementId=' + requirementId);
  }

  public reworkWorkflow(workflowActionInput: RequirementWorkflowActionInput): Observable<Requirement> {
    return this.post('reworkWorkflow', workflowActionInput);
  }

  public buildWorkflowStepSummary(workflowItem: WorkflowItem): Observable<WorkflowStepSummary[]> {
    return this.post('buildWorkflowStepSummary', workflowItem);
  }

  public takeAction(workflowItem: WorkflowItem, workflowAction: WorkflowAction): Observable<WorkflowItem> {
    return this.post(workflowAction.apiEndpointName, workflowItem);
  }

  public getReviews(requirementId: string): Observable<RequirementReview[]> {
    return this.get('getReviews?requirementId=' + requirementId);
  }

  public getReviewStatusList(requirementId: string): Observable<RequirementReviewSummary[]> {
    return this.get('getReviewStatusList?requirementId=' + requirementId);
  }

  public acceptWorkflow(requirementId: string): Observable<Requirement> {
    return this.get('acceptWorkflow?requirementId=' + requirementId);
  }

  public rejectWorkflow(requirementId: string): Observable<Requirement> {
    return this.get('rejectWorkflow?requirementId=' + requirementId);
  }

  public fundsRequestedWorkflow(requirementId: string, fundsRequested: RealPropertyProjectFund[]): Observable<Requirement> {
    return this.post('fundsRequestedWorkflow?requirementId=' + requirementId, fundsRequested);
  }

  public fundsProgrammedWorkflow(requirementId: string, fundsProgrammed: RealPropertyProjectFund[]): Observable<Requirement> {
    return this.post('fundsProgrammedWorkflow?requirementId=' + requirementId, fundsProgrammed);
  }

  public addReview(requirementId: string): Observable<RequirementReview> {
    return this.get('addReview?requirementId=' + requirementId);
  }

  public removeReview(requirementId: string, reviewId: string): Observable<RequirementReview[]> {
    return this.get('removeReview?requirementId=' + requirementId + '&reviewId=' + reviewId);
  }

  public submitReviewStatus(requirementId: string, review: RequirementReview): Observable<RequirementReview> {
    return this.post('submitReviewStatus?requirementId=' + requirementId , review);
  }

  public skipReview(requirementId: string, reviewId: string, isSkipped: boolean): Observable<RequirementReview> {
    return this.get('skipReview?requirementId=' + requirementId + '&reviewId=' + reviewId + '&isSkipped=' + isSkipped);
  }

  public submitReviewResult(requirementId: string, review: RequirementReview): Observable<RequirementReview> {
    return this.post('submitReviewResult?requirementId=' + requirementId , review);
  }

  public getActions(requirementId: string): Observable<WorkflowAction[]> {
    return this.get('getActions?requirementId=' + requirementId);
  }

  public getRequirementJournals(requirementId: string): Observable<Journal[]> {
    return this.get(`getRequirementJournals?requirementId=${requirementId}`);
  }

  public saveRequirementJournal(requirementId: string, journal: Journal): Observable<Requirement> {
    return this.post('saveRequirementJournal?requirementId=' + requirementId, journal);
  }

  public deleteRequirementJournal(requirementId: string, journalId: string): Observable<Requirement> {
    return this.get(`deleteRequirementJournal?requirementId=${requirementId}&journalId=${journalId}`);
  }

  public setRequirementActive(id: string, isActive: boolean, cascade: boolean): Observable<Requirement> {
    return this.get('updateRequirementActive?id=' + id + '&isActive=' + (isActive ? 'true' : 'false') + '&cascade=' + (cascade ? 'true' : 'false'));
  }

  public getReviewSubmitOptions(requirementId: string, reviewId: string): Observable<string[]> {
    return this.get('getReviewSubmitOptions?requirementId=' + requirementId + '&reviewId=' + reviewId);
  }

  public addComment(requirementId: string, comment: RequirementReviewComment): Observable<RequirementReviewComment[]> {
    return this.post('addComment?requirementId=' + requirementId, comment);
  }

  public saveComment(requirementId: string, comment: RequirementReviewComment): Observable<RequirementReviewComment[]> {
    return this.post('saveComment?requirementId=' + requirementId, comment);
  }

  public removeComment(requirementId: string, comment: RequirementReviewComment): Observable<RequirementReviewComment[]> {
    return this.post('removeComment?requirementId=' + requirementId, comment);
  }

  public getRequirementDashboardStats(): Observable<RequirementDashboardInfo> {
    return this.get(`getRequirementDashboardStats`);
  }

  public getRequirementsByJournalActionInfo(): Observable<RequirementJournalAction[]> {
    return this.get(`getRequirementsByJournalActionInfo`);
  }

  public getRequirementRequestDashboardInfo(): Observable<any> {
    return this.get('getRequirementRequestDashboardInfo');
  }

  public getRequirementsByRequestActionInfo(): Observable<RequirementRequestAction[]> {
    return this.get(`getRequirementsByRequestActionInfo`);
  }

  public getDocumentTypes(): Observable<string[]> {
    return this.get('getDocumentTypes');
  }

  public getAllFundingFiscalYears(): Observable<string[]> {
    return this.get('getAllFundingFiscalYears');
  }

  public getFiscalYearsForProgrammedFunds(requirementId: string, contractType: string): Observable<string[]> {
    return this.get(`getFiscalYearsForProgrammedFunds?requirementId=${requirementId}&contractType=${contractType}`);
  }

  public getProjectFundingNodeStatuses(requirementId: string, fundType: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.get(`getProjectFundingNodeStatuses?requirementId=${requirementId}&fundType=${fundType}`);
  }

  public getProjectFundingNodeSummaries(organizationNodeId: string, fiscalYear: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.get(`getProjectFundingNodeSummaries?organizationNodeId=${organizationNodeId}&fiscalYear=${fiscalYear}`);
  }

  public getProjectCentersForProgrammedFunds(requirementId: string, contractType: string, fiscalYear: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.get(`getProjectCentersForProgrammedFunds?requirementId=${requirementId}&contractType=${contractType}&fiscalYear=${fiscalYear}`);
  }

  public getExpenseFundingNodeSummaries(projectFundingNodeId: string, fiscalYear: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.get(`getExpenseFundingNodeSummaries?projectFundingNodeId=${projectFundingNodeId}&fiscalYear=${fiscalYear}`);
  }

  public getExpenseCentersForProgrammedFunds(requirementId: string, contractType: string, fiscalYear: string, projectFundingNodeId: string): Observable<RealPropertyFundingNodeSummary[]> {
    return this.get(`getExpenseCentersForProgrammedFunds?requirementId=${requirementId}&contractType=${contractType}&fiscalYear=${fiscalYear}&projectFundingNodeId=${projectFundingNodeId}`);
  }

  public getCommodityCodeRefs(organizationNodeId: string): Observable<CommodityCodeRef[]> {
    return this.get(`getCommodityCodeRefs?organizationNodeId=${organizationNodeId}`);
  }

  public getCommodityCodesForProgrammedFunds(requirementId: string, contractType: string, fiscalYear: string, projectFundingNodeId: string,
                                             expenseFundingNodeId: string): Observable<CommodityCodeRef[]> {
    return this.get('getCommodityCodesForProgrammedFunds?requirementId=' + requirementId + '&contractType=' + contractType
    + '&fiscalYear=' + fiscalYear + '&projectFundingNodeId=' + projectFundingNodeId + '&expenseFundingNodeId=' + expenseFundingNodeId);
  }

  public getOrganizationCodesForProgrammedFunds(requirementId: string, contractType: string, fiscalYear: string, projectFundingNodeId: string,
                                                expenseFundingNodeId: string, commodityCodeId: string): Observable<OrganizationCodeRef[]> {
    return this.get('getOrganizationCodesForProgrammedFunds?requirementId=' + requirementId + '&contractType=' + contractType
      + '&fiscalYear=' + fiscalYear + '&projectFundingNodeId=' + projectFundingNodeId + '&expenseFundingNodeId=' + expenseFundingNodeId
      + '&commodityCodeId=' + commodityCodeId);
  }

  public saveRequestFunds(requirementId: string, fundList: RealPropertyProjectFund[]): Observable<Requirement> {
    return this.post(`saveRequestFunds?requirementId=${requirementId}`, fundList);
  }

  public saveProgrammedFunds(requirementId: string, fundList: RealPropertyProjectFund[]): Observable<Requirement> {
    return this.post(`saveProgrammedFunds?requirementId=${requirementId}`, fundList);
  }
}
