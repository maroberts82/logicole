import { Injectable } from '@angular/core';
import {LoaderService} from '../../../../services/loader.service';
import {AuthenticationService} from '@lc-services/*';
import {HttpClient} from '@angular/common/http';
import {LoggerService} from '@lc-logger-service';
import {ApiService} from '../../../../services/api.service';
import {ApiConstants} from '@lc-constants/*';
import {EquipmentRequestPrioritization} from '../models/equipment-request-prioritization.model';
import {Observable} from 'rxjs';

@Injectable()
export class EquipmentRequestPrioritizationApiService extends ApiService {

  constructor(logger: LoggerService,
              http: HttpClient,
              authenticationService: AuthenticationService,
              protected loaderService: LoaderService) {
    super(ApiConstants.EQUIPMENT_REQUEST_API, logger, http, authenticationService, loaderService);
  }

  public cancelPrioritization(prioritizationList: EquipmentRequestPrioritization[]): Observable<EquipmentRequestPrioritization[]> {
    return this.post('request/cancelPrioritization', prioritizationList);
  }

  public removeRequestPrioritization(id: string): Observable<EquipmentRequestPrioritization[]> {
    return this.get(`request/removeRequestPrioritization?id=${id}`);
  }

  public getPrioritizedRequestPrioritization(): Observable<EquipmentRequestPrioritization[]> {
    return this.get('request/getPrioritizedRequestPrioritization');
  }

  public getValueOfRequestsSentToDmlss(startDate: Date, endDate: Date): Observable<number> {
    return this.get(`request/getValueOfRequestsSentToDmlss?startDate=${startDate}&endDate=${endDate}`);
  }

  public sendPrioritizedRequestsToDmlss(prioritizationList: EquipmentRequestPrioritization[]): Observable<EquipmentRequestPrioritization[]> {
    return this.post('request/sendPrioritizedRequestsToDmlss', prioritizationList);
  }

  public updatePrioritizedRequests(prioritizationList: EquipmentRequestPrioritization[]): Observable<number> {
    return this.post('request/updatePrioritizedRequests', prioritizationList);
  }

}
