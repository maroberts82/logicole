import {Observable, of} from 'rxjs';
import {Consultant} from '../../consultant/models/consultant.model';

export class ModalityApiServiceMock {
  constructor() {}

  public getActiveConsultantsByModality(modalityId: string): Observable<Consultant[]> {
    return of([]);
  }

  public getAllActiveConsultantsByOrg(): Observable<Consultant[]> {
    return of([]);
  }
}
