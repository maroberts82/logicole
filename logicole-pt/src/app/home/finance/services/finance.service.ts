import {Injectable} from '@angular/core';
import {LoggerService} from '@lc-services/*';
import {BehaviorSubject, Observable, Subject} from 'rxjs';
import {PurchaseCardApiService} from './purchase-card-api.service';
import {takeUntil} from 'rxjs/operators';
import {PurchaseCard} from '../models/purchase-card.model';
import {UserProfileRef} from '../../../models/user-profile-ref.model';
import {OrganizationRef} from '@lc-app-models';

@Injectable({
  providedIn: 'root'
})
export class FinanceService {
  private serviceName: String = 'FinanceService';
  public refreshPurchaseCards$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  constructor(private logger: LoggerService,
              public purchaseCardApiService: PurchaseCardApiService) {
    this.logger.info(`${this.serviceName} - Start`);
  }

  public getPurchaseCardsBySearchText(searchText: string, userProfileId, destroy$: Subject<boolean>): Observable<PurchaseCard[]> {
    return this.purchaseCardApiService.getPurchaseCardsBySearchText(searchText, userProfileId)
      .pipe(
        takeUntil(destroy$)
      );
  }

  public getPurchaseCardsByRef(userProfileRefId: string, destroy$: Subject<boolean>): Observable<PurchaseCard[]> {
    return this.purchaseCardApiService.getPurchaseCardsByRef({ id: userProfileRefId } as UserProfileRef)
      .pipe(
        takeUntil(destroy$)
      );
  }

  public getPurchaseCardsByOrg(organizationRef: OrganizationRef, destroy$: Subject<boolean>): Observable<PurchaseCard[]> {
    return this.purchaseCardApiService.getPurchaseCardsByOrg(organizationRef)
      .pipe(
        takeUntil(destroy$)
      );
  }

  public createPurchaseCard(purchaseCard: PurchaseCard, destroy$: Subject<boolean>): Observable<PurchaseCard> {
    return this.purchaseCardApiService.createPurchaseCard(purchaseCard)
      .pipe(
        takeUntil(destroy$)
      );
  }

  public getPurchaseCardById(id: string, destroy$: Subject<boolean>): Observable<PurchaseCard> {
    return this.purchaseCardApiService.getPurchaseCardById(id)
      .pipe(
        takeUntil(destroy$)
      );
  }

  public updatePurchaseCard(purchaseCard: PurchaseCard, destroy$: Subject<boolean>): Observable<PurchaseCard> {
    return this.purchaseCardApiService.updatePurchaseCard(purchaseCard)
      .pipe(
        takeUntil(destroy$)
      );
  }
}
