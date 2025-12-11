import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {PickList} from '../models/pick-list.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {LocationService} from '../../inventory/services/location.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {InventorySystem} from '../../inventory/models/inv-system.model';
import {PicklistManagementService} from '../picklist-management/services/picklist-management.service';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-reprint-picklist',
  templateUrl: './reprint-picklist.component.html'
})
export class ReprintPicklistComponent implements OnInit, OnDestroy {
  @Output() public hasData = new EventEmitter<boolean>();
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public picklists: PickList[] = [];
  @ViewChild('reprintPicklistComponentWrapper', {static: true}) public reprintPicklistComponentWrapper: LcDataWrapperComponent;
  public reprintPicklistWrapperSettings: LcDataWrapperSettings = {
    id: 'reprintPicklistComponentWrapper',
    title: 'Reprint Picklists',
    titleIcon: 'fas fa-print',
    dataFields: [
      {name: 'name', label: 'Name', filterable: true, sortable: true},
      {name: 'updateDate', label: 'Latest Updated', filterable: true, sortable: true},
    ],
    sortSettings: {
      sortFields: [
        {name: 'name', label: 'Name'},
        {name: 'updateDate', label: 'Latest Updated'}
      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    headerButtons: [{
      text: 'Print Preview Selected Items',
      actionId: 'previewSelected',
      icon: 'fa-print',
      tooltipSettings: {
        text: 'Click in order to see a print preview of the picklists which are selected below',
        placement: 'right',
        ariaLabel: 'Click in order to see a print preview of the picklists which are selected below'
      },
      isDisabled: false,
    }, {
      text: 'Print Selected Items',
      actionId: 'printSelected',
      icon: 'fa-print',
      tooltipSettings: {
        text: 'Click in order to print the picklists which are selected below',
        placement: 'right',
        ariaLabel: 'Click in order to print the picklists which are selected below'
      },
      isDisabled: false,

    }],
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };
  public reprintPicklistPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];
  public noDataMessage = 'No Picklists Found';
  public loadingInventorySystem = false;
  public loadingPickLists = false;
  public listExpandFlags: boolean[] = [];
  public isAllChecked: boolean = false;

  constructor(private locationService: LocationService,
              private picklistService: PicklistManagementService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.loadData();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public reprintPicklistDataDisplayUpdated(data: any): void {
    this.picklists = data.length ? data : [];
  }

  public loadData() {
    this.loadingInventorySystem = true;
    this.locationService.getCurrentUserInventorySystem()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.loadingInventorySystem = false;
        }))
      .subscribe((result: InventorySystem) => {
        this.locationService.selectedInventorySystemId = result.id;
        this.locationService.selectedInventorySystem = result;
        this.getConfirmedPickLists();
      });
  }

  public isGroupExpanded(x: number): boolean {
    return this.listExpandFlags[x];
  }

  public selectionChanged(picklist: PickList) {
    let foundNonSelected = false;

    if (!picklist.selected) {
      this.isAllChecked =  false;
    }  else {
      this.picklists.forEach(rec => {
        if (!rec.selected) {
          foundNonSelected = true;
        }
      });
      if (!foundNonSelected) {this.isAllChecked = true; }
    }
  }

  public toggleAll() {
    for (let i = 0; i < this.picklists.length; i++) {
      if (this.isAllChecked) {
        this.picklists.forEach(e => e.selected = true);
      } else {
        this.picklists.forEach(e => e.selected = false);
      }
    }
  }


  public goToReprintPicklist(picklistId: string, printDirectly: boolean): void {
    this.picklistService.pickListId = picklistId;
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.FULFILLMENT_PICKLIST_REPORT,
      {component: 'PickListReprintReportComponent', goPrint: printDirectly, fulfillmentManagementActiveTab: 'reprintPicklistComponent' });
      // {component: 'PickListReportComponent', goPrint: printDirectly, fulfillmentManagementActiveTab: 'reprintPicklistComponent' });
  }

  public printMultiplePicklists(printDirectly: boolean) {
    const printListIds = this.picklists.filter(f => f.selected).map(m => m.id);
    if (!printListIds || printListIds.length === 0) {
      this.notificationService.errorMsg('Please select at least one picklist to print.');
      return;
    }
    this.picklistService.pickListIds = printListIds;
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.FULFILLMENT_PICKLIST_REPORT,
      {component: 'PicklistMultipleReportsComponent', goPrint: printDirectly, fulfillmentManagementActiveTab: 'reprintPicklistComponent'});
  }

  private getConfirmedPickLists() {
    this.loadingPickLists = true;
    this.picklistService.getConfirmedPicklistRecords(this.locationService.selectedInventorySystemId)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.loadingPickLists = false;
        }))
      .subscribe(result => {
        this.hasData.emit(result && result.length > 0);
        this.picklists = result;
        this.picklists.map(p => p.selected = false);
        this.initExpandCollapseFlags();
        this.reprintPicklistComponentWrapper.populateDataList(this.picklists);
      });
  }

  private initExpandCollapseFlags() {
    this.listExpandFlags = [];
    this.listExpandFlags.fill(false, 0, this.picklists.length - 1);
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'previewSelected':
        this.printMultiplePicklists(false);
        break;
      case 'printSelected':
        this.printMultiplePicklists(true);
        break;
    }
  }
}
