import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {StagedItemsService} from './services/staged-items.service';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {PickRequest} from '../models/pick-request.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBoxComponent} from '@lc-common-components';
import {NotificationService} from '@lc-services/*';
import {InventorySystem} from '../../inventory/models/inv-system.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LocationService} from '../../inventory/services/location.service';
import {MessageBoxConfiguration, MessageBoxIcon} from '@lc-app-models';

@Component({
  selector: 'lc-staged-items',
  templateUrl: 'staged-items.component.html',
})
export class StagedItemsComponent implements OnInit, OnDestroy {

  @Output() public refreshRequired = new EventEmitter();
  @Output() public gotoTabRequired = new EventEmitter<string>();
  @Output() public hasData = new EventEmitter<boolean>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public generatingList: boolean = false;
  public loadingItems: boolean = false;
  public searchingForOwners: boolean = false;
  public stagedItemsView: Array<PickRequest> = [];

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBoxComponent;
  public messageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    icon: MessageBoxIcon.warningIcon
  };

  @ViewChild('stagedItemsComponentWrapper', {static: true})
  public stagedItemsWrapperComponent: LcDataWrapperComponent;
  public stagedItemsWrapperSettings: LcDataWrapperSettings = {
    id: 'stagedItemsComponentWrapper',
    title: 'Staged Items',
    titleIcon: 'fas fa-list-alt',
    dataFields: [
      {name: 'itemDescription', label: 'Item', filterable: true, sortable: true},
      {name: 'enterpriseProductIdentifier', label: 'Item ID', filterable: true, sortable: true},
      {name: 'buyerRef.name', label: 'Customer', filterable: true, sortable: true},
      {name: 'queuedForPickQty', label: 'Quantity', filterable: true, sortable: true},
      {name: 'packageUnitDescription', label: 'Description', filterable: true, sortable: true},
    ],
    sortSettings: {
      sortFields: [
        {name: 'itemDescription', label: 'Item'},
        {name: 'enterpriseProductIdentifier', label: 'Item ID'},
        {name: 'buyerRef.name', label: 'Customer'},
        {name: 'queuedForPickQty', label: 'Quantity'},
        {name: 'packageUnitDescription', label: 'Description'}
      ],
      sortDirection: '',
      defaultSortField: 'itemDescription'
    },
    exportSettings: {
      columns: [
        {
          header: 'Item',
          fieldName: 'itemDescription'
        },
        {
          header: 'Item ID',
          fieldName: 'enterpriseProductIdentifier'
        },
        {
          header: 'Customer',
          fieldName: 'buyerRef.name'
        },
        {
          header: 'Quantity',
          fieldName: 'queuedForPickQty'
        },
        {
          header: 'Description',
          fieldName: 'packageUnitDescription'
        }
      ],
      generateHeaders: true,
      fileName: 'stagedItems',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: true,
    headerButtons: [{
      text: 'Generate Picklist',
      actionId: 'generatePicklist',
      icon: 'fa-clipboard-list',
      tooltipSettings: {
        text: 'Click in order to generate a Picklist from the selected entries below',
        placement: 'above',
        ariaLabel: 'Click in order to generate a Picklist from the selected entries below'
      },
      isDisabled: false,
    }, {
      text: 'Cancel Issue of Items',
      actionId: 'cancelIssued',
      icon: 'fa-window-close',
      tooltipSettings: {
        text: 'Click in order to cancel the selected issues',
        placement: 'above',
        ariaLabel: 'Click in order to cancel the selected issues'
      },
      isDisabled: false,

    }]
  };

  public stagedItemsPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];
  public noDataMessage = 'No Staged Items Found';
  public isAllChecked: boolean = false;

  constructor(public locationService: LocationService,
              private stagedItemsService: StagedItemsService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService) {
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'generatePicklist':
        this.generatePicklist();
        break;
      case 'cancelIssued':
        this.setCancelPickRequest();
        break;
    }
  }

  public ngOnInit() {
    this.loadInventoryOwners();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getStagedItemsList() {
    this.loadingItems = true;
    this.stagedItemsService.getPickRequestRecords(this.locationService.selectedInventorySystemId).then(result => {
      this.loadingItems = false;
      if (result) {
        this.hasData.emit(result && result.length > 0);
        if (result && result.length > 0) {
          this.stagedItemsView = result;
          this.stagedItemsWrapperComponent.populateDataList(this.stagedItemsView);
        } else {
          this.stagedItemsView = [];
        }
      }
    });
  }

  public selectItem(item: PickRequest, selected: boolean) {
    item.selected = selected;
  }

  public generatePicklist() {
    this.generatingList = true;
    const selectedRequests = this.stagedItemsView.filter(x => x.selected);
    if (selectedRequests.length) {
      this.stagedItemsService.generatePicklist(selectedRequests)
        .pipe(finalize(() => {
            this.generatingList = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(result => {
          this.getStagedItemsList();
          if (result) {
            this.refreshRequired.emit();
          }
        });
    } else {
      this.notificationService.errorMsg('Please select one or more items');
    }
  }

  public cancelPickRequest() {
    const selectedRequests = this.stagedItemsView.filter(x => x.selected);
    this.stagedItemsService.cancelPickRequest(selectedRequests).then(result => {
      if (result) {
        this.notificationService.successMsg('The selected items were removed from the Pick Request');
        this.getStagedItemsList();
      }
    });
  }

  public loadInventoryOwners() {
    this.searchingForOwners = true;
    this.locationService.getInventorySystems()
      .pipe(takeUntil(this.destroy$),
        finalize(() => {
          this.searchingForOwners = false;
        }))
      .subscribe((result: Array<InventorySystem>) => {
        if (result.length > 0) {
          this.getStagedItemsList();
        }
      });
  }

  public stagedItemsDataDisplayUpdated(data: any): void {
    this.stagedItemsView = data.length ? data : [];
  }

  public getCancelConfirmationMessage(): string {
    return `Are you sure you want to cancel the pick and reject the fulfillment request?`;
  }

  public setCancelPickRequest() {
    if (this.stagedItemsView.filter(x => x.selected).length > 0) {
      this.messageBox.showDialog();
    } else {
      this.notificationService.errorMsg('Please select one or more items');
    }
  }

  public pickRequestCancelConfirmation(value) {
    if (value === 'Yes') {
      this.cancelPickRequest();
    }
  }

  public toggleAll() {
    for (let i = 0; i < this.stagedItemsView.length; i++) {
      if (this.isAllChecked) {
        this.stagedItemsView.forEach(e => e.selected = true);
      } else {
        this.stagedItemsView.forEach(e => e.selected = false);
      }
    }
  }

  public selectionChanged(pickRequest: PickRequest) {
    let foundNonSelected = false;

    if (!pickRequest.selected) {
      this.isAllChecked =  false;
    }  else {
      this.stagedItemsView.forEach(rec => {
          if (!rec.selected) {
            foundNonSelected = true;
          }
        });
      if (!foundNonSelected) {this.isAllChecked = true; }
    }
  }
}
