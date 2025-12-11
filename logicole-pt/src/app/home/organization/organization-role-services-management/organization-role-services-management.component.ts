import {Component, OnDestroy, OnInit} from '@angular/core';
import {Subject} from 'rxjs';
import {BuyerService} from './buyer/services/buyer.service';
import {SellerService} from '../../order/seller/services/seller.service';
import {InventoryService} from '../../inventory/services/inventory.service';
import {InventoryApiService} from '../../inventory/services/inventory-api.service';
import {LocationService} from '../../inventory/services/location.service';
import {LocationApiService} from '../../inventory/services/location-api.service';
import {LoginService, MainNavService, StateNavigationService} from '@lc-services/*';
import {Transition} from '@uirouter/core';
import {BreadcrumbService} from '../../../services/breadcrumb.service';
import {RouteConstants, RouteInfo} from '@lc-constants/*';
import {finalize, takeUntil} from 'rxjs/operators';
import {Buyer} from '@lc-buyer-models';
import {InventorySystem} from '../../inventory/models/inv-system.model';
import {UtilService} from '../../../services/util.service';
import {OrganizationService} from '../services/organization.service';

@Component({
  selector: 'organization-role-services-management',
  templateUrl: './organization-role-services-management.component.html',
  styles: []
})
export class OrganizationRoleServicesManagementComponent implements OnInit, OnDestroy {


  public isCustomerDetailsTabActive: boolean = true;
  public isSupplierDetailsTabActive: boolean = false;
  public isMarketDetailsTabActive: boolean = false;
  public isMiscellaneousDetailsTabActive: boolean = false;

  public associatedCustomerLoading: boolean = false;
  public associatedCustomerFound: boolean = false;

  public associatedSupplierLoading: boolean = false;
  public associatedSupplierFound: boolean = false;

  public associatedInventorySystemLoading: boolean = false;
  public associatedInventorySystemFound: boolean = false;

  public associatedMarketDetailsLoading: boolean = false;
  public associatedMarketDetailsFound: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private buyerService: BuyerService,
              private sellerService: SellerService,
              private inventoryService: InventoryService,
              private inventoryApiService: InventoryApiService,
              private locationService: LocationService,
              private locationApiService: LocationApiService,
              private loginService: LoginService,
              private transition: Transition,
              private breadcrumbService: BreadcrumbService,
              private mainNavService: MainNavService,
              private utilService: UtilService,
              private organizationService: OrganizationService,
              private navigationService: StateNavigationService) { }

  public ngOnInit() {
    this.getCustomer();
    this.getSeller();
    this.getInventorySystem();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public switchTab(tab: string) {
    if (tab === 'Customer') {
      this.setCustomerTabActive();
    } else if (tab === 'Supplier') {
      this.setSupplierTabActive();
    } else if (tab === 'Miscellaneous') {
      this.setInventoryTabActive();
    } else if (tab === 'market-details') {
      this.setMarketTabActive();
    }

  }

  private setCustomerTabActive() {
    this.isCustomerDetailsTabActive = true;
    this.isSupplierDetailsTabActive = false;
    this.isMarketDetailsTabActive = false;
    this.isMiscellaneousDetailsTabActive = false;
  }

  private setSupplierTabActive() {
    this.isCustomerDetailsTabActive = false;
    this.isSupplierDetailsTabActive = true;
    this.isMarketDetailsTabActive = false;
    this.isMiscellaneousDetailsTabActive = false;
  }

  private setInventoryTabActive() {
    this.isCustomerDetailsTabActive = false;
    this.isSupplierDetailsTabActive = false;
    this.isMarketDetailsTabActive = false;
    this.isMiscellaneousDetailsTabActive = true;
  }

  private setMarketTabActive() {
    this.isCustomerDetailsTabActive = false;
    this.isSupplierDetailsTabActive = false;
    this.isMarketDetailsTabActive = true;
    this.isMiscellaneousDetailsTabActive = false;
  }

  public scrollToTop() {
    window.scrollTo(0, 0);
  }

  public getCustomer() {
    this.associatedCustomerLoading = true;
    this.buyerService.resetStates();
    this.buyerService.getBuyerForOrganization(this.organizationService.selectedOrganization.id)
      .pipe(finalize(() => {
        this.associatedCustomerLoading = false;
      }), takeUntil(this.destroy$)).subscribe((result) => {
      const buyer: Buyer = result;
      if (buyer) {
        this.buyerService.currentBuyer = new Buyer(buyer);
        this.associatedCustomerFound = true;
      } else {
        this.associatedCustomerFound = false;
      }
    });
  }

  // copied from seller.component.ts
  public getSeller() {
    this.associatedSupplierLoading = true;
    this.sellerService.resetStates();
    this.sellerService.getSellerForOrganizationIdentifier(this.organizationService.selectedOrganization.id)
      .pipe(finalize(() => {
          this.associatedSupplierLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe((result) => {
          this.sellerService.currentSeller = result;
          if (this.sellerService.currentSeller && this.sellerService.currentSeller.id) {
            if (!this.sellerService.currentSeller.isExternal) {
              this.loadBuyerAccounts();
            }
            this.associatedSupplierFound = true;
          } else {
            this.associatedSupplierFound = false;
          }
        }
      );
  }

  // copied from seller.component.ts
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

  // copied from inv-owners.component.ts
  public getInventorySystem(): void {
    this.associatedInventorySystemLoading = true;
    this.locationService.getInventorySystemByNodeId(this.organizationService.selectedOrganization.id)
      .pipe(
        finalize(() => {
          this.associatedInventorySystemLoading = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        if (result) {
          this.locationService.setSelectedSystem(new InventorySystem(result));
          this.associatedInventorySystemFound = true;
        } else {
          this.associatedInventorySystemFound = false;
        }
      });
  }

  public goBack(): void {
    this.navigationService.navigateTo(RouteConstants.ORGANIZATION_MANAGEMENT);
  }

  public addBuyer(): void {
    this.buyerService.currentBuyer = new Buyer();
    this.navigationService.navigateTo(RouteConstants.ORGANIZATION_SERVICES_CUSTOMER_NEW_CUSTOMER);
  }
}
