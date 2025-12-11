import { Offer } from 'app/home/order/catalog/catalog-search/models/offer.model';
import { of } from 'rxjs/internal/observable/of';

export class InvExcessOfferApiServiceMock {


  public getOfferById(id: string) {
    return of(new Offer());
  }

  public getOfferByEnterpriseProductIdentifier(organizationIdentifier: string, enterpriseProductIdentifier: string): any {
    return of();
  }
}
