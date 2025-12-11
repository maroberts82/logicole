import {Injectable} from '@angular/core';
import {LoggerService, AuthenticationService} from '@lc-services/*';
import {ApiService} from '../../../../services/api.service';
import {LoaderService} from '../../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import {HttpClient} from '@angular/common/http';
import {Observable} from 'rxjs';
import {EquipmentRequest} from '../../../equipment/equipment-requests/models/equipment-request.model';
import {WorkflowProcessing} from '../../../equipment/equipment-requests/models/workflow-processing.model';
import {SyncEquipmentResult} from '../../../equipment/equipment-records/models/sync-equipment-result';

@Injectable()
export class EquipmentTestingApiService extends ApiService {

  private serviceName: string = 'EquipmentTestingApiService';

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.SYSTEM_API, logger, http, authenticationService, loaderService);
    this.logger.debug (`${this.serviceName} - Start`);
  }

  public sendViaReqNum(reqNum) {
    return this.get('sendEquipmentRequestToDMLSSByReqNum?reqNum=' + reqNum);
  }

  public sendViaObjId(objId) {
    return this.get('sendEquipmentRequestToDMLSSById?objId=' + objId);
  }

  public getEquipmentRequestByReqNum(reqNum): Observable<EquipmentRequest> {
    return this.get('getEquipmentRequestByReqNum?reqNum=' + reqNum);
  }

  public getEquipmentRequestById(id): Observable<EquipmentRequest> {
    return this.get('getEquipmentRequestById?objId=' + id);
  }

  public getEquipmentRecordByMeId(dodaac, meId): Observable<number> {
    return this.get('getSiteEquipmentRecordByMeId?siteDoDAAC=' + dodaac + '&meId=' + meId);
  }

  public getEquipmentRecordByItemId(dodaac, itemId): Observable<number> {
    return this.get('getSiteEquipmentRecordByItemId?siteDoDAAC=' + dodaac + '&itemId=' + itemId);
  }

  public getSiteEquipmentRecordAfterDate(dodaac, modifiedDate): Observable<number> {
    return this.get('getSiteEquipmentRecordAfterDate?siteDoDAAC=' + dodaac + '&modifiedDate=' + modifiedDate);
  }

  public sendEquipmentRecordFile(fileId: string) {
    return this.get('processUploadedEquipmentRecordFile?fileId=' + fileId);
  }

  public syncEquipmentRecordCounts(): Observable<SyncEquipmentResult>{
    return this.get('syncEquipmentRecordCounts');
  }

  public reloadWorkflowStateRules() {
    return this.get('reloadWorkflowStateRules');
  }

  public getWorkflowProcessById(id): Observable<WorkflowProcessing> {
    return this.get('getWorkflowProcessById?id=' + id);
  }

  public getDmlssSiteNerCustomer(siteDodaac) {
    return this.get('getDmlssSiteNerCustomer?siteDodaac=' + siteDodaac);
  }
}
