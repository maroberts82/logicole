import {Component, Input, OnInit} from '@angular/core';
import {FacilityService} from '../../../../services/facility.service';
import {FacilityOccupancy} from '../../../../models/facility-occupancy.model';
import {OccupancyTypeRef} from '../../../../models/occupancy-type-ref.model';
import {NfpaConstructionTypeRef} from '../../../../models/nfpa-construction-type-ref.model';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-facility-occupancy',
  templateUrl: './facility-occupancy.component.html',
  styles: []
})
export class FacilityOccupancyComponent implements OnInit {

  @Input() public newFacility: boolean = false;

  public collapsed: boolean = false;
  public editingOccupancy: boolean = false;

  public facilityOccupancyEdit: FacilityOccupancy[] = [];

  public occupancyTypes: OccupancyTypeRef[] = [];
  public nfpaConstructionTypeRefs: NfpaConstructionTypeRef[] = [];
  public loadingOccupancyTypes: boolean;
  public loadingNfpaConstructionTypes: boolean;

  public occupancyExists: boolean = false;
  public canEdit: boolean = false;

  constructor(public facilityService: FacilityService,
              public utilService: UtilService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private realPropertyLookupService: RealPropertyLookupService) {
  }

  public ngOnInit() {
    this.canEdit = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_OCCUPANCY_EDIT);
    this.loadOccupancyTypes();
    this.loadNfpaConstructionTypes();
    if (this.newFacility) {
      this.checkForAnOccupancy();
    }
  }

  public addFacilityOccupancy(): void {
    // DSE-4698 when New is clicked always make sure section is shown
    this.collapsed = false;

    if (!this.facilityOccupancyEdit) {
      this.facilityOccupancyEdit = [];
    }

    const facilityOccupancy: FacilityOccupancy = new FacilityOccupancy();
    facilityOccupancy.facilityRef.id = this.facilityService.selectedFacility.id;
    facilityOccupancy.facilityRef.name = this.facilityService.selectedFacility.name;
    facilityOccupancy.facilityRef.facilityNumber = this.facilityService.selectedFacility.facilityNumber;
    facilityOccupancy.facilityRef.siteDodaac =
      this.utilService.isNullOrEmpty(this.facilityService.selectedFacility.siteDodaac) ? '' : this.facilityService.selectedFacility.siteDodaac;
    this.facilityOccupancyEdit.push(facilityOccupancy);
    this.checkForAnOccupancy();
  }

  public cancelFacilityOccupancyEdit(): void {
    this.setEditing(false);
    this.facilityOccupancyEdit = [];
    this.checkForAnOccupancy();
  }

  public checkForAnOccupancy(): void {
    this.occupancyExists = false;
    for (const facilityOccupancy of this.facilityOccupancyEdit) {
      if (!facilityOccupancy.isMarkedForDelete) {
        if (!this.utilService.isNullOrEmpty(facilityOccupancy.occupancyTypeRef.code)) {
          this.occupancyExists = true;
          break;
        }
      }
    }
  }

  public compareRefById(ref1: any, ref2: any) {
    return ref1 && ref2 ? ref1.id === ref2.id : ref1 === ref2;
  }

  public createFacilityOccupancy(facilityOccupancy: FacilityOccupancy) {
    delete facilityOccupancy.isMarkedForDelete;
    this.facilityService.addFacilityOccupancy(this.newFacility, facilityOccupancy).subscribe(updatedFacilityOccupancy => {
      this.refreshFacilityServiceFacilityOccupancies();
    });
  }

  public deleteFacilityOccupancy(id: string) {
    this.facilityService.deleteFacilityOccupancy(id).subscribe(result => {
      if (result === true) {
        this.refreshFacilityServiceFacilityOccupancies();
      }
    });
  }

  public editFacilityOccupancies(): void {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.facilityOccupancyEdit = [];
    for (const occupancy of this.facilityService.currentFacilityOccupancies) {
      this.facilityOccupancyEdit.push(new FacilityOccupancy(occupancy));
    }
    this.checkForAnOccupancy();
    this.setEditing(true);
  }

  public getFacilityOccupancyEdit() {
    return this.facilityOccupancyEdit;
  }

  public isValid(): boolean {
    let valid: boolean = true;
    let utilCount: number = 0;

    this.checkForAnOccupancy();
    if (!this.occupancyExists) {
      valid = false;
      this.notificationService.errorMsg('A Facility must have an Occupancy');
    }

    for (const facilityOccupancy of this.facilityOccupancyEdit) {
      if (facilityOccupancy.isMarkedForDelete) {
        // record is marked for deletion - so no need to validate
      } else {
        if (this.utilService.isNullOrEmpty(facilityOccupancy.occupancyTypeRef.id)) {
          valid = false;
          this.notificationService.errorMsg('Missing Occupancy Type');
          break;
        }
        if (this.checkDuplicateOccupancy(utilCount, facilityOccupancy.id, facilityOccupancy.isMarkedForDelete, facilityOccupancy.occupancyTypeRef.id)) {
          valid = false;
          this.notificationService.errorMsg('Duplicate Occupancy Type cannot be saved');
          break;
        }
      }
      utilCount = utilCount + 1;
    }
    return valid;
  }

  private loadNfpaConstructionTypes(): void {
    this.loadingNfpaConstructionTypes = true;
    this.realPropertyLookupService.getNfpaConstructionTypeRefs().subscribe(refs => {
      this.nfpaConstructionTypeRefs = this.utilService.sortByName(refs, 'name');
      this.loadingNfpaConstructionTypes = false;
    });
  }

  private loadOccupancyTypes(): void {
    this.loadingOccupancyTypes = true;
    this.realPropertyLookupService.getOccupancyTypeRefs().subscribe(refs => {
      this.occupancyTypes = this.utilService.sortByName(refs, 'code');
      this.loadingOccupancyTypes = false;
    });
  }

  public nfpaConstructionTypeChanged(facilityOccupancy: FacilityOccupancy): void {
    if (this.utilService.isNullOrEmpty(facilityOccupancy.nfpaConstructionTypeRef)) {
      facilityOccupancy.nfpaConstructionTypeRef = new NfpaConstructionTypeRef();
    }
  }

  public occupancyTypeChanged(facilityOccupancy: FacilityOccupancy): void {
    this.checkForAnOccupancy();
    if (this.utilService.isNullOrEmpty(facilityOccupancy.occupancyTypeRef)) {
      facilityOccupancy.occupancyTypeRef = new OccupancyTypeRef();
    }
  }

  private refreshFacilityServiceFacilityOccupancies() {
    this.facilityService.getFacilityOccupancy(this.facilityService.selectedFacility.id).subscribe(result => {
      this.facilityService.currentFacilityOccupancies = [];
      for (let i = 0; i < result.length; i++) {
        this.facilityService.currentFacilityOccupancies.push(new FacilityOccupancy(result[i]));
      }
    });
  }

  public removeFacilityOccupancy(index: number) {
    if (!this.utilService.isNullOrEmpty(this.facilityOccupancyEdit[index])) {
      this.facilityOccupancyEdit.splice(index, 1);
      this.checkForAnOccupancy();
    }
  }

  public save() {
    if (this.isValid()) {
      for (let i = 0; i < this.facilityOccupancyEdit.length; i++) {
        if (this.facilityOccupancyEdit[i].isMarkedForDelete) {
          if (this.utilService.isNullOrEmpty(this.facilityOccupancyEdit[i].id)) {
            // this is a new facility measurement that has been marked for delete - so no need for BT processing
          } else {
            // this is an existing measurement - delete via BT
            this.deleteFacilityOccupancy(this.facilityOccupancyEdit[i].id);
          }
        } else { // record is not marked for delete
          // process any newly added facilityOccupancys
          if (this.utilService.isNullOrEmpty(this.facilityOccupancyEdit[i].id)) {

            // fill in facilityRef fields with valid values
            this.facilityOccupancyEdit[i].facilityRef.id = this.facilityService.selectedFacility.id;
            this.facilityOccupancyEdit[i].facilityRef.name = this.facilityService.selectedFacility.name;
            this.facilityOccupancyEdit[i].facilityRef.facilityNumber = this.facilityService.selectedFacility.facilityNumber;
            this.facilityOccupancyEdit[i].facilityRef.siteDodaac =
              this.utilService.isNullOrEmpty(this.facilityService.selectedFacility.siteDodaac) ? '' : this.facilityService.selectedFacility.siteDodaac;

            this.createFacilityOccupancy(this.facilityOccupancyEdit[i]);
          } else { // the edited facilityOccupancy has an id - thus do an update
            this.updateFacilityOccupancy(this.facilityOccupancyEdit[i]);
          }
        }
      }
      this.notificationService.successMsg('Facility Occupancies saved');
      this.setEditing(false);
    }
  }

  private checkDuplicateOccupancy(index, facilityOccupancyId = null, isMarkedForDelete = false, occupancyTypeRefId): boolean {
    let isDuplicate = false;
    let chkCount: number = 0;
    // Ignore Facility Occupancy that are marked for delete
    if (!isMarkedForDelete) {
      for (const facilityOccupancy of this.facilityOccupancyEdit) {

        if (!facilityOccupancy.isMarkedForDelete && chkCount !== index && !this.utilService.isNullOrEmpty(facilityOccupancy.occupancyTypeRef.code) &&
          !this.utilService.isNullOrEmpty(facilityOccupancy.occupancyTypeRef.id) && !facilityOccupancy.isMarkedForDelete) {
          if (!this.utilService.isNullOrEmpty(facilityOccupancyId)) {
            // Check duplicates for updating existing Facility Occupancy
            if (facilityOccupancyId !== facilityOccupancy.id && facilityOccupancy.occupancyTypeRef.id === occupancyTypeRefId) {
              isDuplicate = true;
              break;
            }
          } else {
            // Check duplicates for adding new Facility Occupancy
            if (facilityOccupancy.occupancyTypeRef.id === occupancyTypeRefId) {
              isDuplicate = true;
              break;
            }
          }
        }
        chkCount = chkCount + 1;
      }
    }
    return isDuplicate;
  }

  public shouldDeleteButtonBeDisabled(facilityOccupancy: FacilityOccupancy): boolean {
    let shouldDeleteButtonBeDisabled = false;

    // if a new (not saved in db yet) record - never disable delete
    if (this.utilService.isNullOrEmpty(facilityOccupancy.id)) {
      return shouldDeleteButtonBeDisabled;
    }

    // dealing with the delete button associated with a previously saved occupancy
    let occupancyCount: number = 0;
    for (let i = 0; i < this.facilityOccupancyEdit.length; i++) {
      if (this.utilService.isNullOrEmpty(this.facilityOccupancyEdit[i].id)) {
        // don't count new (non-saved) records
      } else if (!this.facilityOccupancyEdit[i].isMarkedForDelete) {
        occupancyCount++;
      }
    }
    if (occupancyCount < 2) {
      shouldDeleteButtonBeDisabled = true;
    }
    return shouldDeleteButtonBeDisabled;
  }

  public updateFacilityOccupancy(facilityOccupancy: FacilityOccupancy) {
    delete facilityOccupancy.isMarkedForDelete;
    this.facilityService.updateFacilityOccupancy(facilityOccupancy).subscribe(updatedFacilityOccupancy => {
      this.refreshFacilityServiceFacilityOccupancies();
    });
  }

  private setEditing(isEditing: boolean): void {
    this.editingOccupancy = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }
}
