import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {Subject, Subscription} from 'rxjs';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';
import {EnterpriseSourcingService} from '../../services/enterprise-sourcing.service';
import {FundingCategory} from '../../../../finance/models/funding-category.model';
import {CommodityCodeRef} from '../../../models/commodity-code-ref.model';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {EnterpriseSourcingSearchComponent} from '../../enterprise-sourcing-search.component';
import { CatalogLookupService } from 'app/home/order/catalog/catalog-search/services/catalog-lookup.service';

@Component({
  selector: 'lc-add-to-customer-catalog',
  templateUrl: './add-to-customer-catalog.component.html'
})
export class AddToCustomerCatalogComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public documentTypes: string[] = [];
  public maxFileSize: number;
  public loadingCommodityTypes: boolean = false;
  public selectedCommodityCodeRef: CommodityCodeRef = new CommodityCodeRef();
  public commodityCodeRefList: Array<CommodityCodeRef> = new Array<CommodityCodeRef>();
  public fundingCategoryList: Array<FundingCategory> = new Array<FundingCategory>();
  public commodityTypeList: Array <string> = [];

  constructor(public itemSourcingService: EnterpriseSourcingService, public navService: StateNavigationService,
              private logger: LoggerService, private notificationService: NotificationService,
              private permissionService: PermissionService, private catalogLookupService: CatalogLookupService,
              private utilService: UtilService, private  itemSourcingSearch: EnterpriseSourcingSearchComponent) {
  }

  public ngOnInit(): void {
    this.itemSourcingService.createCustomerCatalog();
    this.getFundingCategories();
    this.subscribeToRefreshComponents();
  }

  private load(): void {
  }

  private subscribeToRefreshComponents(): void {
    this.logger.info('subscribeTOReloadComponents()');
    this.utilService.subscribeToRefresh(this.destroy$,
      this.itemSourcingService.refreshComponents$,
      this.load.bind(this));
  }

  public getFundingCategories() {
    this.loadingCommodityTypes = true;

    this.catalogLookupService.getFundingCategories().pipe
    (finalize(() => {
        this.loadingCommodityTypes = false;
      }),
      takeUntil(this.destroy$))
      .subscribe((result) => {
        this.fundingCategoryList = this.utilService.sortByName(result, 'name');
    });
  }

  public pickCommodityType(fundingCategory: FundingCategory, i) {
    this.selectedCommodityCodeRef = this.catalogLookupService.setCommodityCode(fundingCategory);
    this.itemSourcingService.selectedCatalogRecords[i].commodityCodeRef = this.selectedCommodityCodeRef;
  }

  public sendNewCustomerCatalog(): void {
    this.itemSourcingService.sendEntireCustomerCatalog();
    this.itemSourcingService.clearState();
    this.itemSourcingSearch.headerButtonClicked('hideAdvancedOptions');
    this.navService.back();
  }

  public cancelNewCustomerCatalog(): void {
    this.itemSourcingService.clearState();
    this.navService.back();
  }

  public onBack(): void {
    this.itemSourcingService.clearState();
    this.navService.back();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
