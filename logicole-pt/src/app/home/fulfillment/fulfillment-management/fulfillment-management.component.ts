import {Component, OnInit, Output, ViewChild} from '@angular/core';
import {OrderFulfillmentComponent} from '../order-fulfillment/order-fulfillment.component';
import {StagedItemsComponent} from '../staged-items/staged-items.component';
import {PicklistManagementComponent} from '../picklist-management/picklist-management.component';
import {ReprintPicklistComponent} from '../reprint-picklist/reprint-picklist.component';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {OrderFulfillmentService} from '../order-fulfillment/services/order-fulfillment.service';
import {Transition} from '@uirouter/core';
import {GeneratedDeliveryListComponent} from '../deliverylist-management/generated-delivery-list/generated-delivery-list.component';
import {PrintDeliveryListComponent} from '../deliverylist-management/print-delivery-list/print-delivery-list.component';
import {UtilService} from '../../../services/util.service';

@Component({
  selector: 'lc-fulfillment-management',
  templateUrl: './fulfillment-management.component.html'
})
export class FulfillmentManagementComponent implements OnInit {

  @ViewChild('orderFulfillmentComponent', {static: true}) public orderFulfillmentComponent: OrderFulfillmentComponent;
  @ViewChild('stagedItemsComponent', {static: true}) public stagedItemsComponent: StagedItemsComponent;
  @ViewChild('picklistManagementComponent', {static: true}) public picklistManagementComponent: PicklistManagementComponent;
  @ViewChild('reprintPicklistComponent', {static: true}) public reprintPicklistComponent: ReprintPicklistComponent;
  @ViewChild('generatedDeliveryListComponent', {static: true}) public deliverylistManagementComponent: GeneratedDeliveryListComponent;
  @ViewChild('printDeliveryListComponent', {static: true}) public printDeliveryListComponent: PrintDeliveryListComponent;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public activeTab: string;
  private hasOrderFulfillmentData: boolean = false;
  private hasStagedItemsData: boolean = false;
  private hasPicklistData: boolean = false;
  private hasReprintData: boolean = false;
  private hasDeliveryListData: boolean = false;
  private isReturnedFromPrintPreview: boolean = false;


  constructor(private orderFulfillmentService: OrderFulfillmentService,
              private utilService: UtilService,
              private transition: Transition) {
  }

  public ngOnInit() {
    this.activeTab = 'orderFulfillmentTab';
    // This is for fulfilling backordered dueouts (linked to customer dueins) which can be
    // filled as there is enough on hand qty.
    this.processBackOrderRelease();

    const paramsFromPrintPreview = this.transition.params();
    if (paramsFromPrintPreview?.fulfillmentManagementActiveTab) {
      this.isReturnedFromPrintPreview = true;
      this.onGotoTab(paramsFromPrintPreview.fulfillmentManagementActiveTab);
    }
  }

  public onRefreshRequired(component: string) {
    if (component === 'stagedItemsComponent') {
      this.stagedItemsComponent.loadInventoryOwners();
    } else if (component === 'picklistManagementComponent') {
      this.picklistManagementComponent.loadInventoryOwner();
    } else if (component === 'orderFulfillmentComponent') {
      this.orderFulfillmentComponent.loadInventoryOwners();
    } else if (component === 'reprintPicklistComponent') {
      this.reprintPicklistComponent.loadData();
    } else if (component === 'printDeliveryListComponent') {
      this.printDeliveryListComponent.loadInventoryOwners();
    }
  }

  public onGotoTab(event: string) {
    if (event === 'picklistManagementComponent') {
      this.activeTab = 'picklistTab';
    } else if (event === 'stagedItemsComponent') {
      this.activeTab = 'stagedItemTab';
    } else if (event === 'orderFulfillmentComponent') {
      this.activeTab = 'orderFulfillmentTab';
    } else if (event === 'reprintPicklistComponent') {
      this.activeTab = 'reprintPicklistTab';
    } else if (event === 'printDeliveryListComponent') {
      this.activeTab = 'printDeliveryListTab';
    }
  }

  private updateDataStatus(hasData: boolean, sender: string): boolean {
    let updated = false;
      if (sender === 'orderFulfillmentComponent') {
        updated = this.hasOrderFulfillmentData !== hasData;
        this.hasOrderFulfillmentData = hasData;
      } else if (sender === 'stagedItemsComponent') {
        updated = this.hasStagedItemsData !== hasData;
        this.hasStagedItemsData = hasData;
      } else if (sender === 'picklistManagementComponent') {
        updated = this.hasPicklistData !== hasData;
        this.hasPicklistData = hasData;
      } else if (sender === 'reprintPicklistComponent') {
        updated = this.hasReprintData !== hasData;
        this.hasReprintData = hasData;
      } else if (sender === 'printDeliveryListComponent') {
        updated = this.hasDeliveryListData !== hasData;
        this.hasDeliveryListData = hasData;
      }
      return updated;
  }

  private showTabWith() {
    if (this.hasOrderFulfillmentData) {
      this.activeTab = 'orderFulfillmentTab';
    } else if (this.hasStagedItemsData) {
      this.activeTab = 'stagedItemTab';
    } else if (this.hasPicklistData) {
      this.activeTab = 'picklistTab';
    } else if (this.hasReprintData) {
      this.activeTab = 'reprintPicklistTab';
    } else if (this.hasDeliveryListData) {
      this.activeTab = 'printDeliveryListTab';
    } else {
      this.activeTab = 'orderFulfillmentTab';
    }
  }

  private showNextTabWhenEmpty(sender: string) {
    if (!this.hasOrderFulfillmentData && sender === 'orderFulfillmentComponent') {
      this.activeTab = 'stagedItemTab';
    } else if (!this.hasStagedItemsData && sender === 'stagedItemsComponent') {
      this.activeTab = 'picklistTab';
    } else if (!this.hasPicklistData && sender === 'picklistManagementComponent') {
      this.activeTab = 'reprintPicklistTab';
    } else if (!this.hasReprintData && sender === 'reprintPicklistComponent') {
      // this.activeTab = this.hasOrderFulfillmentData ? 'orderFulfillmentTab' : 'stagedItemTab';
      this.activeTab = this.hasOrderFulfillmentData ? 'orderFulfillmentTab' : this.hasStagedItemsData ? 'stagedItemTab' : 'orderFulfillmentTab';
    } else if (!this.hasDeliveryListData && sender === 'printDeliveryListComponent') {
      this.activeTab = 'printDeliveryListTab';
    }
  }

  private processBackOrderRelease() {
    this.orderFulfillmentService.processBackOrderRelease()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          }
        )
      )
      .subscribe((result: boolean) => {
        if (result) {
          this.stagedItemsComponent.loadInventoryOwners();
          this.picklistManagementComponent.loadInventoryOwner();
        }
      });
  }
}
