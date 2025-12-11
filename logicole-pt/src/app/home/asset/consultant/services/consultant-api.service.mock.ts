import {SearchInput} from '../../../../models/search-input.model';
import {Observable, of} from 'rxjs';
import {SearchResult} from '../../../../models/search-result.model';
import {Consultant} from '../models/consultant.model';
import {UserProfile} from '@lc-app-models';
import {ModalityRef} from '../../modality/models/modality-ref.model';

export class ConsultantApiServiceMock {

  constructor() {
  }

  public aggregateSearchConsultant(searchInput: SearchInput): Observable<SearchResult<Consultant>> {
    return of(new SearchResult());
  }

  public getConsultantById(id: string): Observable<Consultant> {
    return of(new Consultant());
  }

  public getPotentialConsultantUserProfiles(): Observable<UserProfile[]> {
    return of([]);
  }

  public getModalityRefs(): Observable<ModalityRef[]> {
    return of([]);
  }

  public createConsultant(consultant: Consultant): Observable<Consultant> {
    return of(new Consultant());
  }

  public saveConsultant(consultant: Consultant): Observable<Consultant> {
    return of(new Consultant());
  }

  public setConsultantIsActive(consultant: Consultant): Observable<Consultant> {
    return of(new Consultant());
  }
}
