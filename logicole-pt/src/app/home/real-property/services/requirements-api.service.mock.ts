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
import {RequirementEstimate} from '../requirements/models/requirement-estimate.model';
import {RequirementOverhead} from '../requirements/models/requirement-overhead.model';
import {Requirement} from '../requirements/models/requirement.model';
import {Attachment, Note} from '@lc-app-models';
import {Observable, of, Subject} from 'rxjs';
import {SearchInput} from '../../../models/search-input.model';
import {RequirementSummary} from '../requirements/models/requirement-summary.model';
import {ZoneRef} from '../space/models/zone-ref.model';
import {RequirementValidation} from '../requirements/models/requirement-validation.model';
import {Project} from '../project/models/project.model';
import {WorkOrder} from '../../work-orders/models/work-order.model';
import {AssetRef} from '../../asset/asset-management/models/asset-ref.model';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {Section} from '../section/models/section.model';
import {SectionRef} from '../section/models/section-ref.model';
import {SectionSummary} from '../section/models/section-summary.model';
import {WorkflowActionButton} from '../requirements/models/requirement-workflow/workflow-action-button';
import {WorkflowItem} from '../../../common-components/lc-workflow/models/workflow-item';
import {WorkflowAction} from '../../../common-components/lc-workflow/models/workflow-action.model';
import {WorkflowStepSummary} from '../../../common-components/lc-workflow/models/workflow-step-summary.model';
import {RequirementReview} from '../requirements/models/requirement-workflow/requirement-review';
import {RequirementJournalAction} from '../requirements/models/requirement-journal-action-model';
import {RequirementRequestAction} from '../requirements/models/requirement-request-action';
import {RequirementReviewSummary} from '../requirements/models/requirement-workflow/requirement-review-summary';
import {RequirementPrioritization} from '../requirements/models/requirement-prioritization.model';
import {DaForm4283Form} from '../requirements/models/da-form-4283-form.model';
import {DdForm1391Form} from '../requirements/models/dd-form-1391-form.model';

export class RequirementsApiServiceMock {

  constructor() {
  }

  public createRequirement(requirement: Requirement) {
    return of(new Requirement());
  }

  public getRequirementsSearchResultsAndAggregations(searchInput: SearchInput) {
    return of([]);
  }

  public getRequirementSummariesByEquipmentId(roomId: string): Observable<RequirementSummary[]> {
    return of([]);
  }

  public getRequirementsSearchResultsAndAggregationsByRoomId(roomId: string, searchInput: SearchInput) {
    return of([]);
  }

  public getRequirementSummariesByRoomId(roomId: string): Observable<RequirementSummary[]> {
    return of([]);
  }

  public generateDaForm4283Form(requirementIds: string[]): Observable<DaForm4283Form[]> {
    return of([]);
  }

  public generateDdForm1391Form(requirementIds: string[]): Observable<DdForm1391Form[]> {
    return of([]);
  }

  public getRequirementsSummaryByFacilityId(facilityId, recordStatus) {
    return of([]);
  }

  public getMaxRequirementAttachmentSize() {
    return of([]);
  }

  public getRequirementById(requirementId) {
    return of([]);
  }

  public getAssetsByIds(assetList: AssetRef[]): Observable<AssetSummary[]> {
    return of([]);
  }

  public getRpeAssetsByFacilityId(assetList: AssetRef[]): Observable<AssetSummary[]> {
    return of([]);
  }

  public getRequirementNotes(requirementId) {
    return of([]);
  }

  public removeNote(requirementId: string, noteId: string) {
    return of([]);
  }

  public removeRequirementAttachment(requirementId: string, fileId: string) {
    return of([]);
  }

  public getRequirementsByPackageId(requirementId: string, facilityId: string): Observable<RequirementSummary[]> {
    return of([]);
  }

  public getAvailableRequirementsToPackage(requirementId: string): Observable<RequirementSummary[]> {
    return of([]);
  }

  public saveRequirementArea(requirement: RequirementArea) {
    return of([]);
  }

  public saveRequirementAttachment(requirementId: string, attachment: Attachment) {
    return of([]);
  }

  public saveRequirementAudit(requirement: RequirementAudit) {
    return of([]);
  }

  public saveRequirementClassification(requirement: RequirementClassification) {
    return of([]);
  }

  public saveRequirementDescription(requirement: RequirementDescription) {
    return of([]);
  }

  public saveRequirementHeader(requirement: RequirementHeader) {
    return of([]);
  }

  public saveRequirementJustification(requirement: RequirementJustification) {
    return of([]);
  }

  public saveRequirementProgram(requirement: RequirementProgram) {
    return of([]);
  }

  public saveRequirementRequest(requirement: RequirementRequest) {
    return of([]);
  }

  public getProgramFiscalYears(): Observable<string[]> {
    return of([]);
  }

  public getUnfundedRequirements(fiscalYear: string): Observable<RequirementPrioritization[]> {
    return of([]);
  }

  public saveRequirementPrioritization(fiscalYear: string, requirementPrioritization: RequirementPrioritization[]): Observable<RequirementPrioritization[]> {
    return of([]);
  }

  public saveRequirementRooms(requirementId: string, rooms: SpaceRef[]) {
    return of([]);
  }

  public saveRequirementZones(requirementId: string, zones: ZoneRef[]) {
    return of([]);
  }

  public saveRequirementPackage(requirementId: string, selectedRequirements: RequirementRef[]) {
    return of([]);
  }

  public saveRequirementNote(requirementId: string, note: Note) {
    return of([]);
  }

  public saveRequirementEstimateHeader(requirement: RequirementEstimateHeader) {
    return of([]);
  }

  public saveRequirementEstimateList(requirementId: string, requirement: RequirementEstimate[]) {
    return of([]);
  }

  public saveRequirementOverhead(requirementId: string, requirement: RequirementOverhead[]) {
    return of([]);
  }

  public saveRequirementValidation(requirementId: string, requirement: RequirementValidation) {
    return of(new Requirement());
  }


  public saveImpactNotProvided(id: string, text: string) {
    return of([]);
  }

  public saveCurrentSituation(id: string, text: string) {
    return of([]);
  }

  public saveRequirementExplanation(id: string, text: string) {
    return of([]);
  }

  public saveHazmatInfo(id: string, text: string) {
    return of([]);
  }

  public saveProjectExplanation(id: string, text: string) {
    return of([]);
  }

  public saveEconomicAnalysis(id: string, text: string) {
    return of([]);
  }

  public savePhasingSummary(id: string, text: string) {
    return of([]);
  }

  public saveOtherProposedProjects(id: string, text: string) {
    return of([]);
  }

  public createRequirementFromAsset(assetId: string): Observable<Requirement> {
    return of(new Requirement());
  }

  public createProjectFromRequirement(requirementId: string): Observable<Project> {
    return of(new Project());
  }

  public createProjectFromPackage(packageId: string): Observable<Project> {
    return of(new Project());
  }

  public createWorkOrderFromRequirement(requirementId: string): Observable<WorkOrder> {
    return of(new WorkOrder());
  }

  public getRpeAssetsByRequirementId(requirementId: string): Observable<AssetSummary[]> {
    return of([]);
  }

  public saveRequirementSections(requirementId: string, sections: SectionRef[]): Observable<Requirement> {
    return of(new Requirement());
  }

  public getSectionById(sectionId: string): Observable<Section[]> {
    return of([]);
  }

  public getSectionsByIds(sectionRefList: SectionRef[]): Observable<Section[]> {
    return of([]);
  }

  public getSectionSummaryByFacilityId(facilityId: string): Observable<SectionSummary[]> {
    return of([]);
  }
  public buildWorkflowStepSummary(workflowItem: WorkflowItem): Observable<WorkflowStepSummary[]> {
    return of();
  }

  public takeAction(workflowItem: WorkflowItem, workflowAction: WorkflowAction): Observable<WorkflowItem> {
    return of();
  }

  public getActionButtons(requirementId: string): Observable<WorkflowActionButton[]> {
    return of([]);
  }

  public addToWorkflow(requirementId: string): Observable<Requirement> {
    return of();
  }

  public submitWorkflow(requirementId: string): Observable<Requirement> {
    return of();
  }

  public approveWorkflow(requirementId: string): Observable<Requirement> {
    return of();
  }

  public cancelWorkflow(requirementId: string): Observable<Requirement> {
    return of();
  }

  public higherApprovalWorkflow(requirementId: string): Observable<Requirement> {
    return of();
  }

  public denyWorkflow(requirementId: string): Observable<Requirement> {
    return of();
  }

  public holdWorkflow(requirementId: string): Observable<Requirement> {
    return of();
  }

  public resumeWorkflow(requirementId: string): Observable<Requirement> {
    return of();
  }

  public retractWorkflow(requirementId: string): Observable<Requirement> {
    return of();
  }

  public reworkWorkflow(requirementId: string): Observable<Requirement> {
    return of();
  }

  public acceptWorkflow(requirementId: string): Observable<Requirement> {
      return of();
  }

  public rejectWorkflow(requirementId: string): Observable<Requirement> {
      return of();
  }

  public getReviews(requirementId: string): Observable<RequirementReview[]> {
    return of([]);
  }

  public addReview(requirementId: string): Observable<RequirementReview> {
    return of();
  }

  public removeReview(requirementId: string, reviewId: string): Observable<RequirementReview> {
    return of();
  }

  public skipReview(requirementId: string, reviewId: string): Observable<RequirementReview> {
    return of();
  }

  public submitReviewResult(requirementId: string, review: RequirementReview): Observable<RequirementReview> {
    return of();
  }

  public getActions(requirementId: string): Observable<WorkflowAction[]> {
    return of([]);
  }


  public setRequirementActive(id: string, isActive: boolean): Observable<Requirement> {
    return of(new Requirement());
  }

  public getReviewSubmitOptions(requirementId: string, reviewId: string): Observable<string[]> {
    return of([]);
  }

  public getRequirementsByJournalActionInfo(): Observable<RequirementJournalAction[]> {
    return of ([new RequirementJournalAction()]);
  }

  public getRequirementsByRequestActionInfo(): Observable<RequirementRequestAction[]> {
    return of ([new RequirementRequestAction()]);
  }


  public getReviewStatusList(): Observable<RequirementReviewSummary[]> {
    return of([new RequirementReviewSummary()]);
  }

  public getDocumentTypes(): Observable<string[]> {
    return of();
  }
}
