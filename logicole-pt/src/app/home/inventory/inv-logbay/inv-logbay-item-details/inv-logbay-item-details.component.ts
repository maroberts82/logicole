import {Component, OnInit} from '@angular/core';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {StateService} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {LoggerService, NotificationService} from '@lc-services/*';
import {InvExcessService} from '../../services/inv-excess.service';
import {InvExcess} from '../../models/inv-excess.model';
import {InventorySystem} from '../../models/inv-system.model';
import { takeUntil } from 'rxjs/operators';
import { Subject } from 'rxjs';
import {LocationService} from '../../services/location.service';

@Component({
  selector: 'lc-inv-logbay-item-details',
  templateUrl: './inv-logbay-item-details.component.html',
  styles: []
})
export class InvLogbayItemDetailsComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public inventoryOwners: InventorySystem[] = [];
  public searchingForInventoryOwners: boolean = false;
  public selectedInventoryOwner: InventorySystem = new InventorySystem();

  public gettingAvailableItemsAssociatedOffer: boolean = false;

  public requestingItem: boolean = false;

  public retrievingProductInfo: boolean = false;
  public isProductInfoDisplayed: boolean = false;
  public displayProductInfoButtonText: string = 'Display Product Information';

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private stateService: StateService,
              private notificationService: NotificationService,
              public invExcessService: InvExcessService,
              public locationService: LocationService) {
  }

  public ngOnInit() {
    // initialize
    this.invExcessService.desiredQuantityOfAvailableItem = 0;
    this.getOwners();
  }

  private getOwners() {
    this.searchingForInventoryOwners = true;
    this.locationService.getInventorySystems()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result: Array<InventorySystem>) => {
      this.searchingForInventoryOwners = false;
      this.inventoryOwners = result;
      this.selectedInventoryOwner = this.inventoryOwners[0];
    }, error => {
      this.logger.error(`getOwners() - error = ${error}`);
      this.notificationService.errorMsg('Error fetching the Inventory Owners');
      this.searchingForInventoryOwners = false;
    });
  }

  public compareInventoryOwnersById(o1: InventorySystem, o2: InventorySystem) {
    return o1 && o2 ? o1.id === o2.id : o1 === o2;
  }

  public productLinkOptionsClicked(data: any) {
    this.logger.debug(`productLinkOptionsClicked() - data = ${JSON.stringify(data)}`);
  }

  public requestItem() {
    // this.logger.debug(`requestItem() - this.invExcessService.selectedAvailableItem = ${JSON.stringify(this.invExcessService.selectedAvailableItem)}`);
    // this.logger.debug(`requestItem() - this.invExcessService.desiredQuantityOfAvailableItem = ${JSON.stringify(this.invExcessService.desiredQuantityOfAvailableItem)}`);

    this.logger.debug(`requestItem() - this.selectedInventoryOwner = ${JSON.stringify(this.selectedInventoryOwner)}`);

    const excessItemRequested = new InvExcess(this.invExcessService.selectedEnterpriseExcessItem);
    this.logger.debug(`requestItem() - excessItemRequested = ${JSON.stringify(excessItemRequested)}`);
    this.invExcessService.requestExcess(this.invExcessService.desiredQuantityOfAvailableItem, this.selectedInventoryOwner.nodeRef.id, excessItemRequested).then(result => {
      if (result) {
        const message = this.invExcessService.desiredQuantityOfAvailableItem + ' item(s) requested from Enterprise Excess Management';
        this.notificationService.successMsg(message);

        // refresh LogBay Search results and navigate back to the LogBay Search view
        this.invExcessService.doLogbaySearch().then(result => {
          this.goBack();
        }, error => {
          this.logger.error(`doLogbaySearch() - error = ${error}`);
          this.notificationService.errorMsg('Error refreshing Enterprise Excess Management Search results');
        });
      } else {
        this.logger.error(`requestExcess() - error`);
        this.notificationService.errorMsg('There was a problem requesting Excess From Enterprise Excess Management.');
      }
    }, error => {
      this.logger.error(`requestExcess() - error = ${error}`);
      this.notificationService.errorMsg('There was a problem requesting Excess From Enterprise Excess Management');
    });
  }

  public retrieveAvailableItemsAssociatedOffers() {
    this.gettingAvailableItemsAssociatedOffer = true;
    const orgId = 'W33DME';
    const enterpriseProductId = '00707387007355';
    this.invExcessService.getOffersByEnterpriseProductIdentifier(orgId, enterpriseProductId).then(result => {
      // this.logger.debug(`retrieveAvailableItemsAssociatedOffer() - result = ${result}`);
      this.gettingAvailableItemsAssociatedOffer = false;
    }, error => {
      // this.logger.error(`retrieveAvailableItemsAssociatedOffer() - error = ${error}`);
      this.gettingAvailableItemsAssociatedOffer = false;
    });
  }

  public retrieveProductInfo() {
    this.logger.debug(`retrieveProductInfo()`);
    this.isProductInfoDisplayed = !this.isProductInfoDisplayed;
    if (this.isProductInfoDisplayed) {
      this.displayProductInfoButtonText = 'Hide Product Information';
    } else {
      this.displayProductInfoButtonText = 'Display Product Information';
    }
  }

  public goBack(): void {
    if (this.stateService.includes(RouteConstants.INVENTORY_ENTERPRISE_EXCESS_MANAGEMENT.name)) {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_ENTERPRISE_EXCESS_MANAGEMENT);
    } else {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_ENTERPRISE_EXCESS_SEARCH);
    }
  }
}
