import {Observable, of} from 'rxjs';
import {InvAuditCount} from '../models/inv-audit-count.model';
import {InvAudit} from '../models/inv-audit.model';
import {InvAuditStatusRef} from '../models/inv-audit-status-ref.model';
import {InvAuditTypeRef} from '../models/inv-audit-type-ref.model';
import { Offer } from 'app/home/order/catalog/catalog-search/models/offer.model';

export class InvAuditApiServiceMock {

  public addItemToCountList(auditId: string, offer: Offer): Observable<InvAuditCount[]> {
    return of();
  }

  public beginInventory(inventoryAudit: InvAudit): Observable<InvAudit> {
    return of();
  }

  public cancelSchedule(inventoryAudit: InvAudit): Observable<InvAudit> {
    return of();
  }

  public completeAudit(inventoryAudit: InvAudit): Observable<InvAudit> {
    return of();
  }

  public createSchedule(inventoryAudit: InvAudit): Observable<InvAudit> {
    return of();
  }

  public deleteAuditCount(invAuditCount: InvAuditCount) {
    return of();
  }

  public getAuditStatusList(): Observable<InvAuditStatusRef[]> {
    return of();
  }

  public getAuditTypes(): Observable<InvAuditTypeRef[]> {
    return of();
  }

  public getCountListByAudit(auditId: string): Observable<InvAuditCount[]> {
    return of();
  }

  public getCountListByStorageArea(auditId: string, storageAreaId: string): Observable<InvAuditCount[]> {
    return of();
  }

  public getFinalizeListByAudit(auditId: string): Observable<InvAuditCount[]> {
    return of();
  }

  public getInventoryAuditById(inventoryAuditId: string): Observable<InvAudit> {
    return of();
  }

  public getInventoryAuditsByInventorySystemId(inventoryOwnerId: string) {
    return of();
  }

  public getResearchListByAudit(auditId: string): Observable<InvAuditCount[]> {
    return of();
  }

  public getResearchListByStorageArea(auditId: string, storageAreaId: string): Observable<InvAuditCount[]> {
    return of();
  }

  public saveAuditNotificationContacts(invAudit: InvAudit): Observable<InvAudit> {
    return of();
  }

  public saveAuditPOCInfo(invAudit: InvAudit): Observable<InvAudit> {
    return of();
  }

  public saveAuditScheduleInfo(invAudit: InvAudit): Observable<InvAudit> {
    return of();
  }

  public saveAuditScopeInfo(invAudit: InvAudit): Observable<InvAudit> {
    return of();
  }

  public saveCountListByAudit(auditId: string, countList: Array<InvAuditCount>) {
    return of();
  }

  public saveResearchListByAudit(auditId: string, researchList: Array<InvAuditCount>) {
    return of();
  }

  public submitResearchListByAudit(auditId: string, researchList: Array<InvAuditCount>) {
    return of();
  }

  public transferAuditCount(invAuditCount: InvAuditCount) {
    return of();
  }


}
