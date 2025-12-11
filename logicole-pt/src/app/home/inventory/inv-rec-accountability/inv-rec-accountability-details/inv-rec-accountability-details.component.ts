import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {InventoryService} from '../../services/inventory.service';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {StateService} from '@uirouter/angular';
import {LoggerService} from 'app/services/logger/logger.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {InvAccountabilityLog} from '../../models/inv-accountability-log.model';
import {InvGainType} from '../../models/inv-gain-type.model';
import {InvLossType} from '../../models/inv-loss-type.model';
import {InvAccountabilityRecord} from '../../models/inv-accountability-record.model';
import {InventorySystem} from '../../models/inv-system.model';
import {InvDestructionMethod} from '../../models/inv-destruction-method.model';
import {InvStratificationRef} from '../../models/inv-stratification-ref.model';
import {NotificationService} from '@lc-services/*';
import {InvItemStorage} from '../../models/inv-item-storage.model';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';
import {InventoryApiService} from '../../services/inventory-api.service';
import {Subject} from 'rxjs';
import {switchMap, takeUntil, tap} from 'rxjs/operators';
import {InvRecord} from '../../models/inv-record.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {DmlesDatePipe} from '../../../../pipes/dmles-date.pipe';
import {InventoryStorageLocation} from '../../models/inventory-storage-location.model';
import {ItemQuantity} from '../../models/item.quantity.model';
import {AccountabilityApiService} from '../../services/accountability-api.service';
import {AccountabilityService} from '../../services/accountability.service';
import {LocationService} from '../../services/location.service';
import {LocationApiService} from '../../services/location-api.service';
import {InventoryStorageLocationRef} from '../../models/inventory-storage-location-ref.model';
import {InvItemLocation} from '../../models/inv-item-location.model';
import {InvLocationTypeRef} from '../../models/inv-location-type-ref.model';
import {Transition} from '@uirouter/core';
import {RoomHeader} from '../../../real-property/space/models/room-header.model';

@Component({
  selector: 'lc-inv-rec-accountability-details',
  templateUrl: 'inv-rec-accountability-details.component.html'
})
export class InvRecAccountabilityDetailsComponent implements OnInit, OnDestroy {

  @Input() public invRecItemLocation: InvItemLocation;

  public shelfQuantity: ItemQuantity = new ItemQuantity();
  public countInProgress: boolean = false;
  public lastAuditDate: Date = null;

  public locationSelected: boolean = false;
  public isInvItemLocationEditable: boolean = false;
  public existingPrimaryLocation: InvItemLocation = new InvItemLocation();
  public orgId: string = '';

  public collapsed: boolean = false;
  public selectedInventoryRecord: InvRecord;
  public canSetItemStatus: boolean = false;
  public setStatusButtonText: string = 'Set Record Inactive';
  public isReadOnly: boolean = true;
  public parentId: string = '';
  public isPrimarySelectedToChange: boolean = false;
  public isInvItemLocationNew: boolean = false;
  public previousPrimaryCheck: boolean = false;
  public isPrimary: boolean = false;
  public currentPage: number = 1;
  public selectedInventoryIds: string[] = [];

  public testingGainRecord: boolean = false;
  public testingLossRecord: boolean = false;
  public testingDestructRecord: boolean = false;
  public testingTransferRecord: boolean = false;
  public testingCustomerReturnRecord: boolean = false;
  public testingCommercialReturnRecord: boolean = false;
  public testingTitle: boolean = false;

  public stratificationRefsWithQuantities: InvStratificationRef[] = [];
  public lotNumbers: string[] = [];
  public selectedstratificationRefFrom: InvStratificationRef;
  public selectedstratificationRefTo: InvStratificationRef;
  public serviceableQty: number;
  public inventoryOwners: InventorySystem[] = [];
  public minDate: Date = new Date('January 1, 1900 00:00:00');

  @Output()
  public itemPaged: EventEmitter<number> = new EventEmitter<number>();


  protected destroy$: Subject<boolean> = new Subject<boolean>();

// TODO: get the return Reason from BT call.. use enum
  public returnReason: string[] = [
    'EXCESS',
    'NO LONGER NEEDED',
    'SUSPENDED',
    'UNSERVICEABLE'
  ];

  constructor(public inventoryService: InventoryService,
              private inventoryApiService: InventoryApiService,
              private locationApiService: LocationApiService,
              public locationService: LocationService,
              private navigationService: StateNavigationService,
              private stateService: StateService,
              private logger: LoggerService,
              private accountabilityApiService: AccountabilityApiService,
              private accountabilityService: AccountabilityService,
              public utilService: UtilService,
              private notificationService: NotificationService,
              private transition: Transition,
              public datePipe: DmlesDatePipe) {
  }

  public ngOnInit() {

    if (this.transition.params()) {
      let idParam = this.transition.params().id;
      if (idParam === 'multi') {
        this.selectedInventoryIds = this.inventoryService.pagedItemIds;
        idParam = this.selectedInventoryIds[0];
      }
      this.loadInventoryItem(idParam);
    }
    if (!this.utilService.isNullOrEmpty(this.inventoryService.selectedInventoryRecord.inventorySystemRef)) {
      this.orgId = this.inventoryService.selectedInventoryRecord.inventorySystemRef.organizationId;
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadInventoryItem(id: string): void {
    this.inventoryService.getInventoryRecordById(id).then(result => {
      this.inventoryService.selectedInventoryRecord = result;
    }, error => {
      this.logger.error(`getInventoryRecordById() - error = ${error}`);
      this.notificationService.errorMsg('Error fetching the Inventory Record');
    });
  }

  public refreshSelectedInventoryRecord() {
    this.inventoryService.doInventorySearch().then(result => {
      this.inventoryService.selectedInventoryRecord = new InvRecord(this.inventoryService.selectedInventoryRecord);
    }, error => {
      this.notificationService.errorMsg('Error fetching the Inventory Records');
    });
  }

  public onPageChanged(index: number): void {
    this.currentPage = index;

    const selectedInventoryItem = this.inventoryService.selectedInventoryItems[index];
    this.inventoryService.getInventoryRecordById(selectedInventoryItem.id).then(result => {
      this.inventoryService.selectedInventoryRecord = result;
    }, error => {
      this.logger.error(`getInventoryRecordById() - error = ${error}`);
      this.notificationService.errorMsg('Error fetching the Inventory Record');
    });
  }

  public setInventoryItemStatus() {
    this.inventoryService.setInventoryRecordStatus()
      .pipe(takeUntil(this.destroy$))
      .subscribe(item => {
        this.selectedInventoryRecord = item;
        this.inventoryService.setSelectedInventoryRecord(item);
        this.setItemActiveStatusText();
        this.navigationService.navigateToState(RouteConstants.INVENTORY_REC_SEARCH, true);
      });
  }

  public determineIfSelectedInventoryItemHasShelfQuantity() {
    if (this.inventoryService.selectedInventoryRecord.recordTotalOnHandBalance.onHandQuantity > 0 &&
      this.inventoryService.selectedInventoryRecord.recordStatus === this.inventoryService.ACTIVE) {
      this.canSetItemStatus = false;
    } else {
      this.canSetItemStatus = true;
    }
  }

  public setItemActiveStatusText() {
    if (this.selectedInventoryRecord.recordStatus === this.inventoryService.ACTIVE) {
      this.setStatusButtonText = 'Set Record Inactive';
    } else {
      this.setStatusButtonText = 'Set Record Active';
    }

  }

  public goBack(): void {
    if (this.stateService.includes(RouteConstants.INVENTORY_MANAGEMENT.name)) {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_REC_ACCOUNTABILITY_DETAILS_FROM_INVENTORY_MANAGEMENT);
    } else {
      this.navigationService.navigateTo(RouteConstants.INVENTORY_REC_ACCOUNTABILITY_DETAILS);
    }
  }

  private processLoadError(error: any) {
    if (error.error.indexOf('Unauthorized access') > 0) {
      this.notificationService.errorMsg('Unauthorized access');
    } else {
      this.notificationService.errorMsg('An unexpected error occurred');
    }
    this.navigationService.navigateToState(RouteConstants.INVENTORY_REC_ACCOUNTABILITY);
  }

}
