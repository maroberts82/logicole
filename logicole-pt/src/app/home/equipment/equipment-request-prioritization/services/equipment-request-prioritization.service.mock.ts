import {of} from 'rxjs';

export class EquipmentRequestPrioritizationServiceMock {

  constructor() {
  }

  public cancelPrioritization(requestList) {
    return of();
  }

  public getPrioritizedRequestPrioritization() {
    return of();
  }

  public getValueOfRequestsSentToDmlss(startDate: Date, endDate: Date) {
    return of();
  }

  public sendPrioritizedRequestsToDmlss(prioritizationList) {
    return of();
  }

  public updatePrioritizedRequests(prioritizationList) {
    return of();
  }

}
