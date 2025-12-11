import {Observable, of} from 'rxjs';
import {EquipmentRequest} from '../models/equipment-request.model';
import {RequestCompletionOptions} from '../models/request-completion-options.model';
import {WorkflowSmeReviewSummary} from '../models/workflow-sme-review-summary.model';
import {RequestSection} from '../constants/request-section';
import {Nomenclature} from '../../../asset/classification/nomenclature/models/nomenclature.model';
import {OrganizationRef} from '@lc-app-models';

export class RequestServiceMock {

  public request: EquipmentRequest = new EquipmentRequest();
  public requestCopy: EquipmentRequest = new EquipmentRequest();
  public requestCompletionOptions: RequestCompletionOptions = new RequestCompletionOptions();
  public workflowSmeReviewSummaries: Array<WorkflowSmeReviewSummary> = [];

  constructor() {
  }

  public areFacilityAttachmentsValid() {
    return true;
  }

  public getEquipRequestDashboardStats() {
    return of();
  }

  public getHasConsultantsByNomenclatureCodeAndType(nomenclatureCode: string, AssetType: string): Observable<boolean> {
    return of(true);
  }

  public startNewEquipmentRequest(): void {
  }

  public addSuggestedSource(source?: any) {
  }

  public removeSuggestedSource(sourceToRemove) {
  }

  public verifyAPrimarySourceBeenSet(): void {
  }

  public verifySuggestedSourceForm() {
    return of();
  }

  private calculateSuggestedSourceTransportationCost() {
  }

  public calculateTotalRequisitionCost() {
  }

  public addEquipmentRequirement() {
  }

  public addExtraItem(type?) {
  }

  public verifyCompAccSuppliesForm() {
    return of();
  }

  private calculateTotalCompAccSupplies() {
  }

  public addItemBeingReplaced() {
  }

  public verifyRequestForm() {
  }

  public addTraining(trainee?) {
  }

  public calculateTotalTraining() {
  }

  public verifyTrainingForm() {
    return of();
  }

  public verifyRequest() {
  }

  public verifyCustomerForm() {
  }

  public verifyEquipmentCriteria(requiresOtherSystems?) {
  }

  public areEquipmentAttachmentsValid(): boolean {
    return true;
  }

  public verifyReplacedEquipment() {
    return of(true);
  }

  public verifyMaintenanceForm(installationRequired?, provideMaintenance?, tmdeRequired?) {
    return of();
  }

  private calculateTotalLiteratureCosts() {
  }

  public calculateTotalInstallationCosts() {
  }

  public addCatalogInfoToRequest(catalogItem) {
  }

  public isRequestValid() {
    return of(true);
  }

  public removeEquipmentRequirement(requirement) {
  }

  public setSpecification() {
    return of();
  }

  public removeExtraItem(itemToRemove) {
  }

  public removeItemBeingReplaced(item) {
  }

  public removeTraining(trainingToRemove) {
  }

  public saveUnsubmittedEquipmentRequest() {
    return of(true);
  }

  public saveRequestCustomerInfo() {
    return of(true);
  }

  public saveRequestEquipmentInfo() {
    return of(true);
  }

  public saveRequestExtraItems() {
    return of(true);
  }

  public saveRequestInfo() {
    return of(true);
  }

  public saveAttachments() {
    return of(true);
  }

  public saveRequestSourceOfSupply() {
    return of(true);
  }

  public saveRequestTraining() {
    return of(true);
  }

  public clearItemBeingReplaced() {
  }

  public submit() {
    return of(true);
  }

  public saveNote(noteToEdit) {
    return of(true);
  }

  private save() {
    return of(true);
  }

  public removeNote(noteToBeDeleted) {
  }

  public searchSiteEquipmentCatalog(searchString) {
    return of({});
  }

  public verifyECNS() {
  }

  public refreshNer() {
  }

  private loadEquipmentRequest(id) {
    return of(true);
  }

  public getWorkflowSmeReviewSummaryList(id) {
    return of();
  }

  public clearCatalogItem() {
  }

  public saveFacilities() {
    return of(true);
  }

  public saveMaintenance() {
    return of(true);
  }

  public addInstallationRequirement() {
  }

  public removeInstallationRequirement(req) {
  }

  public addLiterature() {
  }

  public removeLiterature(literature) {
  }

  public saveSafety() {
    return of(true);
  }

  public removeSoftware(softwareToRemove) {
  }

  public saveTechnology() {
    return of(true);
  }

  private verifySoftwareForm() {
    return of();
  }

  public addSoftware() {
  }

  public clearWorkflow() {
  }

  public doesReviewExist(reviewName) {
    return of(true);
  }

  public getRequestHasConsultants(nomenclatureCode: string, assetType: string, site: OrganizationRef): Observable<boolean> {
    return of(false);
  }

  public getReviewResultText(reviewName) {
    return of();
  }

  public getReviewStatus(reviewName) {
    return of();
  }

  public setSelectedReview(reviewName) {
  }

  public showRequestTabCompleteIcon(): boolean {
    return true;
  }

  public showReadOnly(permElement?) {
  }

  private isWorkflowCompleted() {
  }

  public determineIfRequestIsAtUsersLevel() {
  }

  public isRequestAtUsersLevel() {
  }

  public determineUserPermissions(): void {
  }

  public performingReview(reviewRole) {
  }

  public isUserAssignedToReview(review) {
  }

  public loadRequestCompletionOptions() {
  }

  private clearRequestCompletionOptions() {
  }

  public addReviewCommentToOverall(comment) {
  }

  public addComment(comment) {
  }

  public removeReviewComment(comment, review) {
  }

  public submitDelete() {
  }

  public setReviewStatus(status, selectedUserId?) {
    return of();
  }

  private processReviewStatusResponse(review) {
  }

  public reviewsFinished(currentLevel) {
  }

  public getUsersWorkflowLevel() {
  }

  public submitResume() {
    return of(true);
  }

  public sendReviewResume(review) {
  }

  public removeProcessComment(comment) {
  }

  public isTabsComplete() {
  }

  public allReviewsApprove(currentLevel) {
  }

  public submitApproval() {
    return of();
  }

  public saveWorkflowProcess() {
    return of(true);
  }

  public submitForHigherLevelApproval() {
    return of(true);
  }

  public addReviewComment(comment) {
  }

  public submitHold() {
  }

  public submitRework() {
  }

  public submitReject() {
  }

  public loadWorkflowProcessing(id) {
    return of(true);
  }

  private reSetReviewUsers(workflowProcessing) {
  }

  public loadWorkflowDefinition(id) {
    return of(true);
  }

  public submitCancel() {
  }

  public setReviewResult(resultCode, resultText, comment) {
  }

  public submitRetract() {
    return of(true);
  }

  public saveAttachment(attachment) {
  }

  public updateAttachmentInList(attachment) {
  }

  public removeAttachment(fileId) {
  }

  public verifyFacilitiesComplete(): void {
  }

  public verifySafetyComplete(item): void {
  }

  public verifySystemsComplete(): void {
  }

  public verifyAcquisitionComplete(): void {
  }

  public buildRequestFromHistory(oldRequest) {
  }

  private copySuggestedSources(sources) {
  }

  public processWorkflowHistory() {
  }

  public readOnlyNotesAndAttachments() {
  }

  public readOnlyAttachmentsNotes(elementName: string, hasPermission: boolean) {
    return true;
  }

}
