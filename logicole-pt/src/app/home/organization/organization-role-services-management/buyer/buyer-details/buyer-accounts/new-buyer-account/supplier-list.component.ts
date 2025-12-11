import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {BuyerAccountService} from '../services/buyer-account.service';
import {BuyerService} from '../../../services/buyer.service';
import {ArraySortPipePipe} from '../../../../../../../pipes/array-sort-pipe.pipe';
import {Seller} from '@lc-seller-models';
import {BuyerSellerAccountSaveAttemptResponse} from '../../../../../../order/models/buyer-seller-account-save-attempt-response';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {SellerApiService} from '../../../../../../order/seller/services/seller-api.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {BuyerApiService} from '../../../services/buyer-api.service';
import {SellerLocation} from '../../../../../../fulfillment/models/seller-location.model';

@Component({
  selector: 'buyer-supplier-list',
  templateUrl: 'supplier-list.component.html',
})
export class SupplierListComponent implements OnInit, OnDestroy {

  public loadingSellers: boolean = false;
  public sellers: Array<Seller> = [];
  public displaySellers: Array<Seller> = [];
  public selectedSeller: Seller;
  public locationOptions: SellerLocation[];
  public showLocationSelection: boolean = false;

  @ViewChild('supplierListComponentWrapper')
  public supplierListWrapperComponent: LcDataWrapperComponent;
  public supplierListWrapperSettings: LcDataWrapperSettings = {
    id: 'supplierListComponentWrapper',
    title: 'Choose a Supplier',
    titleIcon: 'fas fa-store',
    dataFields: [
      {label: 'Name', name: 'sellerName', sortable: true, filterable: true, exportable: true},
      {label: 'Type', name: 'sellerTypeRef.sellerTypeDescription', sortable: true, filterable: true, exportable: true},
    ],
    exportSettings: {
      columns: [
        {
          header: 'Name',
          fieldName: 'seller.sellerName'
        },
        {
          header: 'Type',
          fieldName: 'sellerTypeDescription'
        }
      ],
      generateHeaders: true,
      fileName: 'Suppliers',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    sortSettings: {defaultSortField: 'sellerName'},
    showRefresh: true
  };

  public sellerListPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private stateNavigationService: StateNavigationService,
              public buyerAccountService: BuyerAccountService,
              private buyerService: BuyerService,
              private buyerApiService: BuyerApiService,
              private notificationService: NotificationService,
              private sellerApiService: SellerApiService,
              public orderBy: ArraySortPipePipe) {
    this.showLocationSelection = false;
  }

  public ngOnInit() {
    this.getSellers();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public pickSeller(seller: Seller) {
    this.buyerAccountService.currentBuyerSellerAccount.sellerId = seller.id;
    this.buyerAccountService.currentBuyerSellerAccount.sellerType = seller.sellerTypeRef.sellerType;
    // check the seller chosen: if it a Prime Vendor, then check to see if there is a contract for it, before allowing creation of a new account
    this.buyerApiService.checkOkToSaveBuyerSellerAccount(this.buyerAccountService.currentBuyerSellerAccount)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.buyerAccountService.sellerName = result.sellerDetails.sellerName;
        const results: BuyerSellerAccountSaveAttemptResponse = result;
        if (results.okToSave) {
          if (results.customerContract !== null) {
            this.buyerAccountService.currentBuyerSellerAccount.customerContract = results.customerContract;
          }
          if (results.sellerDetails.sellerTypeOrderConfiguration){
            this.buyerAccountService.currentBuyerSellerAccount.sellerTypeOrderConfiguration = results.sellerDetails.sellerTypeOrderConfiguration;
          }
          if (results.sellerDetails.locations.length > 1) {
            this.showLocationSelection = true;
            this.locationOptions = results.sellerDetails.locations;
          } else if (results.sellerDetails.locations.length === 1) {
            this.pickLocation(results.sellerDetails.locations[0]);
          } else {
            this.stateNavigationService.navigateTo(RouteConstants.ORGANIZATION_SERVICES_CUSTOMER_NEW_SUPPLIER_ACCOUNT);
          }
        }
      });
  }

  public pickLocation(location: SellerLocation) {
    this.buyerAccountService.currentBuyerSellerAccount.locationId = location.id;
    this.stateNavigationService.navigateTo(RouteConstants.ORGANIZATION_SERVICES_CUSTOMER_NEW_SUPPLIER_ACCOUNT);
  }

  public goBack(): void {
    this.buyerAccountService.selectCustomer(this.buyerAccountService.associatedBuyerSellerAccounts[0]);
    this.stateNavigationService.navigateTo(RouteConstants.ORGANIZATION_SERVICES_CUSTOMER_SUPPLIER_ACCOUNTS);
  }

  public getSellers() {
    this.loadingSellers = true;
    const {buyerId} = this.buyerAccountService.currentBuyerSellerAccount;
    this.sellers = [];

    this.sellerApiService.getSellersForNewAccount(this.buyerService.currentBuyer.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
      this.loadingSellers = false;
      this.sellers = result;
      if (this.supplierListWrapperComponent) {
        this.supplierListWrapperComponent.populateDataList(this.sellers);
      }
    });
  }

  public allDataUpdated(data: Seller[]): void {
    this.sellers = data || [];
  }

  public sellersDataDisplayUpdated(data: any): void {
    this.displaySellers = data.length ? data : [];
  }

  public trackByLocationId(index: number, location: SellerLocation) {
    return location.id;
  }
}
