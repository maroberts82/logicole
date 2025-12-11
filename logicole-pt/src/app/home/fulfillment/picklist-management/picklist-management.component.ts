import {Component, EventEmitter, OnInit, Output, ViewChild} from '@angular/core';
import {PicklistManagementService} from './services/picklist-management.service';
import {LoggerService} from '@lc-logger-service';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {GroupByPipe} from '../../../pipes/group-by.pipe';
import {RouteConstants} from '@lc-constants/*';
import {PickList} from '../models/pick-list.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcMessageBox2Component, LcNotesComponent, PrintService} from '@lc-common-components';
import {InventorySystem} from '../../inventory/models/inv-system.model';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LocationService} from '../../inventory/services/location.service';
import {PickDetails} from '../models/pick-details.model';
import {NotificationService} from '@lc-services/*';
import {PickListSortSettings} from '../models/pick-list-sort-settings.model';
import {SortSettings} from '../models/sort-settings.model';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../services/util.service';
import {MessageBoxConfiguration, Note} from '@lc-app-models';
import {PicklistManagementApiService} from './services/picklist-management-api.service';
import {Requirement} from '../../real-property/requirements/models/requirement.model';
import {InventoryService} from '../../inventory/services/inventory.service';
import {DeliverylistManagementService} from '../deliverylist-management/services/deliverylist-management.service';

@Component({
  selector: 'lc-picklist-management',
  templateUrl: './picklist-management.component.html',
  styleUrls: ['picklist-management.component.scss']
})
export class PicklistManagementComponent implements OnInit {

  constructor(private logger: LoggerService,
              public locationService: LocationService,
              private picklistService: PicklistManagementService,
              private inventoryService: InventoryService,
              private navigationService: StateNavigationService,
              private printService: PrintService,
              private groupBy: GroupByPipe,
              public picklistManagementService: PicklistManagementService,
              private picklistManagementApiService: PicklistManagementApiService,
              private utilService: UtilService,
              private deliverylistService: DeliverylistManagementService,
              private notificationService: NotificationService) {
    this.logger.info('%s - Start', this.componentName);
  }
  @Output() public refreshRequired = new EventEmitter<string>();
  @Output() public hasData = new EventEmitter<boolean>();
  private destroy$: Subject<boolean> = new Subject<boolean>();

  private componentName: string = 'Confirm Picklist Component';
  public fieldToSearch: any;
  public picklists: Array<PickList> = [];
  public listExpandFlags: boolean[] = [];
  public confirmingList: boolean = false;
  public loadingLists: boolean = false;
  public savingPicklistNote: boolean = false;
  public notesCount: number = 0;

  public myNotesAreLoading: boolean = false;
  public hasNotesEditPermission: boolean;

  @ViewChild('messageBox', {static: true})
  public messageBox: LcMessageBox2Component;
  public messageBoxConfig: MessageBoxConfiguration = {
    showButtons: 'showCloseButton',
    modalSize: 'large'
  };

  public searchText: string;
  public searchFields = [
    {field: '', label: 'All Fields'},
    {field: 'name', label: 'Picklist Name'},
    {field: 'number', label: 'Picklist Number'},
    {field: 'assignedUser', label: 'Assigned user'}];
  public searchingForOwners: boolean = false;
  public sortOrder: string;
  public userList: string[] = ['User 1', 'User 2', 'User 3']; // TODO: need to call api onInit to populate
  @ViewChild('notesComponent', {static: true})
  public notesComponent: LcNotesComponent;

  @ViewChild('picklistManagementComponentWrapper', {static: true})
  public picklistManagementWrapperComponent: LcDataWrapperComponent;
  public picklistManagementWrapperSettings: LcDataWrapperSettings = {
    id: 'picklistManagementComponentWrapper',
    title: 'Picklists',
    titleIcon: 'fas fa-clipboard-list',
    dataFields: [
      {label: 'Picklist Name', name: 'name', sortable: true, filterable: true},
      {label: 'Location', name: 'locationNameForPtFilter', sortable: true, filterable: true},
      {label: 'Item ID', name: 'itemIdForPtFilter', sortable: true, filterable: true},
      {label: 'Item Description', name: 'itemDescForPtFilter', sortable: true, filterable: true}
    ],
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  public picklistManagementPagingSelections: Array<number> = [5, 10, 25, 50, 100, 200, 500];
  public selectedSortOptions: Map<string, PickListSortSettings>;
  public noDataMessage = 'No Picklists Found';

  public sortDirection: string = '-';
  public isDodUser: boolean = true;

  @ViewChild('pickListManagementForm', { static: false }) public pickListManagementForm: NgForm;

  public ngOnInit() {
    this.selectedSortOptions = new Map<string, PickListSortSettings>();
    this.loadInventoryOwner();
    this.fieldToSearch = this.searchFields[0].field;
  }

  public confirmPickList(picklist: PickList) {
    // if (!this.validateDiscrepancy(picklist)) {
    //   this.notificationService.errorMsg('Discrepancy was on while processing the entire quantity.');
    //   return;
    // }

    if (!this.isFormValid(this.pickListManagementForm)) {
      return;
    }
    if (!this.isValidPickList(picklist)) {
      this.notificationService.errorMsg('Quantity picked can be less than or equal to the in pick quantity.');
      return;
    }
    this.confirmingList = true;
    this.picklistService.confirmPickList(picklist).pipe(
      finalize(() => {
          this.confirmingList = false;
        }
      )).subscribe(result => {
      this.getPickLists();
      this.deliverylistService.refreshDeliveryList$.next(true);
    });
  }

  public dontForgetToAddThisApiCall() {
    this.notificationService.infoMsg('DO NOT FORGET TO CREATE AND CALL UPDATEPICKLIST API', 'TODO: API CALL');
  }

  public getPickLists() {
    this.loadingLists = true;
    this.picklistService.getPicklistRecords(this.locationService.selectedInventorySystemId)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.loadingLists = false;
        }))
      .subscribe(result => {
        this.picklists = result;
        this.setExpandCollapseFlags();
        this.picklistManagementWrapperComponent.populateDataList(this.picklists);
        this.populateFlattenedStringsForFilter(this.picklists);
        this.hasData.emit(result && result.length > 0);
        this.initSortSettings();
        this.refreshRequired.emit('reprintPicklistComponent');
      });
  }

  private populateFlattenedStringsForFilter(picklists: PickList[]): void {
    if (picklists?.length) {
      picklists.forEach(pl => {
        pl.locationNameForPtFilter = pl.pickDetails.map(pDetail => pDetail.locationName).join();
        pl.itemIdForPtFilter = pl.pickDetails.map(pDetail => pDetail.enterpriseProductIdentifier).join();
        pl.itemDescForPtFilter = pl.pickDetails.map(pDetail => pDetail.itemDescription).join();
      })
    }
  }

  public isGroupExpanded(x: number): boolean {
    return this.listExpandFlags[x];
  }

  public setExpandCollapseFlags() {
    this.listExpandFlags = [];
    this.listExpandFlags.fill(false, 0, this.picklists.length - 1);
  }

  public loadInventoryOwner() {
    this.searchingForOwners = true;
    this.locationService.getCurrentUserInventorySystem()
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.searchingForOwners = false;
        }))
      .subscribe((result: InventorySystem) => {
        this.locationService.selectedInventorySystemId = result.id;
        this.locationService.selectedInventorySystem = result;
        this.getPickLists();
      });
  }

  public goToPrintPicklist(picklist: PickList): void {
    this.picklistService.pickListId = picklist.id;
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.FULFILLMENT_PICKLIST_REPORT,
      {component: 'PickListReportComponent', fulfillmentManagementActiveTab: 'picklistManagementComponent' });
  }



  public picklistManagementDataDisplayUpdated(data: any): void {
    this.picklists = data.length ? data : [];
  }

  public quantityChange(detail: PickDetails) {
    if (detail.quantityPicked) {
      if (detail.discrepancy) {
        detail.discrepancyQty = detail.inPickQty - detail.quantityPicked;
      }
      if (detail.quantityPicked === detail.inPickQty) {
        detail.discrepancy = false;
      }
    }
  }

  // public validateDiscrepancy(picklist: PickList): boolean {
  //   for (const detail of picklist.pickDetails) {
  //     if (!detail.discrepancy) {
  //       continue;
  //     }
  //     if (detail.quantityPicked === detail.inPickQty) {
  //       return false;
  //     }
  //   }
  //   return true;
  // }

  public toggleSortDirection(event: Event, sortSettings: SortSettings) {
    sortSettings.direction = sortSettings.direction === 'ascending' ? 'descending' : 'ascending';
    event.stopPropagation();
    event.preventDefault();
  }

  public orderChanged(event: MouseEvent, pickListId: string, sortSettings: SortSettings) {
    if (sortSettings.index === -2) {
      return;
    }
    const pickListSortSettings = this.selectedSortOptions.get(pickListId);
    const lastIndex = pickListSortSettings.sortSetting.some(s => s.index >= 0) ?
      Math.max(...pickListSortSettings.sortSetting.filter(f => f.index >= 0).map(m => m.index)) : -1;
    const nextAvailableIndex = lastIndex + 1;

    if (sortSettings.index === lastIndex && sortSettings.index !== -1) {
      sortSettings.index = -1;
    } else if (sortSettings.index === -1) {
      sortSettings.index = nextAvailableIndex >= pickListSortSettings.sortSetting.length ? pickListSortSettings.sortSetting.length - 1 : nextAvailableIndex;
    } else {
      pickListSortSettings.sortSetting.filter(f => f.index === sortSettings.index + 1)[0].index -= 1;
      sortSettings.index += 1;
    }
  }

  public onSort(pickListId: string) {
    const pickList = this.picklists.filter(f => f.id === pickListId)[0];
    if (pickList && pickList.pickDetails && pickList.pickDetails.length > 0) {
      const pickListSortSettings = this.selectedSortOptions.get(pickListId);
      const fields = pickListSortSettings.sortSetting.filter(f => f.index >= 0).sort(s => s.index);
      pickList.pickDetails.sort((p1, p2) => {
        let result = 0;
        for (const field of fields) {
          result = this.compareField(p1, p2, field.name, field.direction);
          if (result !== 0) {
            return result;
          }
        }
        return 0;
      });
    }
  }

  private compareField(detail1: PickDetails, detail2: PickDetails, field: string, direction: string): number {
    let result = 0;
    if (field.toLowerCase() === 'location') {
      result = detail1.locationRef.id > detail2.locationRef.id ? 1 : detail1.locationRef.id < detail2.locationRef.id ? -1 : 0;
    } else if (field.toLowerCase() === 'customer') {
      result = detail1.buyerName > detail2.buyerName ? 1 : detail1.buyerName < detail2.buyerName ? -1 : 0;
    } else if (field.toLowerCase() === 'itemid' || field.toLowerCase() === 'item id') {
      result = detail1.enterpriseProductIdentifier > detail2.enterpriseProductIdentifier ? 1 : detail1.enterpriseProductIdentifier < detail2.enterpriseProductIdentifier ? -1 : 0;
    } else if (field.toLowerCase() === 'itemdesc' || field.toLowerCase() === 'item desc') {
      result = detail1.itemDescription > detail2.itemDescription ? 1 : detail1.itemDescription < detail2.itemDescription ? -1 : 0;
    }
    return direction.toLowerCase() === 'descending' ? -1 * result : result;
  }

  private initSortSettings() {
    const settings: SortSettings[] = [];
    for (const option of ['Customer', 'Location', 'ItemID', 'ItemDesc']) {
      const setting: SortSettings = new SortSettings();
      setting.name = option;
      setting.direction = 'ascending';
      if (option === this.locationService.selectedInventorySystem.pickListLayout.sortPrimary) {
        setting.index = 0;
      } else if (option === this.locationService.selectedInventorySystem.pickListLayout.sortSecondary) {
        setting.index = 1;
      } else if (option === this.locationService.selectedInventorySystem.pickListLayout.sortTertiary) {
        setting.index = 2;
      } else {
        setting.index = -1;
      }
      if (option === 'Customer' && this.locationService.selectedInventorySystem.pickListLayout.breakBy === 'Location') {
        setting.index = -2;
      } else if (option === 'Location' && this.locationService.selectedInventorySystem.pickListLayout.breakBy === 'Customer') {
        setting.index = -2;
      }
      settings.push(setting);
    }
    for (const pick of this.picklists) {
      const pickListSortSettings = new PickListSortSettings();
      pickListSortSettings.pickListId = pick.id;
      pickListSortSettings.sortSetting = settings;
      this.selectedSortOptions.set(pick.id, pickListSortSettings);
    }
  }

  public isValidPickList(list: PickList): boolean {
    for (const detail of list.pickDetails) {
      if (detail.quantityPicked > detail.inPickQty) {
        return false;
      }
    }
    return true;
  }

  private isFormValid(form: NgForm): boolean {
    if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }

  public goToPicklistNotes(picklist) {
    this.inventoryService.selectedPicklist = picklist;
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.PICKLIST_NOTES, null, true);
  }

}
