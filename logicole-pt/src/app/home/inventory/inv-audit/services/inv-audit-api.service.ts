import {Injectable} from '@angular/core';
import {HttpClient} from '@angular/common/http';
import {ApiConstants} from '@lc-constants/*';
import {ApiService} from '../../../../services/api.service';
import {AuthenticationService, LoggerService} from '@lc-services/*';
import {LoaderService} from '../../../../services/loader.service';
import {InvAudit} from '../models/inv-audit.model';
import {Observable} from 'rxjs';
import {InvAuditStatusRef} from '../models/inv-audit-status-ref.model';
import {InvAuditTypeRef} from '../models/inv-audit-type-ref.model';
import {InvAuditCount} from '../models/inv-audit-count.model';
import { Offer } from 'app/home/order/catalog/catalog-search/models/offer.model';

@Injectable({
  providedIn: 'root'
})
export class InvAuditApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.AUDIT_API, logger, http, authenticationService, loaderService);
  }

  public addItemToCountList(auditId: string, offer: Offer): Observable<InvAuditCount[]> {
    return this.post('addItemToCountList?auditId=' + auditId, offer);
  }

  public beginInventory(inventoryAudit: InvAudit): Observable<InvAudit> {
    return this.post('beginInventory', inventoryAudit);
  }

  public cancelSchedule(inventoryAudit: InvAudit): Observable<InvAudit> {
    return this.post('cancelSchedule', inventoryAudit);
  }

  public completeAudit(inventoryAudit: InvAudit): Observable<InvAudit> {
    return this.post('completeAudit', inventoryAudit);
  }

  public createSchedule(inventoryAudit: InvAudit): Observable<InvAudit> {
    return this.post('createSchedule', inventoryAudit);
  }

  public deleteAuditCount(invAuditCount: InvAuditCount) {
    return this.post('deleteAuditCount', invAuditCount);
  }

  public getAuditStatusList(): Observable<InvAuditStatusRef[]> {
    return this.get('getAuditStatusList');
  }

  public getAuditTypes(): Observable<InvAuditTypeRef[]> {
    return this.get('getAuditTypes');
  }

  public getCountListByAudit(auditId: string): Observable<InvAuditCount[]> {
    return this.get('getCountListByAudit?auditId=' + auditId);
  }

  public getCountListByStorageArea(auditId: string, storageAreaId: string): Observable<InvAuditCount[]> {
    return this.get('getCountListByStorageArea?auditId=' + auditId + '&storageAreaId=' + storageAreaId);
  }

  public getFinalizeListByAudit(auditId: string): Observable<InvAuditCount[]> {
    return this.get('getFinalizeListByAudit?auditId=' + auditId);
  }

  public getInventoryAuditById(inventoryAuditId: string): Observable<InvAudit> {
    return this.get('getInventoryAuditById?inventoryAuditId=' + inventoryAuditId);
  }

  public getInventoryAuditsByInventorySystemId(inventorySystemId: string) {
    return this.get('getInventoryAuditsByInventorySystemId?inventorySystemId=' + inventorySystemId);
  }

  public getResearchListByAudit(auditId: string): Observable<InvAuditCount[]> {
    return this.get('getResearchListByAudit?auditId=' + auditId);
  }

  public getResearchListByStorageArea(auditId: string, storageAreaId: string): Observable<InvAuditCount[]> {
    return this.get('getResearchListByStorageArea?auditId=' + auditId + '&storageAreaId=' + storageAreaId);
  }

  public saveAuditNotificationContacts(invAudit: InvAudit): Observable<InvAudit> {
    return this.post('saveAuditNotificationContacts', invAudit);
  }

  public saveAuditPOCInfo(invAudit: InvAudit): Observable<InvAudit> {
    return this.post('saveAuditPOCInfo', invAudit);
  }

  public saveAuditScheduleInfo(invAudit: InvAudit): Observable<InvAudit> {
    return this.post('saveAuditScheduleInfo', invAudit);
  }

  public saveAuditScopeInfo(invAudit: InvAudit): Observable<InvAudit> {
    return this.post('saveAuditScopeInfo', invAudit);
  }

  public saveCountListByAudit(auditId: string, countList: Array<InvAuditCount>) {
    return this.post('saveCountListByAudit?auditId=' + auditId, countList);
  }

  public saveResearchListByAudit(auditId: string, researchList: Array<InvAuditCount>) {
    return this.post('saveResearchListByAudit?auditId=' + auditId, researchList);
  }

  public submitResearchListByAudit(auditId: string, researchList: Array<InvAuditCount>) {
    return this.post('submitResearchListByAudit?auditId=' + auditId, researchList);
  }

  public transferAuditCount(invAuditCount: InvAuditCount) {
    return this.post('transferAuditCount', invAuditCount);
  }
}
