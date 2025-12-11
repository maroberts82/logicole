import {Injectable} from '@angular/core';
import {ApiService} from '../../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {Observable} from 'rxjs';
import {EquipmentRequestSummary} from '../models/equipment-request-summary.model';
import {EquipmentRequest} from '../models/equipment-request.model';
import {RequestCompletionOptions} from '../models/request-completion-options.model';
import {RequestCriticality} from '../models/request-criticality.model';
import {Device} from '../models/device.model';
import {RequestReason} from '../models/request-reason.model';
import {RequestType} from '../models/request-type.model';
import {LiteratureType} from '../models/literature-type.model';
import {EquipmentManufacturer} from '../models/equipment-manufacture.model';
import {EquipmentMountingType} from '../models/equipment-mounting-type.model';
import {Attachment, Customer, Organization, OrganizationRef} from '@lc-app-models';
import {EquipmentTraineeType} from '../models/equipment-trainee-type.model';
import {TraineeLocationType} from '../models/trainee-location-type.model';
import {Review} from '../models/review.model';
import {CatalogItem} from '../models/catalog-item.model';
import {WorkflowProcessing} from '../models/workflow-processing.model';
import {WorkflowDefinition} from '../models/workflow-definition.model';
import {EquipmentOptionCategory} from '../models/equipment-option-category.model';
import {WorkflowSmeReviewSummary} from '../models/workflow-sme-review-summary.model';
import {MinimumEssentialCharacteristics} from '../../../asset/minimum-essential-characteristics/models/minimum-essential-characteristics.model';
import {MilitaryStandard1691} from '../../../asset/asset-management-lookup/models/military-standard-1691';
import {AcquisitionInformation} from '../models/acquisition-information.model';
import {EquipmentRequestPrioritization} from '../../equipment-request-prioritization/models/equipment-request-prioritization.model';

@Injectable()
export class RequestApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.EQUIPMENT_REQUEST_API, logger, http, authenticationService, loaderService);
  }

  public buildReviews(requestId: string): Observable<Review[]> {
    return this.get(`request/buildReviews?requestId=${requestId}`);
  }

  public getCriticalCodes(): Observable<RequestCriticality[]> {
    return this.get('getCriticalCodes');
  }

  public getDevices(): Observable<Device[]> {
    return this.get('getDevices');
  }

  public getDevicesByMec(mecId: string): Observable<Device[]> {
    return this.get(`getDevicesByMec?mecId=${mecId}`);
  }

  public getAllMinimumEssentialCharacteristics(): Observable<MinimumEssentialCharacteristics[]> {
    return this.get(`getAllMinimumEssentialCharacteristics`);
  }

  public getMilitaryStandard1691ById(id: string): Observable<MilitaryStandard1691> {
    return this.get(`getMilitaryStandard1691ById?id=${id}`);
  }

  public getMilitaryStandard1691ByJsn(jsn: string): Observable<MilitaryStandard1691> {
    return this.get(`getMilitaryStandard1691ByJsn?jsn=${jsn}`);
  }

  public getEquipmentRequests(filterId: string): Observable<EquipmentRequestSummary[]> {
    return this.get(`getEquipmentRequests?filterId=${filterId}&isCompleted=false`);
  }

  public getRequestHasConsultants(nomenclatureCode: string, assetType: string, site: OrganizationRef): Observable<boolean> {
    return this.post(`getRequestHasConsultants?nomenclatureCode=${nomenclatureCode}&assetType=${assetType}`, site);
  }

  public buildModalityDocumentationList(deviceCode: string): Observable<AcquisitionInformation> {
    return this.get(`buildModalityDocumentationList?deviceCode=${deviceCode}`);
  }

  public getHistoricalEquipmentRequests(filterId: string): Observable<EquipmentRequestSummary[]> {
    return this.get(`getEquipmentRequests?filterId=${filterId}&isCompleted=true`);
  }

  public getEquipmentRequest(id: string): Observable<EquipmentRequest> {
    return this.get(`getEquipmentRequest?id=${id}`);
  }

  public getWorkflowSmeReviewSummaryList(id: string): Observable<WorkflowSmeReviewSummary[]> {
    return this.get(`request/getWorkflowSmeReviewSummaryList?requestId=${id}`);
  }

  public getEquipmentRequestReasons(): Observable<RequestReason[]> {
    return this.get('getEquipmentRequestReasons');
  }

  public getEquipmentRequestTypes(): Observable<RequestType[]> {
    return this.get('getEquipmentRequestTypes');
  }

  public getLiteratureTypes(): Observable<LiteratureType[]> {
    return this.get('getLiteratureTypes');
  }

  public getManufacturers(): Observable<EquipmentManufacturer[]> {
    return this.get('getEquipmentManufacturers');
  }

  public getEquipmentOptionCategories(): Observable<EquipmentOptionCategory[]> {
    return this.get('getEquipmentOptionCategories');
  }

  public getMountingTypes(): Observable<EquipmentMountingType[]> {
    return this.get('getEquipmentMountingTypes');
  }

  public getNerCustomers(): Observable<Customer[]> {
    return this.get('getNerCustomers');
  }

  public getRequestCompletionOptions(requestId: string): Observable<RequestCompletionOptions> {
    return this.get(`request/getRequestCompletionOptions?requestId=${requestId}`);
  }

  public getTraineeTypes(): Observable<EquipmentTraineeType[]> {
    return this.get('getEquipmentTraineeTypes');
  }

  public getTrainingLocations(): Observable<TraineeLocationType> {
    return this.get('getTraineeLocationTypes');
  }

  public getOrganization(organizationId: string): Observable<Organization> {
    return this.get('getOrganization?organizationId=' + organizationId);
  }

  public searchSiteEquipmentCatalog(searchString: string): Observable<CatalogItem[]> {
    return this.get(`searchSiteEquipmentCatalog?searchString=${encodeURIComponent(searchString)}`);
  }

  public saveEquipmentRequest(equipmentRequest: EquipmentRequest): Observable<EquipmentRequest> {
    return this.post('request/save', equipmentRequest);
  }

  public saveUnsubmittedEquipmentRequest(equipmentRequest: EquipmentRequest) {
    return this.post('request/saveUnsubmittedRequest', equipmentRequest);
  }

  public removeEquipmentRequestAttachment(requestId: string, fileId: string) {
    return this.get(`request/removeAttachment?requestId=${requestId}&fileId=${fileId}`);
  }

  public saveEquipmentRequestAttachment(requestId: string, attachmentToAdd: Attachment): Observable<Attachment> {
    return this.post(`request/saveAttachment?requestId=${requestId}`, attachmentToAdd);
  }

  public saveFacilities(equipmentRequest: EquipmentRequest): Observable<EquipmentRequest> {
    return this.post('request/saveFacilities', equipmentRequest);
  }

  public saveMaintenance(equipmentRequest: EquipmentRequest): Observable<EquipmentRequest> {
    return this.post('request/saveMaintenance', equipmentRequest);
  }

  public saveRequestCustomerInfo(equipmentRequest: EquipmentRequest): Observable<EquipmentRequest> {
    return this.post('request/saveRequestCustomerInfo', equipmentRequest);
  }

  public saveRequestEquipmentInfo(equipmentRequest: EquipmentRequest): Observable<EquipmentRequest> {
    return this.post('request/saveRequestEquipmentInfo', equipmentRequest);
  }

  public saveRequestExtraItems(equipmentRequest: EquipmentRequest): Observable<EquipmentRequest> {
    return this.post('request/saveRequestExtraItems', equipmentRequest);
  }

  public saveRequestInfo(equipmentRequest: EquipmentRequest): Observable<EquipmentRequest> {
    return this.post('request/saveRequestInfo', equipmentRequest);
  }

  public saveRequestSourceOfSupply(equipmentRequest: EquipmentRequest): Observable<EquipmentRequest> {
    return this.post('request/saveRequestSourceOfSupply', equipmentRequest);
  }

  public saveRequestTraining(equipmentRequest: EquipmentRequest): Observable<EquipmentRequest> {
    return this.post('request/saveRequestTraining', equipmentRequest);
  }

  public saveSafety(equipmentRequest: EquipmentRequest): Observable<EquipmentRequest> {
    return this.post('request/saveSafety', equipmentRequest);
  }

  public saveTechnology(equipmentRequest: EquipmentRequest): Observable<EquipmentRequest> {
    return this.post('request/saveTechnology', equipmentRequest);
  }

  public saveWorkflowProcess(equipmentRequest: EquipmentRequest): Observable<EquipmentRequest> {
    return this.post('request/saveWorkflowProcess', equipmentRequest);
  }

  public submitForProcessing(equipmentRequest: EquipmentRequest): Observable<EquipmentRequest> {
    return this.post('request/submitForProcessing', equipmentRequest);
  }

  public verifyEcn(ecn: string, customerID: string): Observable<any> {
    return this.get(`request/verifyEcn?ecn=${ecn}&customerID=${customerID}`);
  }

  public delete(requestId: string): Observable<EquipmentRequest> {
    return this.get(`request/delete?requestId=${requestId}`);
  }

  /********* Comments **********/

  public addProcessComment(requestId: string, comment: string) {
    return this.post(`request/addProcessComment?requestId=${requestId}`, comment);
  }

  public addReviewComment(requestId: string, reviewDisplayName: string, comment: string): Observable<Review> {
    return this.post(`request/addReviewComment?requestId=${requestId}&reviewDisplayName=${reviewDisplayName}`, comment);
  }

  public removeProcessComment(requestId: string, commentId: string): Observable<WorkflowProcessing> {
    return this.post(`request/removeProcessComment?requestId=${requestId}&commentId=${commentId}`, {});
  }

  public removeReviewComment(requestId: string, reviewDisplayName: string, commentId: string): Observable<Review> {
    return this.get(`request/removeReviewComment?requestId=${requestId}&reviewDisplayName=${reviewDisplayName}&commentId=${commentId}`);
  }

  /********* Level Results **********/

  public approve(equipmentRequest: EquipmentRequest): Observable<EquipmentRequest> {
    return this.post('request/approve', equipmentRequest);
  }

  public cancel(processComment: string, requestId: string): Observable<EquipmentRequest> {
    return this.post(`request/cancel?requestId=${requestId}`, processComment);
  }

  public submitForHigherLevelApproval(equipmentRequest: EquipmentRequest): Observable<EquipmentRequest> {
    return this.post('request/submitForHigherLevelApproval', equipmentRequest);
  }

  public hold(processComment: string, requestId: string): Observable<EquipmentRequest> {
    return this.post(`request/hold?requestId=${requestId}`, processComment);
  }

  public reactivate(equipmentRequest: EquipmentRequest): Observable<EquipmentRequest> {
    return this.post('request/reactivate', equipmentRequest);
  }

  public reject(processComment: string, requestId: string): Observable<EquipmentRequest> {
    return this.post(`request/reject?requestId=${requestId}`, processComment);
  }

  public getRequestPrioritizationByRequestId(requestId: string): Observable<EquipmentRequestPrioritization> {
    return this.get(`request/getRequestPrioritizationByRequestId?requestId=${requestId}`);
  }

  public reSendToPrioritization(requestId: string): Observable<WorkflowProcessing> {
    return this.get(`request/reSendToPrioritization?requestId=${requestId}`);
  }

  public resubmit(requestId: string): Observable<EquipmentRequest> {
    return this.get(`request/resubmit?requestId=${requestId}`);
  }

  public retract(processComment: string, requestId: string): Observable<EquipmentRequest> {
    return this.post(`request/retract?requestId=${requestId}`, processComment);
  }

  public rework(processComment: string, requestId: string): Observable<EquipmentRequest> {
    return this.post(`request/rework?requestId=${requestId}`, processComment);
  }

  /******* Weigh In Results *******/

  public submitReviewResult(resultCode, resultText, requestId, reviewDisplayName, comment) {
    return this.post(`request/submitReviewResult?requestId=${requestId}&resultCode=${resultCode}&resultText=${resultText}&reviewDisplayName=${reviewDisplayName}`, comment);
  }

  public submitReviewStatus(status: string, requestId: string, reviewDisplayName: string, comment: string, selectedUserId?: string): Observable<Review> {
    return this.post(`request/submitReviewStatus?requestId=${requestId}&status=${status}&reviewDisplayName=${reviewDisplayName}&selectedUserId=${selectedUserId}`, comment);
  }

  /******* Workflow Management *******/

  public getWorkflowProcessingById(id: string): Observable<WorkflowProcessing> {
    return this.post(`request/getWorkflowProcessById?id=${id}`, {});
  }

  public getWorkflowDefinitionById(id: string): Observable<WorkflowDefinition> {
    return this.get(`request/workflowDefinition/getDefinitionById?id=${id}`);
  }

  public getWorkflowDefinition(service: string): Observable<WorkflowDefinition> {
    return this.get(`request/workflowDefinition/getWorkflowDefinitionByService?service=${service}`);
  }

  public updateWorkflowDefCostCriteria(serviceName, levelID, totalCost) {
    return this.get(`request/updateWorkflowDefCostCriteria?serviceName=${serviceName}&levelID=${levelID}&totalCost=${totalCost}`);
  }

  public getMaxUploadSize(): Observable<number> {
    return this.get('getMaxUploadSize');
  }

  public getDocumentTypes(): Observable<string[]> {
    return this.get('getDocumentTypes');
  }

  /******** Equipment Request Dashboard *************/

  public getEquipRequestDashboardInfo(): Observable<any> {
    return this.get('getEquipRequestDashboardInfo');
  }

  public getNewRequest() {
    return this.get('getNewEquipmentRequest');
  }

}
