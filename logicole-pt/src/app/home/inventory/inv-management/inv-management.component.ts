import {Component, EventEmitter, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {DmlesSimpleTreeService} from '@lc-common-components';
import {LcNodeTree} from '@lc-app-models';
import {InventoryService} from '../services/inventory.service';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {LcTreeComponent} from '../../../common-components/tree/lc-tree.component';
import {TreeNode} from '@circlon/angular-tree-component';
import {InventoryStorageLocation} from '../models/inventory-storage-location.model';
import {UtilService} from '../../../services/util.service';
import {LocationService} from '../services/location.service';
import {PlanningService} from '../services/planning.service';
import {ElementConstants, RouteConstants} from '../../../constants';
import {PermissionService} from '../../../services/permission.service';

@Component({
  selector: 'lc-inv-management',
  templateUrl: './inv-management.component.html'
})
export class InvManagementComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public nodeChildrenLoading: boolean = false;
  private userOrganizationId: string;
  public isTreeLoading: boolean = false;
  public preSelectionIds: Array<string> = [];

  public isRootLocation = false;
  public isStorageLocation = false;
  public editStorageLocation: string = ElementConstants.INVENTORY_STORAGE_LOCATION_EDIT;
  public createStorageLocation: string = ElementConstants.INVENTORY_STORAGE_LOCATION_CREATE;
  public canCreateStorageLocation: boolean = false;
  public canEditStorageLocation: boolean = false;

  private LOCATION_HEADER: string = 'Location Details';
  private SYSTEM_HEADER: string = 'Customer';
  public locationHeader: string = this.LOCATION_HEADER;
  public managingColumnsNumber: number = 4;
  public storageLocationFound = '';
  public rootLocationForRefresh: LcNodeTree<InventoryStorageLocation>;

  @ViewChild('inventoryTreeComponent') public inventoryTreeComponent: LcTreeComponent<InventoryStorageLocation>;


  constructor(private logger: LoggerService,
              private loginService: LoginService,
              public simpleTreeService: DmlesSimpleTreeService<InventoryStorageLocation>,
              public inventoryService: InventoryService,
              public locationService: LocationService,
              public planningService: PlanningService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService) {
    this.simpleTreeService.onExpandedCB = this.onItemExpanded.bind(this);
    this.simpleTreeService.onGetChildrenCB = this.onGetChildren.bind(this);

    this.simpleTreeService.nodeClicked
      .pipe(takeUntil(this.destroy$))
      .subscribe(value => {
        if (value) {
          this.onItemSelected(value);
        }
      });
  }

  public ngOnInit() {
    // this.inventoryService.addingNewSystem = false;
    if (this.permissionService.checkElements(this.createStorageLocation)) {
      this.canCreateStorageLocation = true;
    }
    if ( this.permissionService.checkElements(this.editStorageLocation)) {
      this.canEditStorageLocation = true;
    }
    this.userOrganizationId = this.loginService.getCurrentUser().profile.currentNodeRef.id;
    this.storageLocationFound = '';
    this.simpleTreeService.treeFilter = '';
    this.locationService.isRootNode = false;
    this.locationService.locationAddedOrUpdated = false;
    this.locationService.storageLocationAdd = false;
    this.locationService.storageLocationEdit = false;
    this.tableSetup(this.userOrganizationId);
    this.subscribeToRefresh();
    // this.inventoryService.selectedStorageLocation.managingInventorySystemRefs
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private tableSetup(id: string) {
    this.userOrganizationId = id;
    this.getTreeData(true);
  }

  private getTreeData(onInit: boolean) {
    this.isTreeLoading = true;
    this.locationService.getInventorySystemsStorageLocationTrees().pipe(
      tap(() => {
        this.isTreeLoading = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((result) => {
      this.locationService.currentLocationManagementTreeData = result;
      this.simpleTreeService.setDataLoaded(result);
      if (onInit) {
        this.loadCurrentUserRootLocation(result);
      }

    });
  }

  private loadCurrentUserRootLocation(data: Array<LcNodeTree<InventoryStorageLocation>>) {
    const rootLocation = data !== null ? data[0] : null;
    if (rootLocation !== undefined && rootLocation !== null) {
      this.rootLocationForRefresh = rootLocation;
      this.locationService.setSelectedStorageLocation(rootLocation.data);
      this.setStorageLocationDetail(rootLocation.id);
    }
  }

  public onItemSelected(row: LcNodeTree<InventoryStorageLocation>): void {
    if (row != null) {
      this.loadNodeDetails(row);
    }
  }

  public loadNodeDetails(row) {
    this.setStorageLocationDetail(row.id);
    this.getInventoryRecordsByLocation(row);
  }


  private setStorageLocationDetail(locationId) {
    this.isStorageLocation = true;
    this.locationService.getStorageLocationById(locationId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        // To make it so create button is not on the site node
       /* if (result.id === this.rootLocationForRefresh.id ) {
          this.locationService.setIsRootNode(true);
        } else {
          this.locationService.setIsRootNode(false);
        } */
        if (result.parentId === null) {
          this.locationHeader = this.SYSTEM_HEADER;
          this.isRootLocation = true;
        } else {
          this.locationHeader = this.LOCATION_HEADER;
          this.isRootLocation = false;

        }
        this.locationService.setSelectedStorageLocation(new InventoryStorageLocation(result));
      //  this.locationService.setSelectedStorageLocation(result);
      });
  }

  private getInventoryRecordsByLocation(row) {
    this.inventoryService.getInventoryRecordsByLocation(row.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        this.inventoryService.setInventoryRecordsAtSelectedLocation(result);
        /* this.planningService.hasReorderOrLevel(row.id, result)
          .pipe(takeUntil(this.destroy$))
          .subscribe(boolResult => {
            this.inventoryService.setReorderLevelBool(boolResult);
          }); */
      });
  }


  public goToCreateNewStorageLocation(): void {
    if (this.locationService.selectedStorageLocation !== null) {
      this.locationService.listOfStorageLocationsForCreation = [];
      this.locationService.getStorageLocationsByOrgId(this.locationService.selectedStorageLocation.inventorySystemRef.organizationId)
        .pipe(takeUntil(this.destroy$))
        .subscribe( result => {
          this.locationService.listOfStorageLocationsForCreation = result;
      });
     /* this.locationService.locationLevels = (this.locationService.selectedStorageLocation.hierarchy.split('/').length - 1);
      if (this.locationService.locationLevels === 2) {
        this.notificationService.errorMsg('The maximum number of sublocation hierarchy levels has been reached');
        this.navigationService.navigateTo(RouteConstants.INVENTORY_STORAGE_LOCATION_ADD_UPDATE);
      } else { */
        this.locationService.storageLocationCopy = this.locationService.selectedStorageLocation;
        this.locationService.setShowSubLocationButton(true);
        this.locationService.setStorageLocationCopy(true);
        this.navigationService.navigateTo(RouteConstants.INVENTORY_STORAGE_LOCATION_ADD_UPDATE);
      // }
    } else {
      this.notificationService.errorMsg('Parent Location Not Selected', 'Please select a parent location from the tree');
    }
  }

  public goToEditInventoryStorageLocation() {
    if (this.locationService.selectedStorageLocation.parentId !== null) {
      this.locationService.listOfStorageLocationsForEdit = [];
      this.locationService.getStorageLocationsByOrgId(this.locationService.selectedStorageLocation.inventorySystemRef.organizationId)
        .pipe(takeUntil(this.destroy$))
        .subscribe( result => {
          this.locationService.listOfStorageLocationsForEdit = result;
        });
      this.locationService.setShowSubLocationButton(false);
      this.locationService.setStorageLocationCopy(false);
      this.navigationService.navigateTo(RouteConstants.INVENTORY_STORAGE_LOCATION_ADD_UPDATE);
    }
  }

  public setStorageLocationTreeNode() {
    if (this.locationService.selectedStorageLocation !== null) {
      const locationId = this.locationService.selectedStorageLocation.id;
      this.inventoryTreeComponent.preSelectionIds.push(locationId);
      this.simpleTreeService.selectedNodeId = locationId;
      this.setStorageLocationDetail(locationId);
    }
  }


  public lockStorageLocation(lock: boolean): void {
    if (lock) {
      this.locationService.lockStorageLocation(this.locationService.getSelectedStorageLocation().id).then(result => {
        this.notificationService.successMsg('Storage Location successfully locked');
        this.locationService.setSelectedStorageLocation(result);
      }, error => {
        this.locationService.setSelectedStorageLocation(new InventoryStorageLocation());
        this.logger.error(`Error retrieving lockStorageLocation: ${error}`);
      });
    } else {
      this.locationService.unlockStorageLocation(this.locationService.getSelectedStorageLocation().id).then(result => {
        this.notificationService.successMsg('Storage Location successfully unlocked');
        this.locationService.setSelectedStorageLocation(result);
      }, error => {
        this.locationService.setSelectedStorageLocation(new InventoryStorageLocation());
        this.logger.error(`Error retrieving unlockStorageLocation: ${error}`);
      });
    }
  }


  // Leaving this for reference
  public startPhysicalInventory(): void {
    // this.logger.info('startPhysicalInventory()');
    // const invAudit: InvAudit = new InvAudit();
    //
    // invAudit.storageLocation = [];
    // invAudit.location = [];
    //
    // invAudit.countMethod = 'Manual'; // TODO: how do we determine which count method

    // if (this.isLocation) {
    //   InventoryStorageLocation location = this.inventoryService.getSelectedLocation();
    //   const locationRef: InventoryStorageLocationRef = InventoryStorageLocation.getRef(location.id, location.na)
    //   invAudit.location.push(locationRef);
    //   invAudit.storageLocation.push(locationRef.storageLocationRef);
    //   // Get owner details for location - get from storage Location
    //   this.inventoryService.getOwner(this.inventoryService.getSelectedLocation().invOwnerRef.id).then(invOwner => {
    //     invAudit.inventoryOwnerRef.id = invOwner.id;
    //     invAudit.inventoryOwnerRef.name = invOwner.name;
    //
    //     const notificationContact: Contact = new Contact(invOwner.pointOfContact);
    //     invAudit.supervisorPoc = new Contact(notificationContact);
    //     invAudit.researchSupervisorPoc = new Contact(notificationContact);
    //     invAudit.notificationContacts.push(notificationContact);
    //
    //     this.inventoryService.startPhysicalInventory(invAudit).then(result => {
    //       this.notificationService.successMsg('Physical Inventory successfully scheduled');
    //       this.inventoryAuditService.setSelectedAudit(result);
    //       this.inventoryAuditService.setCurrentInventoryOwner(invOwner);
    //       this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT_SCHEDULED_DETAILS);
    //     }, error => {
    //       this.logger.error(`Error scheduling Physical Inventory`);
    //     });
    //   });
    // } else {
    //   const storageLocationRef: InventoryStorageLocationRef = new InventoryStorageLocationRef(this.inventoryService.getSelectedStorageLocation());
    //   invAudit.storageLocation.push(storageLocationRef);
    //   // Get owner details for storage Location
    //   this.inventoryService.getOwner(this.inventoryService.getSelectedStorageLocation().invOwnerRef.id).then(invOwner => {
    //     invAudit.inventoryOwnerRef.id = invOwner.id;
    //     invAudit.inventoryOwnerRef.name = invOwner.name;
    //
    //     const notificationContact: Contact = new Contact(invOwner.pointOfContact);
    //     invAudit.supervisorPoc = new Contact(notificationContact);
    //     invAudit.researchSupervisorPoc = new Contact(notificationContact);
    //     invAudit.notificationContacts.push(notificationContact);
    //
    //     this.inventoryService.startPhysicalInventory(invAudit).then(result => {
    //       this.notificationService.successMsg('Physical Inventory successfully scheduled');
    //       this.inventoryAuditService.setSelectedAudit(result);
    //       this.inventoryAuditService.setCurrentInventoryOwner(invOwner);
    //       this.navigationService.navigateTo(RouteConstants.INVENTORY_AUDIT_SCHEDULED_DETAILS);
    //     }, error => {
    //       this.logger.error(`Error scheduling Physical Inventory`);
    //     });
    //   });
//    }
  }

  public onItemExpanded(row: LcNodeTree<InventoryStorageLocation>) {
    this.nodeChildrenLoading = true;
    if (row != null) {
      this.loadNodeDetails(row);
    }
  }

  public onGetChildren(node: TreeNode): any {
    return this.locationService.getInventoryTreeChildren(node);
  }


  public onRefresh(): void {
    this.storageLocationFound = '';
    this.inventoryTreeComponent.treeFilter = '';
    this.simpleTreeService.treeFilter = '';
    this.getTreeData(true);
    this.inventoryTreeComponent.collapseAll();
    if (this.locationService.selectedStorageLocation.id !== this.rootLocationForRefresh.id) {
       this.inventoryTreeComponent.treeRoot.treeModel.setFocusedNode(this.rootLocationForRefresh);
       this.inventoryTreeComponent.treeRoot.treeModel.getFocusedNode().mouseAction('click', this);
    }
  }

  public onAddUpdateRefresh(): void {
    this.getTreeData(false);
    this.setStorageLocationTreeNode();
  }


  private subscribeToRefresh(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.locationService.refreshStorageLocations$,
      this.onAddUpdateRefresh.bind(this));
  }

  // TODO convert this to finding locations?
  public onInventoryRecordsFound($event: string) {
    //   // TODO the current json data is not complete 09-20 Repurpose to find owners and storage locations?

    // if ($event) {
    //   this.simpleTreeService.treeFilter = null;
    //   this.notificationService.infoMsg(`Need to find the locations in the tree for location id(s) ${$event}`);
    //   this.tableSetup($event);
    // }
  }

  /* public canEditOrCreateCheck(location: InventoryStorageLocation): boolean {
    const currentUserProfileId = this.loginService.getCurrentUser().profile.currentNodeRef.id;
    let canEditOrCreate: boolean = false;
    let idExists: boolean = false;
    for (const system of location.managingInventorySystemRefs) {
      if (system.organizationId === currentUserProfileId) {
        idExists = true;
        break;
      }
    }

    if ((location.managingInventorySystemRefs.length === 0 || idExists) &&
      !this.locationService.isRootNode) {
        canEditOrCreate = true;
        this.locationService.setManagingSystemRefOnEdit(true);
    } else if (this.locationService.isRootNode)  {
      canEditOrCreate = true;
      this.locationService.setManagingSystemRefOnEdit(false);
    }

    return canEditOrCreate;
  } */

  public onStorageLocationNodeFound(event: string): string {
    if (!this.utilService.isNullOrUndefined(event)) {
      this.storageLocationFound = event;
    }
    return this.storageLocationFound;
  }


}
