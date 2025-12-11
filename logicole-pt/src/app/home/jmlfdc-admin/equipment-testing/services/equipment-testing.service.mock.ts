import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {EquipmentRequest} from '../../../equipment/equipment-requests/models/equipment-request.model';
import {SyncEquipmentResult} from '../../../equipment/equipment-records/models/sync-equipment-result';
import {WorkflowProcessing} from '../../../equipment/equipment-requests/models/workflow-processing.model';

@Injectable()
export class EquipmentTestingServiceMock {

  private serviceName: string = 'Equipment Testing Service Mock';

  constructor() {
  }

  public lookupNerViaReqNum(reqNum): Observable<EquipmentRequest>{
    return of(new EquipmentRequest);
  }

  public lookupNerViaObjId(id): Observable<EquipmentRequest>{
    return of(new EquipmentRequest);
  }

  public getEquipmentRecordByMeId(dodaac, meId){
    return of();
  }

  public getEquipmentRecordByItemId(dodaac, itemId){
    return of();
  }

  public getSiteEquipmentRecordAfterDate(dodaac, modifiedDate){
    return of();
  }

  public onUploadCompleted(): void {
    return ;
  }

  public reloadWorkflowStateRules(){
    return of();
  }

  public syncEquipmentRecordCounts(): Observable<SyncEquipmentResult>{
    return of(new SyncEquipmentResult);
  }

  public getWorkflowProcessById(id): Observable<WorkflowProcessing> {
    return of(new WorkflowProcessing);
  }

  public getDmlssSiteNerCustomer(siteDodaac){
    return of([]);
  }

}
