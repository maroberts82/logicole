import {Component, Input, OnInit} from '@angular/core';
import {InvAuditsService} from '../services/inv-audits.service';
import {NotificationService} from '@lc-services/*';
import {InventoryStorageLocationRef} from '../../models/inventory-storage-location-ref.model';
import { takeUntil } from 'rxjs/operators';
import { Subject } from 'rxjs';
import {LocationService} from '../../services/location.service';
import {InventorySystem} from '../../models/inv-system.model';

@Component({
  selector: 'lc-inv-audit-selected-storage-areas',
  templateUrl: './inv-audit-selected-storage-areas.component.html',
  styles: []
})
export class InvAuditSelectedStorageAreasComponent implements OnInit {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public auditType: string = 'DEFAULT';

  public gettingStorageAreas: boolean = false;

  public storageAreasCopy: InventoryStorageLocationRef[] = [];

  public storageAreaRefs = {};
  public storageAreaOptions: Array<any> = [];

  public collapseStorageArea: boolean = false;
  public confirmingDelete: boolean = false;
  public isStorageAreaFormEnabled: boolean = true;
  public storageAreaSectionEditable: boolean = false;
  public loadingStorageAreas = false;

  constructor(public invAuditsService: InvAuditsService,
              private locationService: LocationService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.getStorageAreas();

    this.gettingStorageAreas = true;
    this.locationService.getCurrentUserInventorySystem()
      .pipe(takeUntil(this.destroy$))
      .subscribe(system => {
        this.locationService.getStorageLocationRefsByParentId(system.id)
          .pipe(takeUntil(this.destroy$))
          .subscribe(result => {
            for (let i = 0; i < result.length; i ++) {
              const storageAreaOption = {text: result[i].name, value: result[i].id};
              this.storageAreaOptions.push(storageAreaOption);
              this.storageAreaRefs[result[i].id] = result;
            }
            this.gettingStorageAreas = false;
          });

      });
  }

  public addStorageArea() {
    if (this.invAuditsService.selectedAudit.storageArea === undefined) {
      this.clearStorageAreas();
    }
    const newStorageArea = new InventoryStorageLocationRef();
    if (this.invAuditsService.selectedAudit.storageArea.length === 0) {
      this.invAuditsService.selectedAudit.storageArea.push(newStorageArea);
    } else {
      this.invAuditsService.selectedAudit.storageArea.unshift(newStorageArea);
    }
    this.verifyStorageAreaForm();
  }

  public cancelStorageAreaEdit() {
    // restore previous values
    this.invAuditsService.selectedAudit.storageArea = [];
    for (let i = 0; i < this.storageAreasCopy.length; i++) {
      const newStorageArea = this.storageAreasCopy[i];
      this.invAuditsService.selectedAudit.storageArea.push(newStorageArea);
    }
    this.storageAreaSectionEditable = false;
    this.refreshLocations();
  }

  public clearStorageAreas() {
    this.invAuditsService.selectedAudit.storageArea = [];
  }

  public getStorageAreas() {
    this.storageAreasCopy = [];
    if (this.invAuditsService.selectedAudit) {
      if (this.invAuditsService.selectedAudit.storageArea) {
        for (let i = 0; i < this.invAuditsService.selectedAudit.storageArea.length; i++) {
          this.storageAreasCopy.push(this.invAuditsService.selectedAudit.storageArea[i]);
        }
      } else {
        this.invAuditsService.selectedAudit.storageArea = [];
      }
      this.refreshLocations();

      if (this.auditType === 'COMPLETED' || this.auditType === 'CANCELLED') {
        this.isStorageAreaFormEnabled = false;
      } else if (this.invAuditsService.selectedAudit.storageArea.length === 0) {
        this.storageAreaSectionEditable = true;
        this.addStorageArea();
      }
    }
  }

  public goToStorageAreaEditMode() {
    this.getStorageAreas();
    // this.logger.debug(`goToStorageAreaEditMode() - this.storageAreas = ${JSON.stringify(this.storageAreas)}`);
    // this.logger.debug(`goToStorageAreaEditMode() - this.storageAreasCopy = ${JSON.stringify(this.storageAreasCopy)}`);
    this.storageAreaSectionEditable = true;
  }

  public refreshLocations() {
    this.invAuditsService.selectedLocationOptions = [];
    this.invAuditsService.selectedLocationRefs = [];
    for (let i = 0; i < this.invAuditsService.selectedAudit.storageArea.length; i++) {
      this.invAuditsService.gettingLocationOptions = true;
      this.locationService.getStorageLocationRefsByParentId(this.invAuditsService.selectedAudit.storageArea[i].id).pipe().subscribe((result) => {
        // TODO check this
        for (let i = 0; i < result.length; i++) {
          const location = {text: result[i].name, value: result[i].id};
          this.invAuditsService.selectedLocationOptions.push(location);
          this.invAuditsService.selectedLocationRefs[result[i].id] = result;
        }
        this.invAuditsService.gettingLocationOptions = false;
      });
    }
  }

  public removeStorageArea(itemToRemove: InventoryStorageLocationRef) {
    this.invAuditsService.selectedAudit.storageArea.splice(this.invAuditsService.selectedAudit.storageArea.indexOf(itemToRemove), 1);
    this.refreshLocations();
  }

  public save() {
    if (this.storageAreaFormIsValid()) {
      this.invAuditsService.saveAuditScopeInfo().then(result => {
        this.storageAreaSectionEditable = false;
        this.notificationService.successMsg('The Physical Inventory Selected Storage Locations information has been saved');
      });
    } else {
      this.notificationService.warningMsg('There was an issue saving the Physical Inventory Selected Storage Locations');
    }
  }

  public saveStorageAreas() {
    this.loadingStorageAreas = true;
    this.save();
  }

  public selectStorageArea(storageSelectId: string, index: number) {
    this.invAuditsService.selectedAudit.storageArea[index] = this.storageAreaRefs[storageSelectId];
    this.refreshLocations();
  }

  public storageAreaFormIsValid() {
    if (!this.invAuditsService.selectedAudit.storageArea || this.invAuditsService.selectedAudit.storageArea.length === 0) {
      return false;
    }
    for (let i = 0; i < this.invAuditsService.selectedAudit.storageArea.length; i++) {
      if (!this.invAuditsService.selectedAudit.storageArea[i].name || this.invAuditsService.selectedAudit.storageArea[i].name.length === 0) {
        return false;
      }
    }
    return true;
  }

  public verifyStorageAreaForm() {
    return true;
  }
}
