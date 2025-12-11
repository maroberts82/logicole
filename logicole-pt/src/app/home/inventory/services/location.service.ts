import {Injectable} from '@angular/core';
import {LocationApiService} from './location-api.service';
import {InventorySystem} from '../models/inv-system.model';
import {LcNodeTree, PhoneNumber} from '@lc-app-models';
import {InventoryStorageLocation} from '../models/inventory-storage-location.model';
import {UtilService} from '../../../services/util.service';
import {BehaviorSubject, Observable, Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {TreeNode} from '@circlon/angular-tree-component';
import {InventorySystemRef} from '../models/inv-system-ref.model';
import {InvLocationTypeRef} from '../models/inv-location-type-ref.model';
import {RouteConstants} from '@lc-constants/*';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchInput} from '../../../models/search-input.model';

@Injectable({
  providedIn: 'root'
})
export class LocationService {


  public inventorySystems: InventorySystem[] = [];
  public selectedInventorySystem: InventorySystem = new InventorySystem();
  // This is to populate the dropdown on the fulfillment pages
  public selectedInventorySystemId: string;
  public locationTypeRefs: InvLocationTypeRef[] = [];

  // public currentInventorySystemsSearchResults: InventorySystem[] = [];
  public selectedStorageLocation: InventoryStorageLocation;
  public storageLocationCopy: InventoryStorageLocation;
  public locationParentId: string = '';
  private currentSearchInput: string = '';

  public currentLocationManagementTreeData: Array<LcNodeTree<InventoryStorageLocation>> = [];

  public refreshInventorySystemsDataRequired$ = new BehaviorSubject<boolean>(false);

  public storageLocationEdit: boolean;
  public storageLocationAdd: boolean;
  public locationAddedOrUpdated: boolean = false;
  public isSublocation: boolean;
  public showSubButton = false;
  public listOfStorageLocationsForCreation: InventoryStorageLocation[] = [];
  public listOfStorageLocationsForEdit: InventoryStorageLocation[] = [];
  private currentSearchOrgId: string = '';

 // public isManagingSystemRefReadOnly: boolean = true;

  public isRootNode: boolean = false;

  public refreshStorageLocations$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  protected destroy$: Subject<boolean> = new Subject<boolean>();
  public storageLocationAdd$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);


  constructor(private locationApiService: LocationApiService,
              private navigationService: StateNavigationService,
              private utilService: UtilService,
              private notificationService: NotificationService,
              private logger: LoggerService) { }


  public setSelectedSystem(inventorySystem: InventorySystem) {
    this.selectedInventorySystem = inventorySystem;
  }

  public setSelectedStorageLocation(value: InventoryStorageLocation) {
    this.selectedStorageLocation = value;
  }

  public setCurrentSearchOrgId(value: string) {
    this.currentSearchOrgId = value;
  }


  public getCurrentSearchOrgId(): string {
    return this.currentSearchOrgId;
  }

  public getSelectedStorageLocation(): InventoryStorageLocation {
    return this.selectedStorageLocation;
  }


  public getInventorySystemSearchResultsAndAggregations(searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.locationApiService.getInventorySystemsSearchResults(searchInput);
  }

  public setSelectedInventorySystem(value: InventorySystem) {
    this.selectedInventorySystem = value;
  }

  public setCurrentSearchInput(value: string) {
    this.currentSearchInput = value;
  }

  public getInventorySystems(): Observable<Array<InventorySystem>> {
    return this.locationApiService.getInventorySystems()
      .pipe(tap(result => {
        this.processInventorySystems(result);
        return result;
      }, (error) => {
        this.notificationService.errorMsg('There was a problem retrieving inventory systems.', 'Error Message', {positionClass: 'toast-top-center'});
        this.inventorySystems = [];
        return [];
      }));
  }

  public processInventorySystems(currentInventorySystems: InventorySystem[]) {
    if (currentInventorySystems && currentInventorySystems.length > 0) {
      this.inventorySystems = currentInventorySystems;
      this.getExportableData();

      // This is to populate the dropdown on the fulfillment pages
      if (!this.selectedInventorySystemId) {
        this.selectedInventorySystemId = this.inventorySystems[0].id;
      }
    }
  }

  public getInventorySystemById(inventorySystemId: string) {
    return this.locationApiService.getInventorySystemById(inventorySystemId);
  }

  public getInventorySystemByNodeId(nodeId: string) {
    return this.locationApiService.getInventorySystemByNodeId(nodeId);
  }

  public getParentSystemOpenLocationsByNodeId(nodeId: string): Observable<InventoryStorageLocation[]> {
    return this.locationApiService.getParentSystemOpenLocationsByNodeId(nodeId);
  }

  public updateInventorySystem(inventorySystem: InventorySystem) {
    return this.locationApiService.updateInventorySystem(inventorySystem);
  }

  public getStorageLocationsByParentId(parentId: string) {
    return this.locationApiService.getStorageLocationsByParentId(parentId);
  }

  public hasInventorySystemParent(inventorySystemId: string) {
    return this.locationApiService.hasInventorySystemParent(inventorySystemId);
  }

  public getInventorySystemByCurrentNodeId(currentOrgId: string): Observable<InventorySystem> {
    return this.locationApiService.getInventorySystemByCurrentNodeId(currentOrgId);
  }

  public getInventorySystem(inventorySystemId: string): Observable<InventorySystem> {
    return this.locationApiService.getInventorySystemById(inventorySystemId);
  }


  public saveStorageLocation(storageLocation: InventoryStorageLocation) {
    return this.locationApiService.saveStorageLocation(storageLocation);
  }

  public saveStorageLocationInfo(storageLocation: InventoryStorageLocation) {
    return this.locationApiService.saveStorageLocationInfo(storageLocation);
  }

  public getStorageLocationsByOrgId(nodeId: string) {
    return this.locationApiService.getStorageLocationsByOrgId(nodeId);
  }

  public retrieveLocationTypes() {
    return this.locationApiService.getLocationTypeRefs().subscribe(result => {
      this.locationTypeRefs = result;
    }, (error) => {
      this.locationTypeRefs = [];
    });
  }

  public getMobilePhone(inventorySystem: InventorySystem) {
    return this.getPhoneNumber(inventorySystem, 'MOBILE');
  }

  public getWorkPhone(inventorySystem: InventorySystem) {
    return this.getPhoneNumber(inventorySystem, 'WORK');
  }

  private getPhoneNumber(inventorySystem: InventorySystem, type: string) {
    let phoneNumber = null;
    if (inventorySystem && inventorySystem.pointOfContact && inventorySystem.pointOfContact.phoneNumbers && inventorySystem.pointOfContact.phoneNumbers.length > 0) {
      for (let i = 0; i < inventorySystem.pointOfContact.phoneNumbers.length; i++) {
        if (inventorySystem.pointOfContact.phoneNumbers[i].phoneNumberType === type) {
          phoneNumber = inventorySystem.pointOfContact.phoneNumbers[i].value;
          break;
        }
      }
    }
    return phoneNumber;
  }

  public setMobilePhone(inventorySystem: InventorySystem, phoneNumber: string) {
    this.setPhoneNumber(inventorySystem, 'MOBILE', phoneNumber);
  }

  public setWorkPhone(inventorySystem: InventorySystem, phoneNumber: string) {
    this.setPhoneNumber(inventorySystem, 'WORK', phoneNumber);
  }

  private setPhoneNumber(owner: InventorySystem, type: string, phoneNumber: string) {
    if (owner && owner.pointOfContact) {
      const existingPhoneNumber = owner.pointOfContact.phoneNumbers.filter(f => f.phoneNumberType === type)[0];
      if (existingPhoneNumber) {
        existingPhoneNumber.value = phoneNumber;
      } else {
        const number: PhoneNumber = {value: phoneNumber, phoneNumberType: type};
        owner.pointOfContact.phoneNumbers.push(number);
      }
    }
  }

  public getStorageLocationMobilePhone(storageLocation: InventoryStorageLocation) {
    return this.getStorageLocationPhoneNumber(storageLocation, 'MOBILE');
  }

  public getStorageLocationWorkPhone(storageLocation: InventoryStorageLocation) {
    return this.getStorageLocationPhoneNumber(storageLocation, 'WORK');
  }

  private getStorageLocationPhoneNumber(storageLocation: InventoryStorageLocation, type: string) {
    let phoneNumber = null;
    if (storageLocation && storageLocation.pointOfContact && storageLocation.pointOfContact.phoneNumbers && storageLocation.pointOfContact.phoneNumbers.length > 0) {
      for (let i = 0; i < storageLocation.pointOfContact.phoneNumbers.length; i++) {
        if (storageLocation.pointOfContact.phoneNumbers[i].phoneNumberType === type) {
          phoneNumber = storageLocation.pointOfContact.phoneNumbers[i].value;
          break;
        }
      }
    }
    return phoneNumber;
  }

  public setStorageLocationMobilePhone(storageLocation: InventoryStorageLocation, phoneNumber: string) {
    this.setStorageLocationPhoneNumber(storageLocation, 'MOBILE', phoneNumber);
  }

  public setStorageLocationWorkPhone(storageLocation: InventoryStorageLocation, phoneNumber: string) {
    this.setStorageLocationPhoneNumber(storageLocation, 'WORK', phoneNumber);
  }

  private setStorageLocationPhoneNumber(storageLocation: InventoryStorageLocation, type: string, phoneNumber: string) {
    let foundAndReplaced: boolean = false;
    if (storageLocation && storageLocation.pointOfContact && storageLocation.pointOfContact.phoneNumbers) {
      if (storageLocation.pointOfContact.phoneNumbers.length > 0) {
        for (let i = 0; i < storageLocation.pointOfContact.phoneNumbers.length; i++) {
          if (storageLocation.pointOfContact.phoneNumbers[i].phoneNumberType === type) {
            storageLocation.pointOfContact.phoneNumbers[i].value = phoneNumber;
            foundAndReplaced = true;
            break;
          }
        }
      }
      if (!foundAndReplaced) {
        const phoneNumberEntry: PhoneNumber = new PhoneNumber();
        phoneNumberEntry.value = phoneNumber;
        phoneNumberEntry.phoneNumberType = type;
        storageLocation.pointOfContact.phoneNumbers.push(phoneNumberEntry);
      }
    }
  }

  public getExportableData(): void {
    if (this.inventorySystems) {
      for (const inventorySystem of this.inventorySystems) {
        inventorySystem.isRecordActiveFormatted = this.utilService.getActiveFormatted(inventorySystem.isActive);
        inventorySystem.allContactInfo = '';
        if (inventorySystem.pointOfContact) {

          if (inventorySystem.pointOfContact.title) {
            inventorySystem.allContactInfo += inventorySystem.pointOfContact.title + ' ';
          }
          if (inventorySystem.pointOfContact.firstName) {
            inventorySystem.allContactInfo += inventorySystem.pointOfContact.firstName + ' ';
          }
          if (inventorySystem.pointOfContact.lastName) {
            inventorySystem.allContactInfo += inventorySystem.pointOfContact.lastName + ' ';
          }
          if (inventorySystem.pointOfContact.dutyTitle) {
            inventorySystem.allContactInfo += ' - ' + inventorySystem.pointOfContact.dutyTitle + ' ';
          }
          if (inventorySystem.pointOfContact.email) {
            inventorySystem.allContactInfo += inventorySystem.pointOfContact.email + ' ';
          }
          if (inventorySystem.pointOfContact.website) {
            inventorySystem.allContactInfo += inventorySystem.pointOfContact.website + ' ';
          }
        }
        const workPhone: string = this.getWorkPhone(inventorySystem);
        if (workPhone) {
          inventorySystem.allContactInfo += '(work) ' + workPhone + ' ';
        }
        const mobilePhone: string = this.getMobilePhone(inventorySystem);
        if (mobilePhone) {
          inventorySystem.allContactInfo += '(mobile) ' + mobilePhone + ' ';
        }
      }
    }
  }

  public getStorageLocationById(storageLocationId: string) {
    return this.locationApiService.getStorageLocationById(storageLocationId);
  }

  public setStorageLocationCopy(newItem: boolean) {
    if (newItem) {
      this.storageLocationCopy = new InventoryStorageLocation();
      this.storageLocationAdd = true;
      this.storageLocationEdit = false;
    } else {
      this.storageLocationCopy = this.utilService.deepCopy(this.selectedStorageLocation);
      this.storageLocationCopy.pointOfContact.selectedMobilePhone = '';
      this.storageLocationCopy.pointOfContact.selectedWorkPhone = '';

      if (this.storageLocationCopy.pointOfContact
          && this.storageLocationCopy.pointOfContact.phoneNumbers && this.storageLocationCopy.pointOfContact.phoneNumbers.length > 0) {
        for (let i = 0; i < this.storageLocationCopy.pointOfContact.phoneNumbers.length; i++) {
          if (this.storageLocationCopy.pointOfContact.phoneNumbers[i].phoneNumberType === 'MOBILE') {
              this.storageLocationCopy.pointOfContact.selectedMobilePhone = this.storageLocationCopy.pointOfContact.phoneNumbers[i].value;
          }
          if (this.storageLocationCopy.pointOfContact.phoneNumbers[i].phoneNumberType === 'WORK') {
              this.storageLocationCopy.pointOfContact.selectedWorkPhone = this.storageLocationCopy.pointOfContact.phoneNumbers[i].value;
          }
        }
      }
      this.storageLocationAdd = false;
      this.storageLocationEdit = true;
    }
  }

  public getStorageLocationRefsByParentId(parentId: string) {
    return this.locationApiService.getStorageLocationRefsByParentId(parentId);
  }

  public getInventorySystemsStorageLocationTrees() {
    return this.locationApiService.getInventorySystemsStorageLocationTrees();
  }

  public getInventoryStorageLocationTree(inventorySystemId: string) {
    return this.locationApiService.getInventoryStorageLocationTree(inventorySystemId);
  }

  public getInventoryTreeChildren(node: TreeNode) {
    return this.locationApiService.getInventoryTreeChildren(node.id);
  }

  public getCurrentUserInventorySystem() {
    return this.locationApiService.getCurrentUserInventorySystem();
  }

  public getCurrentUserRootStorageLocation() {
    return this.locationApiService.getCurrentUserRootStorageLocation();
  }

  public lockStorageLocation(storageLocationId: string) {
    return this.locationApiService.lockStorageLocation(storageLocationId).toPromise().then(result => {
      return result;
    }, (error) => {
      this.notificationService.errorMsg('There was a problem locking the storage location.',
        'Error Message', {positionClass: 'toast-top-center'});
      return;
    });
  }

  public unlockStorageLocation(storageLocationId: string) {
    return this.locationApiService.unlockStorageLocation(storageLocationId).toPromise().then(result => {
      return result;
    }, (error) => {
      this.notificationService.errorMsg('There was a problem unlocking the storage location.',
        'Error Message', {positionClass: 'toast-top-center'});
      return;
    });
  }

  public getDescendantInventorySystemRefs(parentNodeId: string) {
    return this.locationApiService.getDescendantInventorySystemRefs(parentNodeId);
  }

  public getInventorySystemParent(inventorySystemId: string): Observable<InventorySystemRef> {
    return this.locationApiService.getInventorySystemParent(inventorySystemId);
  }

  public createStorageLocation(storageLocation: InventoryStorageLocation) {
    return this.locationApiService.createStorageLocation(storageLocation);
  }

  public setFirstInventorySystemId() {
    if (this.inventorySystems && this.inventorySystems.length > 0) {
      this.selectedInventorySystemId = this.inventorySystems[0].id;
    } else {
      this.selectedInventorySystemId = null;
    }
  }

  public setIsRootNode(value: boolean) {
    this.isRootNode = value;
  }

  public updateStorageLocation() {
    this.setStorageLocationMobilePhone(this.storageLocationCopy, this.storageLocationCopy.pointOfContact.selectedMobilePhone);
    this.setStorageLocationWorkPhone(this.storageLocationCopy, this.storageLocationCopy.pointOfContact.selectedWorkPhone);

    if (this.storageLocationAdd) {
      this.storageLocationCopy.parentId = this.selectedStorageLocation.id;
      // this.savingStorageLocation = true;
     /* if ((!this.utilService.isNullOrUndefined(this.storageLocationCopy.building)) ||
        (!this.utilService.isNullOrUndefined(this.storageLocationCopy.room))) {
        this.storageLocationCopy.allowItemStorage = false;
      } */
      this.createStorageLocation(this.storageLocationCopy).pipe(
        tap(() => {
          // this.savingStorageLocation = false;
        }),
        takeUntil(this.destroy$)
      ).subscribe((result: InventoryStorageLocation) => {
        this.selectedStorageLocation = result;
        this.locationParentId = this.selectedStorageLocation.id;
       // this.locationLevels = (result.hierarchy.split('/').length - 1);
        this.listOfStorageLocationsForCreation.push(result);
        this.notificationService.successMsg('The new Storage Location has been created');
        if (this.isSublocation) {
          this.storageLocationAdd = true;
        } else {
          this.storageLocationAdd = false;
        }
        // Refresh the tree and navigate back to Inventory Management
        // this.isTreeLoading = true;
        this.getInventorySystemsStorageLocationTrees().pipe(
          tap(() => {
            this.locationAddedOrUpdated = true;
          }),
          takeUntil(this.destroy$)
        ).subscribe((result: Array<LcNodeTree<InventoryStorageLocation>>) => {
          this.currentLocationManagementTreeData = result;
          this.storageLocationEdit = false;
          this.storageLocationAdd$.next(true);
        });
      });

    } else {
      // just saving an edited storage area
      // this.savingStorageLocation = true;
     /* if ((!this.utilService.isNullOrUndefined(this.selectedStorageLocation.building)) ||
        (!this.utilService.isNullOrUndefined(this.selectedStorageLocation.room))) {
        this.storageLocationCopy.allowItemStorage = false;
      } */
      this.saveStorageLocation(this.storageLocationCopy).pipe(
        tap(() => {
          this.locationAddedOrUpdated = true;
        }),
        takeUntil(this.destroy$)
      ).subscribe((result: InventoryStorageLocation) => {
        this.storageLocationEdit = false;
        this.storageLocationAdd = false;
        this.selectedStorageLocation = result;
      });
    }
  }

  public setShowSubLocationButton (value: boolean) {
    this.showSubButton = value;
  }

  public locationNameExists (name: string): boolean {
    let exists: boolean = false;
    if (this.storageLocationAdd) {
      for (const location of this.listOfStorageLocationsForCreation) {
        if (location.name.toLowerCase() === name.toLowerCase()) {
          exists = true;
          break;
        }
      }
    } else if (this.storageLocationEdit) {
      for (const location of this.listOfStorageLocationsForEdit) {
        if (location.name.toLowerCase() === name.toLowerCase() && name.toLowerCase() !== this.selectedStorageLocation.name.toLowerCase()) {
          exists = true;
          break;
        }
      }
    }
    return exists;
  }

}
