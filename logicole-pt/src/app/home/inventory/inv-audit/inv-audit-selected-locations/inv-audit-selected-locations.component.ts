import {Component, Input, OnInit} from '@angular/core';
import {InvAuditsService} from '../services/inv-audits.service';
import {InvAuditStorageArea} from '../models/inv-audit-storage-area.model';
import {NotificationService} from '@lc-services/*';
import {InventoryStorageLocationRef} from '../../models/inventory-storage-location-ref.model';
import {InvItemLocation} from '../../models/inv-item-location.model';

@Component({
  selector: 'lc-inv-audit-selected-locations',
  templateUrl: './inv-audit-selected-locations.component.html',
  styles: []
})
export class InvAuditSelectedLocationsComponent implements OnInit {

  @Input() public auditType: string = 'DEFAULT';
  @Input() public storageArea: InvAuditStorageArea;
  @Input() public locationOptions: Array<any> = [];

  public locationsCopy: InventoryStorageLocationRef[] = [];

  public collapseLocation: boolean = false;
  public confirmingDelete: boolean = false;
  public isLocationFormEnabled: boolean = true;
  public locationSectionEditable: boolean = false;
  public loadingLocations = false;

  constructor(public invAuditsService: InvAuditsService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    if (this.auditType === 'COMPLETED' || this.auditType === 'CANCELLED') {
      this.isLocationFormEnabled = false;
    } else if (this.auditType === 'CREATE') {
      this.getLocations();
    }

    // this.logger.debug(`InvAuditSelectedLocationsComponent ngOnInit() - this.locationsCopy = ${JSON.stringify(this.locationsCopy)}`);
  }

  public addLocation() {
    if (!this.invAuditsService.selectedAudit.location) {
      this.clearLocations();
    }
    // TODO why add or insert an empty ref?
    if (this.invAuditsService.selectedAudit.location.length === 0) {
      const newLocation = new InventoryStorageLocationRef();
      this.invAuditsService.selectedAudit.location.push(newLocation);
    } else {
      const newLocation = new InventoryStorageLocationRef();
      this.invAuditsService.selectedAudit.location.unshift(newLocation);
    }
    this.verifyLocationForm();
  }

  public cancelLocationEdit() {
    // restore previous values
    this.invAuditsService.selectedAudit.location = [];
    for (let i = 0; i < this.locationsCopy.length; i++) {
      const newLocation = this.locationsCopy[i];
      this.invAuditsService.selectedAudit.location.push(newLocation);
    }
    this.locationSectionEditable = false;
  }

  public clearLocations() {
    this.invAuditsService.selectedAudit.location = [];
  }

  public getLocations() {
    this.locationsCopy = [];
    if (this.invAuditsService.selectedAudit) {
      if (this.invAuditsService.selectedAudit.location) {
        for (let i = 0; i < this.invAuditsService.selectedAudit.location.length; i++) {
          this.locationsCopy.push(this.invAuditsService.selectedAudit.location[i]);
        }
      } else {
        this.invAuditsService.selectedAudit.location = [];
      }

      if (this.invAuditsService.selectedAudit.location.length === 0) {
        this.locationSectionEditable = true;
        this.addLocation();
      }
    }
  }

  public goToLocationEditMode() {
    this.getLocations();
    this.locationSectionEditable = true;
  }

  public locationFormIsValid() {
    if (!this.invAuditsService.selectedAudit.location) {
      return false;
    }

    for (let i = 0; i < this.invAuditsService.selectedAudit.location.length; i++) {
      if (!this.invAuditsService.selectedAudit.location[i].name || this.invAuditsService.selectedAudit.location[i].name.length === 0) {
        return false;
      }
    }

    return true;
  }

  public removeLocation(itemToRemove: InventoryStorageLocationRef) {
    this.invAuditsService.selectedAudit.location.splice(this.invAuditsService.selectedAudit.location.indexOf(itemToRemove), 1);
  }

  public save() {
    if (this.locationFormIsValid()) {
      this.invAuditsService.saveAuditScopeInfo().then(result => {
        this.locationSectionEditable = false;
        this.notificationService.successMsg('The Physical Inventory Selected Locations information has been saved');
      });
    } else {
      this.notificationService.warningMsg('There was an issue saving the locations');
    }
  }

  public saveLocations() {
    this.loadingLocations = true;
    this.save();
  }

  public selectLocation(locationSelectId: string, index: number) {
    this.invAuditsService.selectedAudit.location[index] = this.invAuditsService.selectedLocationRefs[locationSelectId];
  }

  public verifyLocationForm() {
    return true;
  }
}
