import {EhrSearchCriteria} from '../../models/ehr-search-criteria.model';
import {Offer} from '../models/offer.model';
import {Observable, of} from 'rxjs';
import {OfferSummary} from '../models/offer-summary.model';

export class OfferApiServiceMock {

  constructor() {
  }

  public getOfferById(id: string): Observable<Offer> {
    return of(new Offer());
  }

  public getOffersByEHRSearchCriteria(ehrOfferSearch: EhrSearchCriteria): Observable<Array<OfferSummary>> {
    return of([new OfferSummary()]);
  }

  public getEHREnabledenterpriseProductIdentifierCount(enterpriseProductIdentifier: string){
    return of( 0);
  }

}
