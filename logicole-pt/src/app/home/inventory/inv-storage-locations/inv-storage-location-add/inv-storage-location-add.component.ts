import {Component, OnInit, OnDestroy, ViewChild} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from 'app/services/state-navigation.service';
import {InvStorageLocationInfoComponent} from '../inv-storage-location-info/inv-storage-location-info.component';
import {LocationService} from '../../services/location.service';
import {Transition} from '@uirouter/core';
import {InventoryService} from '../../services/inventory.service';
import {NotificationService} from '@lc-services/*';
import {takeUntil} from 'rxjs/operators';
import {InventoryStorageLocation} from '../../models/inventory-storage-location.model';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-inv-storage-location-add',
  templateUrl: './inv-storage-location-add.component.html',
  styles: []
})
export class InvStorageLocationAddComponent implements OnInit, OnDestroy  {

  @ViewChild(InvStorageLocationInfoComponent, {static: true}) public invStorageAreaInfoComponent: InvStorageLocationInfoComponent;

  public formTitle: string = '';
  public showSaveButton: boolean = true;
  public isSaveSubLoc: boolean = false;
  public fromItemDetails: boolean = false;

  protected destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private inventoryService: InventoryService,
              private transition: Transition,
              public locationService: LocationService) {
  }

  public ngOnInit() {
    this.formTitle = this.locationService.storageLocationAdd ? 'Create a new Location' : 'Edit Location';
    this.showSaveButton = true;
    if (this.transition.params()) {
      this.fromItemDetails = this.transition.params().fromItemDetails;
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }


  public goToInventoryManagement(): void {
    this.locationService.storageLocationEdit = false;
    this.locationService.storageLocationAdd = false;

    if (this.locationService.locationAddedOrUpdated) {
      this.locationService.refreshStorageLocations$.next(true);
    }
    this.navigationService.back();
  }

  public createNewStorageLocation(): void {
    if (this.locationService.selectedStorageLocation !== null) {
      this.locationService.setStorageLocationCopy(true);
      this.navigationService.navigateTo(RouteConstants.INVENTORY_STORAGE_LOCATION_ADD_UPDATE);
    } else {
      this.notificationService.errorMsg('Parent Location Not Selected', 'Please select a parent location from the tree');
    }
  }

  public createSubLocation(): void {
    if (this.locationService.storageLocationAdd) {
      this.locationService.isSublocation = true;
      this.isSaveSubLoc = true;
      if (!this.locationService.locationNameExists(this.locationService.storageLocationCopy.name)) {
        this.saveNewStorageArea();
        this.isSaveSubLoc = false;
      } else {
        this.notificationService.errorMsg('Storage location name already exists.');
        this.locationService.isSublocation = false;
        this.isSaveSubLoc = false;
      }
    }
  }

  public saveNewStorageArea(): void {
   /* if (this.locationService.locationLevels === 2) {
      this.notificationService.errorMsg('The maximum number of sublocation hierarchy levels has been reached');
      this.locationService.storageLocationCopy = this.locationService.selectedStorageLocation;
      this.showSubButton = false;
      this.showSaveButton = false;
      this.locationService.storageLocationAdd = false;
    } else { */
     if (this.locationService.storageLocationAdd) {
         if (!this.locationService.locationNameExists(this.locationService.storageLocationCopy.name)) {
            this.invStorageAreaInfoComponent.save();
           if (!this.isSaveSubLoc) {
             this.locationService.setShowSubLocationButton(false);
             this.locationService.isSublocation = false;
             this.showSaveButton = false;
           } else {
             if (this.locationService.isSublocation) {
               this.locationService.setShowSubLocationButton(true);
               this.showSaveButton = true;
               this.createNewStorageLocation();
             }
           }
         } else {
           this.notificationService.errorMsg('Storage location name already exists.');
         }
     } else if (this.locationService.storageLocationEdit) {
       if (!this.locationService.locationNameExists(this.locationService.storageLocationCopy.name)) {
         this.invStorageAreaInfoComponent.save();
         this.showSaveButton = false;
         this.locationService.setShowSubLocationButton(false);
       } else {
         this.notificationService.errorMsg('Storage location name already exists.');
       }
     }
  }
}
