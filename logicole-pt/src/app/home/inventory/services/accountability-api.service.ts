import { Injectable } from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {AuthenticationService} from '@lc-services/*';
import {LoaderService} from '../../../services/loader.service';
import {ApiConstants} from '@lc-constants/*';
import { HttpClient } from '@angular/common/http';
import {ApiService} from '../../../services/api.service';
import {InvAccountabilityRecord} from '../models/inv-accountability-record.model';
import {InvAccountabilityLog} from '../models/inv-accountability-log.model';
import {OrganizationRef} from '@lc-app-models';
import {Observable} from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AccountabilityApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.ACCOUNTABILITY_API, logger, http, authenticationService, loaderService);
  }

  public getGainTypes() {
    return this.get('getGainTypes');
  }

  public recordGain(accountabilityRecord: InvAccountabilityRecord) {
    return this.post('recordGain', accountabilityRecord);
  }

  public getAccountabilityLogsByItemLocationId(itemLocationId: string) {
    return this.get('getAccountabilityLogsByItemLocationId?itemLocationId=' + itemLocationId);
  }

  public getLossTypes() {
    return this.get('getLossTypes');
  }

  public recordLoss(accountabilityRecord: InvAccountabilityRecord) {
    return this.post('recordLoss', accountabilityRecord);
  }

  public recordCommercialReturn(accountabilityRecord: InvAccountabilityRecord) {
    return this.post('recordCommercialReturn', accountabilityRecord);
  }

  public recordCustomerReturn(accountabilityRecord: InvAccountabilityRecord) {
    return this.post('recordCustomerReturn', accountabilityRecord);
  }

  public transferQuantity(accountabilityRecord: InvAccountabilityRecord) {
    return this.post('transferQuantity', accountabilityRecord);
  }

  public recordDestruction(accountabilityRecord: InvAccountabilityRecord) {
    return this.post('recordDestruction', accountabilityRecord);
  }

  public getDestructionMethods() {
    return this.get('getDestructionMethods');
  }

  public saveAccountabilityLog(accountabilityLog: InvAccountabilityLog) {
    return this.post('saveAccountabilityLog', accountabilityLog);
  }

  public saveAccountabilityLogs(accountabilityLogs: InvAccountabilityLog[]) {
    return this.post('saveAccountabilityLogs', accountabilityLogs);
  }

  public getCustomerList(orgNodeId: string ): Observable<OrganizationRef[]> {
    return this.get('getCustomerList?nodeId=' + orgNodeId);
  }

  public issueNonRoutine(accountablityRecord: InvAccountabilityRecord): Observable<number> {
    return this.post('issueNonRoutine', accountablityRecord);
  }
}
