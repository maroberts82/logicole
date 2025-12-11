import {Component, EventEmitter, OnInit, Output, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {FulfillmentRecord} from '../models/fulfillment-record.model';
import {OrderFulfillmentService} from './services/order-fulfillment.service';
import {InventorySystem} from '../../inventory/models/inv-system.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LocationService} from '../../inventory/services/location.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration, MessageBoxIcon} from '@lc-app-models';
import {NotificationService} from '../../../services/core';
import {DueOut} from '../models/dueout.model';

@Component({
  selector: 'lc-order-fulfillment',
  templateUrl: 'order-fulfillment.component.html',
  styleUrls: ['order-fulfillment.component.scss']
})
export class OrderFulfillmentComponent implements OnInit {

  private static PRIORITY_CODE: string = 'Priority Code';
  private static PRIORITY_CODE_FIELD: string = 'priorityCodeForViewSort';
  private static ITEM_ID: string = 'Item ID';
  private static ITEM_ID_FIELD: string = 'enterpriseProductIdentifier';
  private static ITEM_DESCRIPTION: string = 'Item Description';
  private static ITEM_DESCRIPTION_FIELD: string = 'productDescription';

  @Output() public refreshRequired = new EventEmitter<string>();
  @Output() public hasData = new EventEmitter<boolean>();
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public searchingForOwners: boolean = false;
  private componentName: string = 'Edit Fulfillment Component';
  public fulfillmentRecords: FulfillmentRecord[];
  public loadingRecords: boolean = false;
  public fieldToSearch: any;
  public searchText: string;
  public searchFields = [
    {field: '', label: 'All Fields'},
    {field: 'productDescription', label: 'Product'},
    {field: 'enterpriseProductIdentifier', label: 'Product Id'},
    {field: 'buyerRef.name', label: 'Customer'},
    {field: 'documentNumber', label: 'Document #'}];
  public defaultSortField = 'productDescription';
  public sortDirection = '';
  public sortOrder: string;

  public recordForRejection: FulfillmentRecord;
  public indexForRejection: number;
  @ViewChild(`messageBox`, {static: true})
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    icon: MessageBoxIcon.warningIcon
  };
  public noDataMessage = 'No Fulfillment request found';
  public allSelected: boolean = false;
  public pagingSelections: Array<number> = [5, 10, 25, 50, 100];
  public invalidEntry: boolean = false;

  public inPageViewRecords: FulfillmentRecord[] = [];
  @ViewChild('fulfillmentWrapper')
  public dataWrapper: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'orderFulfillmentWrapper',
    title: 'Manage Fulfillment',
    titleIcon: 'fas fa-layer-group',
    dataFields: [
      {label: OrderFulfillmentComponent.ITEM_DESCRIPTION, name: OrderFulfillmentComponent.ITEM_DESCRIPTION_FIELD, sortable: true, filterable: true},
      {label: OrderFulfillmentComponent.ITEM_ID, name: OrderFulfillmentComponent.ITEM_ID_FIELD, sortable: true, filterable: true},
      {label: OrderFulfillmentComponent.PRIORITY_CODE, name: OrderFulfillmentComponent.PRIORITY_CODE_FIELD, sortable: true, filterable: true}
    ],
    showRefresh: true,
    headerButtons: [{
      text: 'Process Selected Items',
      actionId: 'processSelected',
      icon: 'fa-check-square',
      tooltipSettings: {
        text: 'Click in order to stage all of the dueOut records which are selected below',
        placement: 'right',
        ariaLabel: 'Click in order to stage all of the dueOut records which are selected below'
      },
      isDisabled: false,
    }, {
      text: 'Reject Selected Items',
      actionId: 'processRejected',
      icon: 'fa-window-close',
      tooltipSettings: {
        text: 'Click in order to reject all of the dueOut records which are selected below',
        placement: 'right',
        ariaLabel: 'Click in order to reject all of the dueOut records which are selected below'
      },
      isDisabled: false,

    }],
    paginationSettings: {
      itemsPerPage: 20
    },
    showExport: true,

  };

  constructor(private logger: LoggerService,
              private fulfillmentService: OrderFulfillmentService,
              public locationService: LocationService,
              public notificationService: NotificationService) {
    this.logger.info('%s - Start', this.componentName);
  }

  public ngOnInit() {
    this.sortOrder = this.defaultSortField;
    this.fieldToSearch = this.searchFields[0].field;
    this.loadInventoryOwners();
  }

  public getIssuedTotal(dueOuts: DueOut[]) {
    return dueOuts.reduce((prev, curr) => prev + curr.userIssueQuantity, 0);
  }

  public getFulfillmentList() {
    this.loadingRecords = true;
    this.inPageViewRecords = [];
    this.fulfillmentRecords = [];
    this.fulfillmentService.getManualFulfillmentList(this.locationService.selectedInventorySystemId).then(result => {
      this.loadingRecords = false;
      this.hasData.emit(result && result.length > 0);
      if (result && result.length > 0) {
        this.fulfillmentRecords = result;
        this.dataWrapper.populateDataList(result);
        this.flattenBuyerGroupsForTheDataWrappersSortAndFilter(result);
      }
      this.refreshRequired.emit('stagedItemsComponent');
    });
  }

  private flattenBuyerGroupsForTheDataWrappersSortAndFilter(fulFillRecs: FulfillmentRecord[]): void {
    if (fulFillRecs?.length) {
      fulFillRecs.forEach(fr => {
        fr.priorityCodeForViewSort = fr.buyerGroups.map(bg => bg.priorityCodeRef.code + ' ' + bg.priorityCodeRef.description).join();
      })
    }
  }

  public loadInventoryOwners() {
    this.searchingForOwners = true;
    this.locationService.getInventorySystems()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result: Array<InventorySystem>) => {
          if (result.length > 0) {
            if (!this.locationService.selectedInventorySystemId ||
              !this.locationService.inventorySystems.some(s => s.id === this.locationService.selectedInventorySystemId)) {
              this.locationService.selectedInventorySystemId = this.locationService.inventorySystems[0].id;
            }
            this.getFulfillmentList();
          }
          this.searchingForOwners = false;
        },
        error => {
          this.searchingForOwners = false;
        });
  }

  public getRejectionConfirmationMessage(): string {
    return `Are you sure you want to reject the selected fulfillment request(s)?`;
  }

  public displayRejectionDialog() {
    const fulFillsForProcessing = this.getSelectedFulFillmentsForProcessing();
    if (!fulFillsForProcessing.length) {
      this.notificationService.warningMsg('Please select one or more order records to reject');
      return;
    } else {
      this.messageBox.showDialog();
    }
  }

  public confirmFulfillmentRejection(value) {
    if (value === 'Yes') {
      this.rejectSelectedRecords();
    } else {
      this.recordForRejection = new FulfillmentRecord();
      this.indexForRejection = 0;
    }
  }

  public onUserIssueChange(dueOut: DueOut, quantity: number) {
    quantity = (quantity === null || quantity < 0) ? 0 : quantity;
    if (quantity >= 0 && quantity <= dueOut.dueOutQuantity) {
      dueOut.userIssueQuantity = quantity;
      dueOut.backOrderQuantity = dueOut.dueOutQuantity - dueOut.userIssueQuantity;
    } else if (quantity > 0 && quantity > dueOut.dueOutQuantity) {
      dueOut.userIssueQuantity = 0;
      dueOut.backOrderQuantity = dueOut.dueOutQuantity - dueOut.userIssueQuantity;
    }
  }

  public onBackOrderIssueChange(dueOut: DueOut, availableQty: number, quantity: number) {
    quantity = (quantity === null || quantity < 0) ? 0 : quantity;
    if (quantity >= 0 && quantity <= dueOut.dueOutQuantity) {
      dueOut.backOrderQuantity = quantity;
      dueOut.userIssueQuantity = dueOut.dueOutQuantity - dueOut.backOrderQuantity;
    } else if (quantity > 0 && quantity > dueOut.dueOutQuantity) {
        if (availableQty > 0) {
          dueOut.backOrderQuantity = 0;
          dueOut.userIssueQuantity = dueOut.dueOutQuantity - dueOut.backOrderQuantity;
        } else {
          this.onUserIssueChange(dueOut, quantity);
        }
    }
  }

  public setMaxValueForUserIssue(dueOut: DueOut, availableQty: number): number {

    let maxVal = dueOut.dueOutQuantity;

    if ( availableQty === 0) {
      maxVal = dueOut.dueOutQuantity - dueOut.backOrderQuantity;
    }
    return maxVal;
  }

  public setMinValueForBackOrder(recordOut: DueOut, availableQty: number): number {
    let minVal = 0;

    if (availableQty === 0) {
      minVal = recordOut.dueOutQuantity - recordOut.userIssueQuantity;
    }
    return minVal;
  }

  public toggleAllCheckboxes(event) {
    for (let i = 0; i < this.fulfillmentRecords.length; i++) {
      if (this.allSelected) {
        this.fulfillmentRecords[i].buyerGroups.forEach(e => e.selected = true);
      } else {
        this.fulfillmentRecords[i].buyerGroups.forEach(e => e.selected = false);
      }
    }
  }

  public onCheckboxChangeForSelected(index: number, buyerRecDueOut: DueOut, event) {
    let foundNonSelected = false;
    if (!buyerRecDueOut.selected) {
      this.allSelected =  false;
    }  else {
      this.fulfillmentRecords.forEach(rec => {
        rec.buyerGroups.forEach(dOut => {
          if (!dOut.selected) {
            foundNonSelected = true;
          }
        });
      });
      if (!foundNonSelected) {this.allSelected = true; }
    }
  }


  public processSelectedRecords() {
    const fulFillsForProcessing = this.getSelectedFulFillmentsForProcessing();
    if (!fulFillsForProcessing.length) {
      this.notificationService.warningMsg('Please select one or more orders to issue');
      return;
    } else {
      this.fulfillmentService.processAllManualFulfillment(fulFillsForProcessing)
        .pipe(
          finalize(() => {
            this.loadingRecords = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(result => {
          this.notificationService.successMsg('The items were successfully processed.')
          this.getFulfillmentList();
        });
    }
  }

  public rejectSelectedRecords() {
    const fulFillsForProcessing = this.getSelectedFulFillmentsForProcessing();
    this.fulfillmentService.processAllManualFulfillmentRejections(fulFillsForProcessing)
      .pipe(
        finalize(() => {
          this.loadingRecords = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(result => {
        this.getFulfillmentList();
      });

  }

  public validityCheck(isValid: boolean) {
    this.invalidEntry = !isValid;
  }

  private getSelectedFulFillmentsForProcessing(): FulfillmentRecord[] {
    const fulFillsForProcessing: FulfillmentRecord[] = [];

    this.fulfillmentRecords.forEach(fr => {
      const selectedDueOuts: DueOut[] = [];
      fr.buyerGroups.forEach(dout => {
        if (dout.selected && dout.selected === true) {
          selectedDueOuts.push(dout);
        }
      });
      if (selectedDueOuts.length > 0) {
        const newFulFillRec = fr;
        fr.buyerGroups = selectedDueOuts;
        fulFillsForProcessing.push(fr);
      }
    });
    return fulFillsForProcessing;
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'processSelected':
        this.processSelectedRecords();
        break;
      case 'processRejected':
        this.displayRejectionDialog();
        break;
    }
  }
}
