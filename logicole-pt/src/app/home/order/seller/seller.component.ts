import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {SellerService} from './services/seller.service';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {Profile} from '@lc-app-models';
import {Seller} from '@lc-seller-models';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {finalize, takeUntil} from 'rxjs/operators';
import {SidePanelService} from '../../../services/side-panel.service';
import {UtilService} from '../../../services/util.service';

@Component({
  selector: 'app-seller',
  templateUrl: 'seller.component.html'
})
export class SellerComponent implements OnInit, OnDestroy {

  public showSellerPanel: boolean = true;
  public isMySellerAccountsLoading: boolean = false;
  public collapseMyAccountsIsOpen: boolean = true;

  public user: Profile;
  public sellers: Array<Seller> = [];
  public sellerIndicator: boolean = true;

  @ViewChild('supplierListComponentWrapper', {static: true})
  public supplierListWrapperComponent: LcDataWrapperComponent;
  public supplierListWrapperSettings: LcDataWrapperSettings = {
    id: 'supplierListComponentWrapper',
    title: 'Suppliers',
    titleIcon: 'fas fa-store',
    dataFields: [
      {label: 'Name', name: 'sellerName', sortable: true, filterable: true, exportable: true},
      {label: 'Type', name: 'sellerTypeRef.sellerTypeDescription', sortable: true, filterable: true, exportable: true},
      {label: 'Attributes', name: 'sellerQualifiers', sortable: true, filterable: true, exportable: true},
    ],
    exportSettings: {
      columns: [
        {
          header: 'Name',
          fieldName: 'sellerName'
        },
        {
          header: 'Type',
          fieldName: 'sellerTypeRef.sellerTypeDescription'
        },
        {
          header: 'Attributes',
          fieldName: 'sellerQualifiers'
        }
      ],
      generateHeaders: true,
      fileName: 'Suppliers',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  public sellerListPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public sellerService: SellerService,
              private loginService: LoginService,
              private notificationService: NotificationService,
              public sidePanelService: SidePanelService,
              private stateNavigationService: StateNavigationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.loadSuppliersForCurrentUser();
    this.showSellerPanel = true;
    this.collapseMyAccountsIsOpen = true;
    this.subscribeToRefresh();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public createSeller() {
    this.sellerService.createSeller();
    this.stateNavigationService.navigateTo(RouteConstants.ORDER_SELLER_DETAILS);
  }

  public loadSuppliersForCurrentUser() {
    this.isMySellerAccountsLoading = true;
    this.sellers = [];
    this.sellerService.getSellerList(this.sellerIndicator)
      .pipe(finalize(() => {
          this.isMySellerAccountsLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe((result) => {
          this.isMySellerAccountsLoading = false;
          this.sellers = result;
          this.sellers.forEach(seller => seller.sellerQualifiers = this.getQualifiers(seller));
          if (this.supplierListWrapperComponent) {
            this.supplierListWrapperComponent.populateDataList(this.sellers);
          }
        }
      );
  }

  public pickSeller(seller: Seller) {
    this.sellerService.resetStates();
    this.sellerService.getSellerById(seller.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
          this.sellerService.currentSeller = result;
          if (!this.sellerService.currentSeller.isExternal) {
            this.loadBuyerAccounts();
          }
          if (seller.isExternal) {
            this.stateNavigationService.navigateTo(RouteConstants.ORDER_SELLER_DETAILS);
          } else {
            this.sellerService.getSellerForOrganizationIdentifier()
              .pipe(finalize(() => {
                }),
                takeUntil(this.destroy$))
              .subscribe((result) => {
                  const foundSeller: Seller = result;
                  if (foundSeller.id === seller.id) {
                    this.stateNavigationService.navigateToStateWithDataParameters(RouteConstants.ORGANIZATION_DETAILS_SUPPLIER_MANAGEMENT, {'defaultTab': 'defaultSupplier'});
                  } else {
                    this.stateNavigationService.navigateTo(RouteConstants.ORDER_SELLER_DETAILS);
                  }
                }
              );
          }
        }
      );
  }

  private loadBuyerAccounts() {
    this.sellerService.isAssociatedBuyerAccountsLoading = true;
    this.sellerService.associatedBuyerSellerAccounts = [];
    this.sellerService.getBuyerSellerAccountListBySellerId()
      .pipe(finalize(() => {
          this.sellerService.isAssociatedBuyerAccountsLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe((result) => {
          this.sellerService.loadBuyerAccounts(result);
        });
  }

  public sellersDataDisplayUpdated(data: any): void {
    this.sellers = data.length ? data : [];
  }

  private subscribeToRefresh() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.sellerService.sellerData$,
      this.loadSuppliersForCurrentUser.bind(this));
  }

  public getQualifiers(seller: Seller): string {
    let qualifiers: string = '';
    const separator: string = ' ' + '-' + ' ';
    if (seller) {
      if (seller.isPurchaseCardEligible) {
        qualifiers += 'Accepts Purchase Card' + separator;
      }
      if (seller.isWomanOwnedSmallBusiness) {
        qualifiers += 'Woman-Owned Small Business (WOSB)' + separator;
      }
      if (seller.isSmallDisadvantagedBusiness) {
        qualifiers += 'Small Disadvantaged Business (SDB)' + separator;
      }
      if (seller.isVeteranOwnedSmallBusiness) {
        qualifiers += 'Veteran-Owned Small Business (VOSB)' + separator;
      }
      if (seller.isServiceDisabledVeteranOwnedSmallBusiness) {
        qualifiers += 'Service-Disabled Veteran-Owned Small Business (SDVOSB)' + separator;
      }
      if (seller.isHubzoneSmallBusiness) {
        qualifiers += 'HubZONE Small Business (HZSB)' + separator;
      }
      if (seller.isEconomicallyDisadvantagedWomanOwnedSmallBusiness) {
        qualifiers += 'Economically Disadvantaged Woman-Owned Small Business (EDWOSB)' + separator;
      }
      if (seller.isSmallBusiness) {
        qualifiers += 'Small Business (SB)' + separator;
      }
      if (seller.isDebarred) {
        qualifiers += 'Is Debarred';
      }
      if (qualifiers.endsWith(separator)) {
        qualifiers = qualifiers.slice(0, -3);
      }
      return qualifiers;
    }
  }
}
