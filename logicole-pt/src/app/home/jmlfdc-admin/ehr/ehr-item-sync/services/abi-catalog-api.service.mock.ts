import {EhrSearchCriteria} from '../../models/ehr-search-criteria.model';
import {Observable, of} from 'rxjs';
import {AbiCatalogRecord} from '../models/abi-catalog-record.model';

export class AbiCatalogApiServiceMock {

  constructor() {
  }

  public findByEHRSearchCriteria(ehrSearchCriteria: EhrSearchCriteria): Observable<Array<AbiCatalogRecord>> {
    return of([new AbiCatalogRecord()]);
  }
}
