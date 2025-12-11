import {Observable, of} from 'rxjs';
import {EquipmentOptionCategory} from '../models/equipment-option-category.model';
import {MilitaryStandard1691} from '../../../asset/asset-management-lookup/models/military-standard-1691';
import {MinimumEssentialCharacteristics} from '../../../asset/minimum-essential-characteristics/models/minimum-essential-characteristics.model';
import {LcNodeTree, Organization, OrganizationRef} from '@lc-app-models';
import {Nomenclature} from '../../../asset/classification/nomenclature/models/nomenclature.model';

export class RequestApiServiceMock {

  constructor() {
  }

  public buildReviews(requestId) {
    return of();
  }

  public getCriticalCodes() {
    return of();
  }

  public getDevices() {
    return of();
  }

  public getRequestHasConsultants(nomenclatureCode: string, assetType: string, site: OrganizationRef): Observable<boolean> {
    return of(true);
  }

  public getAllMinimumEssentialCharacteristics(deviceCode: string): Observable<MinimumEssentialCharacteristics[]> {
    return of([]);
  }

  public getMilitaryStandard1691ById(id: string): Observable<MilitaryStandard1691> {
    return of(new MilitaryStandard1691());
  }

  public getMilitaryStandard1691ByJsn(jsn: string): Observable<MilitaryStandard1691> {
    return of(new MilitaryStandard1691());
  }

  public getEquipmentRequests(filterId: string) {
    return of();
  }

  public getWorkflowSmeReviewSummaryList(id: string) {
    return of();
  }

  public getHistoricalEquipmentRequests(filterId: string) {
    return of();
  }

  public getEquipmentRequest(id) {
    return of();
  }

  public getEquipmentRequestReasons() {
    return of();
  }

  public getEquipmentRequestTypes() {
    return of();
  }

  public getEquipmentByItemId(partialItemId) {
    return of();
  }

  public getEquipmentItemIdList(partialItemId) {
    return of();
  }

  public getEquipmentItemByItemId(itemId) {
    return of();
  }

  public getLiteratureTypes() {
    return of();
  }

  public getManufacturers() {
    return of();
  }

  public getMountingTypes() {
    return of();
  }

  public getNerCustomers() {
    return of();
  }

  public getRequestCompletionOptions(requestId: string) {
    return of();
  }

  public getOrganization(organizationId: string): Observable<Organization> {
    let org = new Organization();
    org.id = '123';
    return of(org);
  }

  public getTraineeTypes() {
    return of();
  }

  public getTrainingLocations() {
    return of();
  }

  public getReviewResults() {
    return of();
  }

  public searchSiteEquipmentCatalog(searchString) {
    return of();
  }

  public saveEquipmentRequest(equipmentRequest) {
    return of();
  }

  public saveUnsubmittedEquipmentRequest(equipmentRequest) {
    return of();
  }

  public saveEquipmentRequestAttachments(requestId, attachments) {
    return of();
  }

  public removeEquipmentRequestAttachment(requestId, fileData) {
    return of();
  }

  public saveFacilities(equipmentRequest) {
    return of();
  }

  public saveMaintenance(equipmentRequest) {
    return of();
  }

  public saveRequestCustomerInfo(equipmentRequest) {
    return of();
  }

  public saveRequestEquipmentInfo(equipmentRequest) {
    return of();
  }

  public saveRequestExtraItems(equipmentRequest) {
    return of();
  }

  public saveRequestInfo(equipmentRequest) {
    return of();
  }

  public saveRequestSourceOfSupply(equipmentRequest) {
    return of();
  }

  public saveRequestTraining(equipmentRequest) {
    return of();
  }

  public saveSafety(equipmentRequest) {
    return of();
  }

  public saveTechnology(equipmentRequest) {
    return of();
  }

  public saveWorkflowProcess(equipmentRequest) {
    return of();
  }

  public submitForProcessing(request) {
    return of();
  }

  public verifyEcn(ecn, customerID) {
    return of();
  }

  public delete(requestId) {
    return of();
  }

  /********* Comments **********/

  public addProcessComment(requestId, comment) {
    return of();
  }

  public addReviewComment(requestId, reviewDisplayName, comment) {
    return of();
  }

  public removeProcessComment(requestId, commentId) {
    return of();
  }

  public removeReviewComment(requestId, reviewDisplayName, commentId) {
    return of();
  }

  /********* Level Results **********/

  public approve(request) {
    return of();
  }

  public cancel(request, processComment?) {
    return of();
  }

  public canForceUp(requestId, useBuilder) {
    return of();
  }

  public submitForHigherLevelApproval(request) {
    return of();
  }

  public hold(request) {
    return of();
  }

  public reactivate(request) {
    return of();
  }

  public reject(processComment, request) {
    return of();
  }

  public resubmit(requestId) {
    return of();
  }

  public retract(requestId) {
    return of();
  }

  public rework(request) {
    return of();
  }

  /******* Weigh In Results *******/

  public submitReviewResult(resultCode, resultText, requestId, reviewDisplayName, comment) {
    return of();
  }

  public submitReviewStatus(status, request, reviewDisplayName, comment, selectedUserId?) {
    return of();
  }

  /******* Workflow Management *******/

  public getWorkflowDefinition(service) {
    return of();
  }

  public updateWorkflowDefCostCriteria(serviceName, levelID, totalCost) {
    return of();
  }

  public getMaxUploadSize(): Observable<number> {
    return of(10000);
  }

  public getDocumentTypes(): Observable<string[]> {
    return of([]);
  }

  public getEquipmentOptionCategories(): Observable<EquipmentOptionCategory[]> {
    return of();
  }

}
