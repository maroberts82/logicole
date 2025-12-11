import {Component, OnDestroy, OnInit} from '@angular/core';
import {EhrItemSyncService} from '../../services/ehr-item-sync.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {CurrencyPipe} from '@angular/common';
import {Offer} from '../../models/offer.model';
import {EhrInternalApiService} from '../../../services/ehr-internal-api.service';
import {EhrOfferSearchComponent} from '../ehr-offer-search/ehr-offer-search.component';
import {NotificationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {OfferSummary} from '../../models/offer-summary.model';

@Component({
  selector: 'lc-ehr-item-sync-details',
  templateUrl: './ehr-item-sync-details.component.html',
  styleUrls: []
})
export class EhrItemSyncDetailsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public unitPriceFormatted: string = '';

  constructor(private currencyPipe: CurrencyPipe,
              private ehrInternalApiService: EhrInternalApiService,
              public ehrItemSyncService: EhrItemSyncService,
              private ehrOfferSearchComponent: EhrOfferSearchComponent,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.unitPriceFormatted = this.currencyPipe.transform(this.ehrItemSyncService.selectedOffer.price) + ' ' + this.ehrItemSyncService.selectedOffer.packageUnitDescription;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goBack() {
    this.navigationService.back();
  }

  public itemEnabledChanged(offer: Offer) {
    this.ehrItemSyncService.setOfferEhrEnabled(offer.id, offer.isEhrCatalogItem)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        const item: OfferSummary = this.ehrItemSyncService.offerSearchResults[this.ehrItemSyncService.selectedRowId];
        item.isEhrCatalogItem = result.isEhrCatalogItem;
        item.ehrEnabledString = (result.isEhrCatalogItem) ? 'Enabled' : 'Disabled';
        this.ehrItemSyncService.refreshRelatedItems(item);
        this.notificationService.successMsg('Item updated');
      });
  }
}
