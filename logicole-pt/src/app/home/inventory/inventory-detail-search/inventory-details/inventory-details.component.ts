import {ChangeDetectorRef, Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {LoggerService, LoginService, NotificationService} from '@lc-services/*';
import {StateService} from '@uirouter/angular';
import {forkJoin, Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';
import {InventorySystem} from '../../models/inv-system.model';
import {takeUntil, tap} from 'rxjs/operators';
import {PermissionService} from '../../../../services/permission.service';
import {OrganizationService} from '../../../organization/services/organization.service';
import {Contact, CurrentUserProfile, Organization, OrganizationRef} from '@lc-app-models';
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
import {transition} from '@angular/animations';


@Component({
  selector: 'lc-inventory-details',
  templateUrl: './inventory-details.component.html',
  styles: []
})
export class InventoryDetailsComponent implements OnInit, OnDestroy {

  @Input() public showBackButton: boolean = true;
  @Input() public initializePageState: boolean = true;
  private isDoDOwnership: boolean = false;
  private hasParentInventorySystem: boolean = false;

  public inventorySystemDetailsEditable: boolean = false;
  public inventorySystemContactEditable: boolean = false;
  public invSystemPickListLayoutEditable: boolean = false;
  public testEmail: string = 'me@me.mil';
  public ownerEdit: InventorySystem = new InventorySystem();
  protected destroy$: Subject<boolean> = new Subject<boolean>();
  public contactCollapsed: boolean = false;
  public pickListLayoutCollapsed: boolean = false;
  public hasEditInventoryOwnerPermission: boolean = true;
  public workPhone: string;
  public mobilePhone: string;
  public siteName: string;
  public loadingStorageAreas: boolean = false;
  public loadingLocations: boolean = false;
  private currentUser: CurrentUserProfile;
  private currentUserOrgId: string = '';

  public storageAreasAssociatedWithSelectedOwner: InventoryStorageLocation[] = [];
  public storageAreaNamesAssociatedWithSelectedOwner: string[] = [];
  public updatedDefaultStorageAreaRef: InventoryStorageLocationRef = null;

  public locationNamesAssociatedWithSelectedOwner: string[] = [];
  public attemptedToRetrieveLocationNames: boolean = false;
  public availableStorageLocations: InventoryStorageLocationRef[] = [];
  public orgId: string;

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

  private VALUATION_METHOD: EValuationMethod = EValuationMethod.NAC;

  private allInventoryMethodOptions = Object.values(EInventoryMethod);

  public inventoryMethodOptions: Array<EInventoryMethod>;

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
              private loginService: LoginService,
              private changeDetectorRef: ChangeDetectorRef) {
  }

  public ngOnInit() {
    if (this.initializePageState) {
      this.initializeIndicators();
    } else {
      this.setIndicators();
    }
    this.hasEditInventoryOwnerPermission = this.permissionService.checkElements(ElementConstants.INVENTORY_OWNER_EDIT);
    this.pullFreshInventorySystem();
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

  public pullFreshInventorySystem() {
    const currentUser: CurrentUserProfile = this.loginService.getCurrentUser();
    if (currentUser.profile.currentNodeRef && currentUser.profile.currentNodeRef.id) {
      this.loadingLocations = true;
      this.locationService.getInventorySystemByNodeId(currentUser.profile.currentNodeRef.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(result => {
          this.locationService.selectedInventorySystem = (result);
          this.ownerEdit = this.utilService.deepCopy(this.locationService.selectedInventorySystem);
          this.orgId = this.locationService.selectedInventorySystem.nodeRef.id;

          this.organizationService.getOrganizationDetails(this.orgId)
            .pipe(takeUntil(this.destroy$))
            .subscribe(
              data => {
                const orgDetail = new Organization(data);
                if (orgDetail.organizationTypeRef.name === 'Customer') {
                  this.organizationService.getOrganizationDetails(orgDetail.parentId)
                    .pipe(takeUntil(this.destroy$))
                    .subscribe(
                      data => {
                        const parentDetail = new Organization(data);
                        this.siteName = parentDetail.name;
                      },
                    );
                } else {
                  this.siteName = this.ownerEdit?.nodeRef.organizationIdentifier + ' ' + this.ownerEdit?.nodeRef.name;
                }
              },
            );

          this.workPhone = this.locationService.getWorkPhone(this.ownerEdit);
          this.mobilePhone = this.locationService.getMobilePhone(this.ownerEdit);
          this.handleContact();
          this.getParentSystemOpenLocationsByNodeId(this.ownerEdit.nodeRef.id);
          this.defaultLocationType();
          this.handleDisplayMode();
          this.inventoryMethodOptions = this.allInventoryMethodOptions;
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
    } else if (this.isEditingInventorySystemContact) {
      this.inventorySystemContactEditable = true;
      this.inventorySystemDetailsEditable = false;
    } else {
      this.inventorySystemContactEditable = true;
      this.inventorySystemDetailsEditable = true;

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
    if (this.ownerEdit.defaultLocationRef && (!this.ownerEdit.defaultLocationRef.locationTypeRef || !this.ownerEdit.defaultLocationRef.locationTypeRef.id)) {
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
    this.navigationService.navigateToState(RouteConstants.MY_DASHBOARD, true);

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

  private viewingMode() {
    this.isEditingInventorySystemContact = false;
    this.isEditingInventorySystem = false;
    this.isAddingInventorySystem = false;
    this.isViewingInventorySystem = true;
  }

}
