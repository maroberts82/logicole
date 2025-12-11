import {PurchaseCard} from '../models/purchase-card.model';
import {Observable, of, Subject} from 'rxjs';
import {OrganizationRef} from '@lc-app-models';
import {PurchaseCardApiServiceMock} from './puchase-card-api.service.mock';

export class FinanceServiceMock {
  private serviceName: String = 'FinanceService';

  public purchaseCardApiService: PurchaseCardApiServiceMock = new PurchaseCardApiServiceMock();
  public workflowApiService: PurchaseCardApiServiceMock = new PurchaseCardApiServiceMock();

  public getPurchaseCardsBySearchText(searchText: string, userProfileId, destroy$: Subject<boolean>): Observable<PurchaseCard[]> {
    return of([new PurchaseCard()]);
  }

  public getPurchaseCardsByRef(userProfileRefId: string, destroy$: Subject<boolean>): Observable<PurchaseCard[]> {
    return of([new PurchaseCard()]);
  }

  public createPurchaseCard(purchaseCard: PurchaseCard, destroy$: Subject<boolean>): Observable<PurchaseCard> {
    return of(new PurchaseCard());
  }

  public getPurchaseCardsByOrg(organizationRef: OrganizationRef, destroy$: Subject<boolean>): Observable<PurchaseCard[]> {
    return of([new PurchaseCard()]);
  }

  public getPurchaseCardById(id: string, destroy$: Subject<boolean>): Observable<PurchaseCard> {
    return of(new PurchaseCard());
  }

  public updatePurchaseCard(purchaseCard: PurchaseCard, destroy$: Subject<boolean>): Observable<PurchaseCard> {
    return of(new PurchaseCard());
  }
}
