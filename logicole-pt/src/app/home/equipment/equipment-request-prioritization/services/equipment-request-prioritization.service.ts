import {Injectable} from '@angular/core';
import {EquipmentRequestPrioritizationApiService} from './equipment-request-prioritization-api.service';
import {EquipmentRequestPrioritization} from '../models/equipment-request-prioritization.model';
import {Observable, of} from 'rxjs';
import {catchError, map} from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';

@Injectable()
export class EquipmentRequestPrioritizationService {

  constructor(private equipmentRequestPrioritizationApiService: EquipmentRequestPrioritizationApiService,
              private notificationService: NotificationService) { }

  public cancelPrioritization(requestList: EquipmentRequestPrioritization[]): Observable<EquipmentRequestPrioritization[]> {
    return this.equipmentRequestPrioritizationApiService.cancelPrioritization(requestList).pipe(
      map(result => {
        this.notificationService.successMsg('Requests Cancelled');
        return result;
      }),
      catchError(error => {
        return of([]);
      }));
  }

  public removeRequestPrioritization(requestPrioritizationId: string): Observable<EquipmentRequestPrioritization[]> {
    return this.equipmentRequestPrioritizationApiService.removeRequestPrioritization(requestPrioritizationId);
  }

  public getPrioritizedRequestPrioritization(): Observable<EquipmentRequestPrioritization[]> {
    return this.equipmentRequestPrioritizationApiService.getPrioritizedRequestPrioritization().pipe(
      map(result => {
        return result;
      }),
      catchError(error => {
        return of([]);
      }));
  }

  public getValueOfRequestsSentToDmlss(startDate: Date, endDate: Date): Observable<number> {
    return this.equipmentRequestPrioritizationApiService.getValueOfRequestsSentToDmlss(startDate, endDate).pipe(
      map(result => {
        return result;
      }),
      catchError(error => {
        return of(0);
      }));
  }

  public sendPrioritizedRequestsToDmlss(prioritizationList: EquipmentRequestPrioritization[]): Observable<EquipmentRequestPrioritization[]> {
    return this.equipmentRequestPrioritizationApiService.sendPrioritizedRequestsToDmlss(prioritizationList).pipe(
      map(result => {
        this.notificationService.successMsg('Prioritized List Sent to DMLSS');
        return result;
      }),
      catchError(error => {
        return of([]);
      }));
  }

  public updatePrioritizedRequests(prioritizationList: EquipmentRequestPrioritization[]): Observable<number> {
    return this.equipmentRequestPrioritizationApiService.updatePrioritizedRequests(prioritizationList).pipe(
      map(result => {
        this.notificationService.successMsg('Prioritized List Saved');
        return result;
      }),
      catchError(error => {
        return of(0);
      }));
  }
}
