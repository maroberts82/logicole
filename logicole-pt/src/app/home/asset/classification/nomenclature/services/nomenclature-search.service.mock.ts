import {Injectable} from '@angular/core';
import {Observable, of} from 'rxjs';
import {NomenclatureDetail} from '../models/nomenclature-detail.model';

@Injectable()
export class NomenclatureSearchServiceMock {

  constructor() {
  }

  public getNomenclatureSearchResults(searchValue, filters: Array<any>, searchWithinResults: Array<string>): Observable<any> {
    return of([new Object()]);
  }

  public getNomenclatureById(id: string): Observable<any> {
    const nomenclatureDetail: NomenclatureDetail[] = [];
    const nm: NomenclatureDetail = new NomenclatureDetail();
    nm.nomenclatureCode = 's';
    nomenclatureDetail.push(nm);
    return of(nomenclatureDetail);
  }
}
