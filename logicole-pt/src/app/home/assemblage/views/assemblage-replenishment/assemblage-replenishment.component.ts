import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {Assemblage} from '../../models/assemblage.model';
import {Subject} from 'rxjs';
import {CatalogComponent} from '../../../order/catalog/catalog-search/catalog.component';
import {NotificationService} from '@lc-services/*';
import {takeUntil} from 'rxjs/operators';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {CurrencyPipe} from '@angular/common';
import {CatalogSearchService} from '../../../order/catalog/catalog-search/services/catalog-search.service';

@Component({
  selector: 'lc-assemblage-replenishment',
  templateUrl: './assemblage-replenishment.component.html'
})
export class AssemblageReplenishmentComponent implements OnInit, OnDestroy, OnChanges {
  @Input() public assemblage: Assemblage;
  public application: string = 'AM';
  public includeShortages: boolean = false;
  public showExpiredItems: boolean = false;
  public showDeferredItems: boolean = false;
  public showCriticalItems: boolean = false;
  public showDatedOnlyItems: boolean = false;
  public showUserDefinedItems: boolean = false;
  public percentage: boolean = true;
  public dollarAmount: boolean = false;
  public nonCritical: number = 0;
  public critical: number = 0;
  public targetAmount: number = 0;
  public expirationDateStart: Date;
  public expirationDateEnd: Date;
  public advancedSearch: boolean = true;
  public expirationDateDays: string = '';
  public expirationDateDaysOptions = ['30', '60', '90', '120'];
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public error: boolean = false;
  public updating:boolean = false;

  @ViewChild(CatalogComponent)
  public catalogComponent: CatalogComponent;

  constructor(private notificationService: NotificationService,
              private assemblageApiService: AssemblageApiService,
              public catalogSearchService: CatalogSearchService,
              private currencyPipe: CurrencyPipe) {
  }

  public ngOnInit(): void {
  }

  public ngOnChanges(changes: SimpleChanges) {
    if(this.showExpiredItems) {
      this.searchByExpirationDate();
    } else if(this.catalogComponent && !this.error && !this.updating) {
      this.catalogComponent.getCatalogItemsForAssemblage(this.showDeferredItems, this.showCriticalItems, this.showDatedOnlyItems, this.critical, this.nonCritical, this.targetAmount);
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public searchByExpirationDate() {
    this.catalogComponent.getCatalogItemsByExpirationDateForAssemblage(this.expirationDateStart, this.expirationDateEnd, this.expirationDateDays, this.includeShortages);
  }

  public updateOrderQuantitiesByUserDefinedItems() {
    this.updating = true;
    if (this.isValid()) {
      if (this.assemblage && this.assemblage.financeData) {
        this.assemblageApiService.getMaxFundingAvailableBalance(
          this.assemblage.scope === 'LOG' && this.assemblage.financeData.direct && this.assemblage.financeData.sales ? this.assemblage.financeData.direct.id : "",
          this.assemblage.scope === 'LOG' && this.assemblage.financeData.direct && this.assemblage.financeData.sales ? this.assemblage.financeData.sales.id : "",
          this.assemblage.scope === 'Customer' && this.assemblage.financeData.expenseCenters ? this.assemblage.financeData?.expenseCenters[0]?.id : "")
          .pipe(takeUntil(this.destroy$))
          .subscribe(maxAvailableBalance => {
            if (this.dollarAmount) {
              if (this.targetAmount <= maxAvailableBalance) {
                this.error = false;
                this.catalogComponent.getCatalogItemsForAssemblage(this.showDeferredItems, this.showCriticalItems, this.showDatedOnlyItems, this.critical, this.nonCritical, this.targetAmount);
              } else {
                this.error = true;
                this.notificationService.errorMsg('Target Amount cannot be greater than the maximum Funds Available Balance of ' + this.currencyPipe.transform(maxAvailableBalance) + '.');
              }
            } else if (this.percentage) {
              this.assemblageApiService.getAssemblageReplenishmentItems(this.assemblage.id, false, false, false, this.critical, this.nonCritical, 0)
                .pipe(
                  takeUntil(this.destroy$))
                .subscribe(response => {
                    let totalCost = 0;
                    response.results.forEach(catalogPurchase => totalCost += (catalogPurchase.orderQuantity * catalogPurchase.catalog.price));
                    if (totalCost > maxAvailableBalance) {
                      this.error = true;
                      this.notificationService.errorMsg('Percentages entered cannot generate a total cost that is greater than the maximum Funds Available Balance of ' + this.currencyPipe.transform(maxAvailableBalance) + '.');
                    } else {
                      this.error = false;
                      this.catalogComponent.getCatalogItemsForAssemblage(this.showDeferredItems, this.showCriticalItems, this.showDatedOnlyItems, this.critical, this.nonCritical, this.targetAmount);
                    }
                  }
                );
            }
            this.updating = false;
          }, () => {
            this.notificationService.errorMsg('An error occurred while retrieving funding information.');
          });
      }
    }
  }

  private isValid() {
    let valid: boolean = true;
    if (this.percentage) {
      if (this.critical != 0 && (this.critical > 100 || this.critical < 1)) {
        this.notificationService.errorMsg('Critical amount must be between 1 and 100.');
        valid = false;
      }
      if (this.nonCritical != 0 && (this.nonCritical > 100 || this.nonCritical < 1)) {
        this.notificationService.errorMsg('Non-Critical amount must be between 1 and 100.');
        valid = false;
      }
      if (this.critical === 0 && this.nonCritical === 0) {
        this.notificationService.errorMsg('A Critical or Non-Critical percentage must be entered.');
        valid = false;
      }
    } else if (this.dollarAmount) {
      if (this.targetAmount === null || this.targetAmount < 0 || this.targetAmount > 9999999999999.99) {
        this.notificationService.errorMsg('Target Amount is required and must be greater than 0 and less than $9,999,999,999,999.99.');
        valid = false;
      }
    }
    return valid;
  }

  public expiredItemToggle(toggleOn: boolean) {
    if (toggleOn) {
      this.userDefinedSelection(true);
      this.showDeferredItems = false;
      this.showDatedOnlyItems = false;
      this.showCriticalItems = false;
      this.showUserDefinedItems = false;
      this.includeShortages = true;
    } else {
      this.catalogComponent.getCatalogItemsForAssemblage(this.showDeferredItems, this.showCriticalItems, this.showDatedOnlyItems, this.critical, this.nonCritical, this.targetAmount);
    }
  }

  public deferredItemToggle(toggleOn: boolean) {
    if (toggleOn) {
      this.userDefinedSelection(true);
      this.showExpiredItems = false;
      this.showDatedOnlyItems = false;
      this.showCriticalItems = false;
      this.showUserDefinedItems = false;
    }
    this.catalogComponent.getCatalogItemsForAssemblage(this.showDeferredItems, this.showCriticalItems, this.showDatedOnlyItems, this.critical, this.nonCritical, this.targetAmount);

  }

  public criticalItemToggle(toggleOn: boolean) {
    if (toggleOn) {
      this.userDefinedSelection(true);
      this.showDeferredItems = false;
      this.showDatedOnlyItems = false;
      this.showExpiredItems = false;
      this.showUserDefinedItems = false;
    }
    this.catalogComponent.getCatalogItemsForAssemblage(this.showDeferredItems, this.showCriticalItems, this.showDatedOnlyItems, this.critical, this.nonCritical, this.targetAmount);
  }

  public datedItemToggle(toggleOn: boolean) {
    if (toggleOn) {
      this.userDefinedSelection(true);
      this.showDeferredItems = false;
      this.showExpiredItems = false;
      this.showCriticalItems = false;
      this.showUserDefinedItems = false;
    }
    this.catalogComponent.getCatalogItemsForAssemblage(this.showDeferredItems, this.showCriticalItems, this.showDatedOnlyItems, this.critical, this.nonCritical, this.targetAmount);
  }

  public userDefinedItemToggle(toggleOn: boolean) {
    this.userDefinedSelection(true);
    if (toggleOn) {
      this.showDeferredItems = false;
      this.showDatedOnlyItems = false;
      this.showCriticalItems = false;
      this.showExpiredItems = false;
    } else {
      this.catalogComponent.getCatalogItemsForAssemblage(this.showDeferredItems, this.showCriticalItems, this.showDatedOnlyItems, this.critical, this.nonCritical, this.targetAmount);
    }
  }

  public userDefinedSelection(isPercent: boolean) {
      this.error = false;
      this.percentage = isPercent;
      this.dollarAmount = !isPercent;
      this.nonCritical = 0;
      this.critical = 0;
      this.targetAmount = 0;
  }

  public quantityChange(critical: boolean) {
    if (critical) {
      this.critical = this.critical === null ? 0 : this.critical;
      this.nonCritical = 0;
    } else {
      this.nonCritical = this.nonCritical === null ? 0 : this.nonCritical;
      this.critical = 100;
    }
  }
}
