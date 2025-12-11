import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {InventoryService} from '../../services/inventory.service';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';
import {takeUntil, tap} from 'rxjs/operators';
import {BehaviorSubject, forkJoin, Subject} from 'rxjs';
import {LcNodeTree} from '@lc-app-models';
import {InventoryStorageLocation} from '../../models/inventory-storage-location.model';
import {InventorySystemRef} from '../../models/inv-system-ref.model';
import {LocationService} from '../../services/location.service';
import {RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-inv-storage-location-info',
  templateUrl: './inv-storage-location-info.component.html',
  styles: []
})
export class InvStorageLocationInfoComponent implements OnInit, OnDestroy {

  @Input() public activeDisabled: boolean = false;
  @Input() public allowItemStorageDisabled: boolean = false;
  public collapsed: boolean = false;

  public subordinateInventorySystems: InventorySystemRef[];
  public subordinateInventorySystemsSelected: InventorySystemRef[];
  public subordinateInventorySystemLogistics: InventorySystemRef;
  public allCustomersInventorySystems: InventorySystemRef[];
  public storageLocationAdd$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);

  public confirmingDelete: boolean = false;
  public workPhone: string;
  public mobilePhone: string;
  public locationAddedOrUpdated: boolean = false;

  public titleOptions = [
    'Dr',
    'Miss',
    'Mr',
    'Mrs',
    'Ms',
    'Mx'
  ];

  @ViewChild('storageLocationInfoForm') public storageLocationInfoForm: NgForm;
  protected destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public inventoryService: InventoryService,
              public locationService: LocationService,
              private navigationService: StateNavigationService,
              public utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.allCustomersInventorySystems = [new InventorySystemRef({'name': 'All Customers', 'organizationId': 'organizationId'})];

    if (!this.utilService.isNullOrUndefined(this.locationService.selectedStorageLocation.inventorySystemRef)) {
      this.setParentManagingOrganizations();
    }
    this.locationAddedOrUpdated = false;
    this.locationService.retrieveLocationTypes();
   }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private setParentManagingOrganizations() {
    const orgId = this.locationService.selectedStorageLocation.inventorySystemRef.organizationId;
    forkJoin({
      descendants: this.locationService.getDescendantInventorySystemRefs(orgId),
      parent: this.locationService.getInventorySystemParent(this.locationService.selectedStorageLocation.inventorySystemRef.id)
    }).pipe(takeUntil(this.destroy$))
      .subscribe(({descendants, parent}) => {
        this.subordinateInventorySystems = descendants;
        this.subordinateInventorySystemLogistics = parent ? parent : this.locationService.selectedStorageLocation.inventorySystemRef;
        // this.subordinateInventorySystemsSelected = descendants.filter(f => this.contains(f));
      });
  }

  /*public contains(inventorySystemRef: InventorySystemRef) {
    if (this.locationService.storageLocationCopy) {
      const systems = this.locationService.storageLocationCopy.managingInventorySystemRefs.filter(f => f.id === inventorySystemRef.id);
      return systems && systems.length > 0;
    } else {
      return false;
    }
  } */

  /* public onManagingOrganizationChange() {
    this.locationService.storageLocationCopy.managingInventorySystemRefs = this.utilService.deepCopy(this.subordinateInventorySystemsSelected);
  } */

  public save() {
    if (this.isFormValid(this.storageLocationInfoForm)) {
      this.locationService.updateStorageLocation();
    }
  }

  private isFormValid(form: NgForm): boolean {
    if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }

  public canDisableAllowItemStorage(): boolean {
    let canDisable: boolean = false;
    if ((!this.utilService.isNullOrUndefined(this.inventoryService.inventoryRecordsAtSelectedLocation) && this.inventoryService.inventoryRecordsAtSelectedLocation.length > 0)) {
      for (const inventoryRec of this.inventoryService.inventoryRecordsAtSelectedLocation) {
       // if (inventoryRec.inventoryPlanning.currentReorder > 0 || inventoryRec.inventoryPlanning.currentLevel > 0 ||
        // if (this.inventoryService.hasReorderOrLevel ||
           if ( inventoryRec.recordTotalOnHandBalance.onHandQuantity > 0) {
            canDisable = true;
            break;
          }
      }
    }
    return canDisable;
  }
}
