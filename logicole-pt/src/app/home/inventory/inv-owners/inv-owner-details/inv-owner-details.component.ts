import {ChangeDetectorRef, Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LoggerService, NotificationService} from '@lc-services/*';
import {StateService} from '@uirouter/angular';
import {forkJoin, Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';
import {InventorySystem} from '../../models/inv-system.model';
import {takeUntil, tap} from 'rxjs/operators';
import {PermissionService} from '../../../../services/permission.service';
import {OrganizationService} from '../../../organization/services/organization.service';
import {Contact, Organization, OrganizationRef} from '@lc-app-models';
import {InventoryStorageLocation} from '../../models/inventory-storage-location.model';
import {InventoryStorageLocationRef} from '../../models/inventory-storage-location-ref.model';
import {EValuationMethod} from '../../models/e-valuation-method';
import {EStockOwnership} from '../../models/e-stock-ownership';
import {InvLocationTypeRef} from '../../models/inv-location-type-ref.model';
import {Transition} from '@uirouter/core';
import {LocationService} from '../../services/location.service';
import {LocationApiService} from '../../services/location-api.service';
import {PickListLayout} from '../../models/pick-list-layout';
import {EInventoryMethod} from '../../models/e-inventory-method';


@Component({
  selector: 'lc-inv-owner-details',
  templateUrl: './inv-owner-details.component.html',
  styles: []
})
export class InvOwnerDetailsComponent implements OnInit, OnDestroy {

  @Input() public showBackButton: boolean = true;
  @Input() public initializePageState: boolean = false;
  private isDoDOwnership: boolean = false;
  private hasParentInventorySystem: boolean = false;

  public inventorySystemDetailsEditable: boolean = false;
  public inventorySystemContactEditable: boolean = false;
  public invSystemPickListLayoutEditable: boolean = false;
  public isDetailsFormEnabled: boolean = true;
  public loadingDetails: boolean = false;
  public testEmail: string = 'me@me.mil';
  public ownerEdit: InventorySystem = new InventorySystem();
  protected destroy$: Subject<boolean> = new Subject<boolean>();
  public detailsCollapsed: boolean = false;
  public contactCollapsed: boolean = false;
  public pickListLayoutCollapsed: boolean = false;
  public hasEditInventoryOwnerPermission: boolean = true;
  public workPhone: string;
  public mobilePhone: string;
  public loadingStorageAreas: boolean = false;
  public loadingLocations: boolean = false;

  public storageAreasAssociatedWithSelectedOwner: InventoryStorageLocation[] = [];
  public storageAreaNamesAssociatedWithSelectedOwner: string[] = [];
  public updatedDefaultStorageAreaRef: InventoryStorageLocationRef = null;

  public locationNamesAssociatedWithSelectedOwner: string[] = [];
  public attemptedToRetrieveLocationNames: boolean = false;
  public availableStorageLocations: InventoryStorageLocationRef[] = [];

  public isAddingInventorySystem: boolean = false;
  public isEditingInventorySystem: boolean = false;
  public isViewingInventorySystem: boolean = false;
  public isEditingInventorySystemContact: boolean = false;
  public isEditingInvSysPickListLayout: boolean = false;
  public breakCollection: string[] = ['Location', 'Customer'];
  public sortCollection: string[][] = [[], [], []];
  public locationSortCollection: string[] = ['Customer', 'ItemID', 'ItemDesc'];
  public customerSortCollection: string[] = ['Location', 'ItemID', 'ItemDesc'];
  public sortEnabled: boolean[] = [true, true, true];
  public inventoryPlanningOptions: string[] = ['Item', 'Location'];

  @ViewChild('editInventoryOwnersForm') public editInventoryOwnersForm: NgForm;
  @ViewChild('editContactForm') public editContactForm: NgForm;
  @ViewChild('editPickListLayoutForm') public editPickListLayoutForm: NgForm;

  public titleOptions = [
    'Dr',
    'Miss',
    'Mr',
    'Mrs',
    'Ms',
    'Mx'
  ];

  private allStockOwnershipTypes = Object.values(EStockOwnership);

  public stockOwnershipTypes: Array<EStockOwnership>;

  private allInventoryMethodOptions = Object.values(EInventoryMethod);

  public inventoryMethodOptions: Array<EInventoryMethod>;

  private VALUATION_METHOD: EValuationMethod = EValuationMethod.NAC;

  constructor(private logger: LoggerService,
              private navigationService: StateNavigationService,
              private stateService: StateService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private permissionService: PermissionService,
              private locationApiService: LocationApiService,
              public locationService: LocationService,
              private organizationService: OrganizationService,
              private transition: Transition,
              private changeDetectorRef: ChangeDetectorRef) {
  }

  public ngOnInit() {
    if (this.initializePageState) {
      this.initializeIndicators();
    } else {
      this.setIndicators();
    }
    this.hasEditInventoryOwnerPermission = this.permissionService.checkElements(ElementConstants.INVENTORY_OWNER_EDIT);
    if (this.isAddingInventorySystem) {
      this.ownerEdit = new InventorySystem();
      this.organizationService.orgToFind = '';
      this.organizationService.orgsFound = new Array<Organization>();
      this.attemptedToRetrieveLocationNames = true;
    } else {
      this.ownerEdit = this.utilService.deepCopy(this.locationService.selectedInventorySystem);
      this.workPhone = this.locationService.getWorkPhone(this.ownerEdit);
      this.mobilePhone = this.locationService.getMobilePhone(this.ownerEdit);
      this.setOwnership(this.ownerEdit.nodeRef.id, false);
      this.handleContact();
      this.getParentSystemOpenLocationsByNodeId(this.ownerEdit.nodeRef.id);
    }
    this.defaultLocationType();
    this.handleDisplayMode();
    this.setPickListLayout();
    this.setOrderEnabledByOrder();
    this.inventoryMethodOptions = this.allInventoryMethodOptions;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public editInventorySystemContactButtonClicked() {
    this.isEditingInventorySystemContact = true;
    this.workPhone = this.locationService.getWorkPhone(this.locationService.selectedInventorySystem);
    this.mobilePhone = this.locationService.getMobilePhone(this.locationService.selectedInventorySystem);
    this.ownerEdit = new InventorySystem(this.locationService.selectedInventorySystem);
    this.handleDisplayMode();
  }

  public handleContact() {
    if (!this.hasContact()) {
      this.workPhone = '';
      this.mobilePhone = '';
      this.ownerEdit.pointOfContact = new Contact();
    }
  }

  public hasContact() {
    return this.locationService.selectedInventorySystem
      && this.locationService.selectedInventorySystem.pointOfContact
      && this.locationService.selectedInventorySystem.pointOfContact.firstName
      && this.locationService.selectedInventorySystem.pointOfContact.lastName;
  }

  public saveInventorySystemContact() {
    if (this.isFormValid(this.editContactForm)) {
      this.locationService.setMobilePhone(this.ownerEdit, this.mobilePhone);
      this.locationService.setWorkPhone(this.ownerEdit, this.workPhone);
      this.locationApiService.updateInventorySystemContact(this.ownerEdit)
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.locationService.selectedInventorySystem = result;
          this.notificationService.successMsg('Inventory System ' + this.locationService.selectedInventorySystem.name + ' has been saved');
          this.viewingMode();
          this.handleDisplayMode();
          this.locationService.refreshInventorySystemsDataRequired$.next(true);
        });
    }
  }

  public getParentSystemOpenLocationsByNodeId(organizationId: string) {
    this.availableStorageLocations = [];
    if (organizationId) {
      this.loadingLocations = true;
      this.locationService.getParentSystemOpenLocationsByNodeId(organizationId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.convertLocationToLocationRef(result);
          this.loadingLocations = false;
        });
    }
  }

  private initializeIndicators() {
    this.isAddingInventorySystem = false;
    this.isEditingInventorySystem = false;
    this.isViewingInventorySystem = true;
    this.handleDisplayMode();
  }

  private setIndicators() {
    if (this.transition.params() && this.transition.params().mode) {
      this.isAddingInventorySystem = this.transition.params().mode === 'new';
      this.isEditingInventorySystem = this.transition.params().mode === 'edit';
      this.isViewingInventorySystem = this.transition.params().mode === 'view';
      this.handleDisplayMode();
    }
  }

  private handleDisplayMode() {
    if (this.isEditingInventorySystem || this.isAddingInventorySystem) {
      this.inventorySystemDetailsEditable = true;
      this.inventorySystemContactEditable = false;
      this.invSystemPickListLayoutEditable = false;
    } else if (this.isEditingInventorySystemContact) {
      this.inventorySystemContactEditable = true;
      this.inventorySystemDetailsEditable = false;
      this.invSystemPickListLayoutEditable = false;
    } else if (this.isEditingInvSysPickListLayout) {
      this.inventorySystemContactEditable = false;
      this.inventorySystemDetailsEditable = false;
      this.invSystemPickListLayoutEditable = true;
    } else {
      this.inventorySystemContactEditable = true;
      this.inventorySystemDetailsEditable = true;
      this.invSystemPickListLayoutEditable = true;
    }
    // this.isEditingInventorySystemContact = false;
  }

  private convertLocationToLocationRef(result: InventoryStorageLocation[]) {
    this.availableStorageLocations = [];
    for (const availableLocation of result) {
      /* if (availableLocation.managingInventorySystemRefs && availableLocation.managingInventorySystemRefs.length > 0) {
        if (!availableLocation.managingInventorySystemRefs.some(s => s.id === this.ownerEdit.id)) {
          continue;
        }
      } */
      const ref = new InventoryStorageLocationRef();
      ref.id = availableLocation.id;
      ref.hierarchy = availableLocation.hierarchy.startsWith('/') ? availableLocation.hierarchy.substring(1) : availableLocation.hierarchy;
      ref.allowItemStorage = availableLocation.allowItemStorage;
      ref.name = availableLocation.hierarchy.startsWith('/') ? availableLocation.hierarchy.substring(1) : availableLocation.hierarchy;
      ref.parentId = availableLocation.parentId;
      ref.locationTypeRef = availableLocation.locationTypeRef ? availableLocation.locationTypeRef : new InvLocationTypeRef();
      this.availableStorageLocations.push(ref);
    }
  }

  public cancelInventorySystemContactButtonClicked() {
    this.isEditingInventorySystemContact = false;
    this.handleDisplayMode();
  }

  private defaultLocationType() {
    if (!this.ownerEdit.defaultLocationRef.locationTypeRef || !this.ownerEdit.defaultLocationRef.locationTypeRef.id) {
      this.ownerEdit.defaultLocationRef.locationTypeRef = new InvLocationTypeRef();
    }
  }

  private isFormValid(form: NgForm): boolean {
    if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }

  private defaultLocationValid() {
    if (this.isDefaultLocationRefEmpty()) {
      this.notificationService.errorMsgWithHtml('Default Location is Empty');
      return false;
    }
    return true;
  }

  private isDefaultLocationRefEmpty() {
    return !this.ownerEdit.defaultLocationRef || !this.ownerEdit.defaultLocationRef.id;
  }

  public goBack() {
    this.inventorySystemContactEditable = false;
    this.navigationService.navigateToState(RouteConstants.INVENTORY_SYSTEMS, true);
  }

  public editInventorySystemButtonClicked() {
    this.ownerEdit = this.utilService.deepCopy(this.locationService.selectedInventorySystem);
    this.isViewingInventorySystem = false;
    this.isAddingInventorySystem = false;
    this.isEditingInventorySystem = true;
    this.handleDisplayMode();
  }

  public cancelInventorySystemButtonClicked() {
    this.isViewingInventorySystem = true;
    this.isAddingInventorySystem = false;
    this.isEditingInventorySystem = false;
    this.handleDisplayMode();
  }

  public savedInventorySystemButtonClicked() {
    if (this.isFormValid(this.editInventoryOwnersForm) && this.defaultLocationValid()) {
      this.locationService.setMobilePhone(this.ownerEdit, this.mobilePhone);
      this.locationService.setWorkPhone(this.ownerEdit, this.workPhone);
      this.ownerEdit.valuationMethod = this.VALUATION_METHOD;
      if (!this.utilService.isNullOrEmpty(this.ownerEdit.id)) {
        this.locationService.updateInventorySystem(this.ownerEdit)
          .pipe(takeUntil(this.destroy$))
          .subscribe(result => {
            this.updateResult(result);
            // this.saveDefaultLocation();
            this.viewingMode();
            this.handleDisplayMode();
          });
      } else {
        const createStorageLocations = this.ownerEdit.materialOwnershipType === EStockOwnership.LOGISTICS;
        this.locationApiService.createInventorySystem(createStorageLocations, this.ownerEdit)
          .pipe(takeUntil(this.destroy$))
          .subscribe(result => {
            this.updateResult(result);
            this.viewingMode();
            this.handleDisplayMode();
          });
      }
    }
  }

  private updateResult(inventorySystem: InventorySystem) {
    this.locationService.selectedInventorySystem = this.utilService.deepCopy(inventorySystem);
    this.notificationService.successMsg('Inventory Owner ' + this.locationService.selectedInventorySystem.name + ' has been saved');
    this.inventorySystemDetailsEditable = false;
  }


  public getStorageAreasAndLocationsAssociatedWithSelectedOwner() {

    // initialize all the variables we will be using
    this.storageAreasAssociatedWithSelectedOwner = [];
    this.storageAreaNamesAssociatedWithSelectedOwner = [];
    this.updatedDefaultStorageAreaRef = new InventoryStorageLocationRef();
    this.locationNamesAssociatedWithSelectedOwner = [];
    this.attemptedToRetrieveLocationNames = false;

    // initialize these values used to set new default Storage Area/Location
    // this.updatedDefaultLocationRef = this.inventoryService.selectedOwner.defaultLocationRef;
    // this.updatedDefaultStorageAreaRef = this.inventoryService.selectedOwner.defaultLocationRef.storageAreaRef;

    // get the storage areas associated with the selected owner's id
    this.loadingStorageAreas = true;
    this.locationApiService.getStorageLocationsByOrgId(this.locationService.selectedInventorySystem.id).pipe(
      tap(() => {
        this.loadingStorageAreas = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((storageAreas: InventoryStorageLocation[]) => {
      this.storageAreasAssociatedWithSelectedOwner = this.utilService.sortByName(storageAreas, 'name');

      // build storageAreaNamesAssociatedWithSelectedOwner which we need for select dropdown
      for (let i = 0; i < this.storageAreasAssociatedWithSelectedOwner.length; i++) {
        this.storageAreaNamesAssociatedWithSelectedOwner[i] = this.storageAreasAssociatedWithSelectedOwner[i].name;
      }
    });

    // get the locations associated with the selected owner's current defaultLocationRef.storageAreaRef.id
    // this.getLocationsAssociatedWithSelectedOwner(this.inventoryService.selectedOwner.defaultLocationRef.storageAreaRef.id);
  }

  private getLocationsAssociatedWithSelectedOwner(defaultStorageAreaRefId: string) {
    this.locationNamesAssociatedWithSelectedOwner = [];
    this.loadingLocations = true;
    this.locationService.getStorageLocationsByParentId(defaultStorageAreaRefId).pipe(
      tap(() => {
        this.loadingLocations = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((locations: InventoryStorageLocation[]) => {
      this.attemptedToRetrieveLocationNames = true;
    });
  }

  public onOrgFound($event) {
    const orgFoundId = $event;
    if (orgFoundId) {
      this.organizationService.getOrganization(orgFoundId)
        .pipe(takeUntil(this.destroy$))
        .subscribe(org => {
          if (!this.locationService.selectedInventorySystem) {
            this.locationService.selectedInventorySystem = new InventorySystem();
          }
          this.locationService.selectedInventorySystem.nodeRef = this.organizationService.getOrganizationRefFromOrg(org);
          const orgRef: OrganizationRef = this.organizationService.getOrganizationRefFromOrg(org);
          this.ownerEdit.name = orgRef.name + ' - ' + orgRef.organizationIdentifier;
          this.ownerEdit.description = orgRef.name + ' - ' + orgRef.organizationIdentifier;
          this.ownerEdit.nodeRef = new OrganizationRef(orgRef);
          this.setOwnership(orgRef.id, true);
          this.ownerEdit.inventoryMethod = EInventoryMethod.ORDER_QTY;
          this.ownerEdit.defaultLocationRef = new InventoryStorageLocationRef();
          this.getParentSystemOpenLocationsByNodeId(this.ownerEdit.nodeRef.id);
          this.locationService.getInventorySystemByCurrentNodeId(orgFoundId).pipe(
            takeUntil(this.destroy$)
          ).subscribe(result => {
            if (result && result.id) {
              this.notificationService.errorMsgWithHtml(`An inventory System already exists for ${this.ownerEdit.name}`);
            }
          });
        });
    }
  }

  private setOwnership(nodeId: string, setOwnership: boolean) {
    if (this.inventorySystemContactEditable || this.isAddingInventorySystem || this.isEditingInventorySystem) {
      if (nodeId === null) {
        nodeId = this.locationService.selectedInventorySystem.nodeRef.id;
      }
      forkJoin({
        dodOrganization: this.organizationService.isDoDOrganization(nodeId),
        hasParent: this.locationService.hasInventorySystemParent(nodeId)
      }).pipe(takeUntil(this.destroy$))
        .subscribe(({dodOrganization, hasParent}) => {
          this.isDoDOwnership = dodOrganization;
          this.hasParentInventorySystem = hasParent;
          if (setOwnership) {
            this.ownerEdit.materialOwnershipType = this.hasParentInventorySystem ? EStockOwnership.CUSTOMER : EStockOwnership.LOGISTICS;
          }
          this.setOwnershipSelections();
        });
    }
  }

  private setOwnershipSelections() {
    if (this.isDoDOwnership && this.hasParentInventorySystem) {
      this.stockOwnershipTypes = this.allStockOwnershipTypes.filter(e => e !== EStockOwnership.LOGISTICS);
    } else {
      this.stockOwnershipTypes = this.allStockOwnershipTypes;
    }
  }

  private viewingMode() {
    this.isEditingInventorySystemContact = false;
    this.isEditingInvSysPickListLayout = false;
    this.isEditingInventorySystem = false;
    this.isAddingInventorySystem = false;
    this.isViewingInventorySystem = true;
  }

  private setPickListLayout() {
    if (!this.ownerEdit.pickListLayout) {
      this.ownerEdit.pickListLayout = new PickListLayout();
      this.setOrderEnabledByBreak();
    } else if (!this.ownerEdit.pickListLayout.breakBy) {
      this.setOrderEnabledByBreak();
    } else if (this.ownerEdit.pickListLayout.breakBy === 'Location') {
      this.sortCollection[0] = this.locationSortCollection;
      this.sortCollection[1] = this.locationSortCollection;
      this.sortCollection[2] = this.locationSortCollection;
      this.setOrderEnabledByBreak();
    } else if (this.ownerEdit.pickListLayout.breakBy === 'Customer') {
      this.sortCollection[0] = this.customerSortCollection;
      this.sortCollection[1] = this.customerSortCollection;
      this.sortCollection[2] = this.customerSortCollection;
      this.setOrderEnabledByBreak();
    }

    if (this.ownerEdit.pickListLayout.sortPrimary && this.ownerEdit.pickListLayout.breakBy &&
        !this.ownerEdit.pickListLayout.sortSecondary) {
        this.sortCollection[1] = this.sortCollection[0].filter(f => f !== this.ownerEdit.pickListLayout.sortPrimary);
        this.sortCollection[2] = this.sortCollection[0].filter(f => f !== this.ownerEdit.pickListLayout.sortPrimary);
        this.sortEnabled = [true, true, false];
    }

    if (this.ownerEdit.pickListLayout.sortPrimary && this.ownerEdit.pickListLayout.breakBy
      && this.ownerEdit.pickListLayout.sortSecondary) {
      this.sortCollection[1] = this.sortCollection[0].filter(f => f !== this.ownerEdit.pickListLayout.sortPrimary);
      this.sortCollection[2] = this.sortCollection[0].filter(f => f !== this.ownerEdit.pickListLayout.sortPrimary &&
                 f !== this.ownerEdit.pickListLayout.sortSecondary);
      this.sortEnabled = [true, true, true];
    }
  }

  private setOrderEnabledByBreak() {
    if (!this.ownerEdit.pickListLayout.breakBy) {
      this.sortEnabled = [false, false, false];
      this.sortCollection = [];
    } else if (this.ownerEdit.pickListLayout.breakBy) {
      this.sortEnabled = [true, false, false];
    }
  }

  private setOrderEnabledByOrder() {
    if (this.ownerEdit.pickListLayout.sortPrimary && !this.ownerEdit.pickListLayout.sortSecondary) {
      this.sortEnabled = [true, true, false];
    } else if (this.ownerEdit.pickListLayout.sortPrimary && this.ownerEdit.pickListLayout.sortSecondary) {
      this.sortEnabled = [true, true, true];
    }
  }

  public sortValueChanged(field: string) {
    this.setOrderEnabledByOrder();
    if (field === 'primary') {
      this.sortCollection[1] = this.utilService.deepCopy(this.sortCollection[0]);
      this.sortCollection[2] = this.utilService.deepCopy(this.sortCollection[0]);
      if (this.ownerEdit.pickListLayout.sortPrimary) {
        this.sortCollection[1] = this.sortCollection[0].filter(f => f !== this.ownerEdit.pickListLayout.sortPrimary);
        this.sortCollection[2] = this.sortCollection[0].filter(f => f !== this.ownerEdit.pickListLayout.sortPrimary);
        this.ownerEdit.pickListLayout.sortSecondary = '';
        this.ownerEdit.pickListLayout.sortTertiary = '';
        this.changeDetectorRef.detectChanges();
      }
      this.sortEnabled = [true, true, false];
    } else if (field === 'secondary') {
      this.sortCollection[2] = this.utilService.deepCopy(this.sortCollection[0]);
      if (this.ownerEdit.pickListLayout.sortSecondary) {
        this.sortCollection[2] = this.sortCollection[0].filter(f => f !== this.ownerEdit.pickListLayout.sortPrimary && f !== this.ownerEdit.pickListLayout.sortSecondary);
        this.ownerEdit.pickListLayout.sortTertiary = '';
      }
      this.sortEnabled = [true, true, true];
    }
  }

  public breakValueChanged() {
    this.ownerEdit.pickListLayout.sortPrimary = '';
    this.ownerEdit.pickListLayout.sortSecondary = '';
    this.ownerEdit.pickListLayout.sortTertiary = '';
    this.changeDetectorRef.detectChanges();
    this.setPickListLayout();
  }

  public cancelInvSystemPickListLayoutButtonClicked() {
    this.viewingMode();
    this.handleDisplayMode();
  }

  public editInvSystemPickListLayoutButtonClicked(){
    this.ownerEdit = this.utilService.deepCopy(this.locationService.selectedInventorySystem);
    this.isEditingInvSysPickListLayout = true;
    this.handleDisplayMode();
    this.setPickListLayout();
  }

  public saveInventorySystemPickListLayout() {
    if (this.isFormValid(this.editPickListLayoutForm)) {
      this.locationService.setMobilePhone(this.ownerEdit, this.mobilePhone);
      this.locationService.setWorkPhone(this.ownerEdit, this.workPhone);
      this.ownerEdit.valuationMethod = this.VALUATION_METHOD;
        this.locationService.updateInventorySystem(this.ownerEdit)
          .pipe(takeUntil(this.destroy$))
          .subscribe(result => {
            this.updateResult(result);
            this.invSystemPickListLayoutEditable = false;
            this.viewingMode();
            this.handleDisplayMode();
          });
    }
  }
}
