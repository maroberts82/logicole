import {Injectable} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {Observable} from 'rxjs';
import {EquipmentTestingApiService} from './equipment-testing-api.service';
import {EquipmentRequest} from '../../../equipment/equipment-requests/models/equipment-request.model';
import {WorkflowProcessing} from '../../../equipment/equipment-requests/models/workflow-processing.model';
import {SyncEquipmentResult} from '../../../equipment/equipment-records/models/sync-equipment-result';

@Injectable()
export class EquipmentTestingService {

  private serviceName: string = 'Equipment Testing Service';

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private equipmentTestingApiService: EquipmentTestingApiService) {
    this.logger.debug(`${this.serviceName} - Start`);
  }

  public maxFileSize: string = '';


  public sendViaReqNum(requestNum) {
    this.logger.debug(`${this.serviceName} - equipment request num: ` + requestNum);
    return this.equipmentTestingApiService.sendViaReqNum(requestNum);
  }

  public sendViaObjId(id) {
    this.logger.debug(`${this.serviceName} - equipment id: ` + id);
    return this.equipmentTestingApiService.sendViaObjId(id);
  }

  public lookupNerViaReqNum(reqNum): Observable<EquipmentRequest> {
    return this.equipmentTestingApiService.getEquipmentRequestByReqNum(reqNum);
  }

  public lookupNerViaObjId(id): Observable<EquipmentRequest> {
    return this.equipmentTestingApiService.getEquipmentRequestById(id);
  }

  public getEquipmentRecordByMeId(dodaac, meId): Observable<number> {
    return this.equipmentTestingApiService.getEquipmentRecordByMeId(dodaac, meId);
  }

  public getEquipmentRecordByItemId(dodaac, itemId): Observable<number> {
    return this.equipmentTestingApiService.getEquipmentRecordByItemId(dodaac, itemId);
  }

  public getSiteEquipmentRecordAfterDate(dodaac, modifiedDate): Observable<number> {
    return this.equipmentTestingApiService.getSiteEquipmentRecordAfterDate(dodaac, modifiedDate);
  }

  public syncEquipmentRecordCounts(): Observable<SyncEquipmentResult> {
    return this.equipmentTestingApiService.syncEquipmentRecordCounts();
  }

  public reloadWorkflowStateRules() {
    return this.equipmentTestingApiService.reloadWorkflowStateRules();
  }

  public getWorkflowProcessById(id): Observable<WorkflowProcessing> {
    return this.equipmentTestingApiService.getWorkflowProcessById(id);
  }

  public getDmlssSiteNerCustomer(siteDodaac: string): Observable<EquipmentRequest[]> {
    return this.equipmentTestingApiService.getDmlssSiteNerCustomer(siteDodaac);
  }
}
