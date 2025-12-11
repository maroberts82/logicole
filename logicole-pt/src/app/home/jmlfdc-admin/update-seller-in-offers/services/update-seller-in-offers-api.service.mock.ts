import {of} from 'rxjs';

export class UpdateSellerInOffersApiServiceMock {


  public getSellerList() {
    const seller = { seller: {sellerName: 'Ted'}, sellerTypeDescription: 'test', sellerQualifiers: 'test' };
    return of([seller]);
  }

  public updateSellersAndOffers(changeToSellerName: string, sellerNamesToUpdate: Array<string>) {
    return of();
  }
}
