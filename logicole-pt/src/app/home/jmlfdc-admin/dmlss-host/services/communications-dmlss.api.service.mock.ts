import {Observable, of} from 'rxjs';
import {CommunicationsDmlssHost} from '../models/communications-dmlss-host.model';
import {EhrRequestResponse} from '../../../communications/ehr-messages/models/ehr-request-response.model';

export class CommunicationsDmlssApiServiceMock {

  constructor() {
  }

  public getCommunicationsDmlssHostList(): Observable<Array<CommunicationsDmlssHost>> {
    return of([]);
  }

  public checkAllDmlssConnectivity(): Observable<EhrRequestResponse> {
    return of();
  }

  public checkDmlssConnectivity(dodaacs: Array<string>) {
    return of([]);
  }
}
