import {Component, OnInit} from '@angular/core';
import {FacilityService} from '../../../../services/facility.service';
import {FacilityPermit} from '../../../../models/facility-permit.model';
import {PermitTypeRef} from '../../../../models/permit-type-ref.model';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-facility-permits',
  templateUrl: './facility-permits.component.html',
  styles: []
})
export class FacilityPermitsComponent implements OnInit {

  public collapsed: boolean = false;
  public editingPermits: boolean = false;

  public permitsToEdit: FacilityPermit[] = [];
  public permitTypes: Array<PermitTypeRef> = [];
  public canEdit: boolean = false;

  constructor(public facilityService: FacilityService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              public utilService: UtilService) {
  }

  public ngOnInit() {
    this.canEdit = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_REVIEW_PERMITS_EDIT);
  }

  public addPermit() {
    // DSE-4698 when New is clicked always make sure section is shown
    this.collapsed = false;

    const newPermit: FacilityPermit = new FacilityPermit();
    newPermit.facilityRef.name = this.facilityService.selectedFacility.name;
    newPermit.facilityRef.facilityNumber = this.facilityService.selectedFacility.facilityNumber;
    newPermit.facilityRef.id = this.facilityService.selectedFacility.id;
    newPermit.facilityRef.siteDodaac =
      this.utilService.isNullOrEmpty(this.facilityService.selectedFacility.siteDodaac) ? '' : this.facilityService.selectedFacility.siteDodaac;
    this.permitsToEdit.push(newPermit);
  }

  public cancelEditPermits() {
    this.setEditing(false);
    this.permitsToEdit = [];
  }

  public createFacilityPermit(facilityPermit: FacilityPermit) {
    delete facilityPermit.isReadOnly;
    delete facilityPermit.isMarkedForDelete;
    this.facilityService.addFacilityPermit(facilityPermit).subscribe(updatedFacilityPermit => {
      this.refreshFacilityServiceFacilityPermits();
    });
  }

  public deleteFacilityPermit(id: string) {
    this.facilityService.deleteFacilityPermit(id).subscribe(result => {
      if (result === true) {
        this.refreshFacilityServiceFacilityPermits();
      }
    });
  }

  public editPermits() {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.facilityService.getPermitTypeRefs().subscribe(result => {
      this.permitTypes = result;
      this.setEditing(true);
      this.permitsToEdit = this.facilityService.currentFacilityPermits.map(p => Object.assign({}, p));
      for (const permit of this.permitsToEdit) {
        if (this.utilService.isNullOrEmpty(permit.permitNumber)) {
          permit.isReadOnly = false;
        } else {
          permit.isReadOnly = true;
        }
      }
    }, error => {
      this.notificationService.errorMsg('Error Retrieving the Permit Types');
    });
  }

  public isValid() {
    let isValid = true;
    const permitNumbers = {};

    for (const permit of this.permitsToEdit) {
      if (permit.isMarkedForDelete) {
        // record is marked for deletion - so no need to validate
      } else {
        if (this.utilService.isNullOrEmpty(permit.permitTypeRef.id)) {
          isValid = false;
          this.notificationService.errorMsg('Missing Permit Type');
          break;
        }
        if (this.utilService.isNullOrEmpty(permit.permitNumber)) {
          isValid = false;
          this.notificationService.errorMsg('Missing Permit Number');
          break;
        }
        if (this.utilService.isNullOrEmpty(permit.issueDate)) {
          isValid = false;
          this.notificationService.errorMsg('Missing Issue Date');
          break;
        }
        if (this.utilService.isNullOrEmpty(permit.expirationDate)) {
          isValid = false;
          this.notificationService.errorMsg('Missing Expiration Date');
          break;
        }
        if (permitNumbers[permit.permitNumber.trim()]) {
          isValid = false;
          this.notificationService.errorMsg('Permit Numbers must be unique');
        } else {
          permitNumbers[permit.permitNumber.trim()] = 1;
        }
        const issueDate = this.utilService.formatDateToCompare(new Date(permit.issueDate));
        const expirationDate = this.utilService.formatDateToCompare(new Date(permit.expirationDate));
        if (expirationDate < issueDate) {
          isValid = false;
          this.notificationService.errorMsg('Expiration Date must be after Issue Date.');
        }
      }
    }
    return isValid;
  }

  private refreshFacilityServiceFacilityPermits() {
    this.facilityService.getFacilityPermit(this.facilityService.selectedFacility.id).subscribe(result => {
      this.facilityService.currentFacilityPermits = [];
      for (let i = 0; i < result.length; i++) {
        this.facilityService.currentFacilityPermits.push(new FacilityPermit(result[i]));
      }
    });
  }

  public removeFacilityPermit(index: number) {
    if (!this.utilService.isNullOrEmpty(this.permitsToEdit[index])) {
      this.permitsToEdit.splice(index, 1);
    }
  }

  public save() {
    if (this.isValid()) {
      for (let i = 0; i < this.permitsToEdit.length; i++) {
        if (this.permitsToEdit[i].isMarkedForDelete) {
          if (this.utilService.isNullOrEmpty(this.permitsToEdit[i].id)) {
            // this is a new facility permit that has been marked for delete - so no need for BT processing
          } else {
            // this is an existing permit - delete via BT
            this.deleteFacilityPermit(this.permitsToEdit[i].id);
          }
        } else { // record is not marked for delete
          // process any newly added facilityPermits
          if (this.utilService.isNullOrEmpty(this.permitsToEdit[i].id)) {

            // fill in facilityRef fields with valid values
            this.permitsToEdit[i].facilityRef.id = this.facilityService.selectedFacility.id;
            this.permitsToEdit[i].facilityRef.name = this.facilityService.selectedFacility.name;
            this.permitsToEdit[i].facilityRef.facilityNumber = this.facilityService.selectedFacility.facilityNumber;
            this.permitsToEdit[i].facilityRef.siteDodaac =
              this.utilService.isNullOrEmpty(this.facilityService.selectedFacility.siteDodaac) ? '' : this.facilityService.selectedFacility.siteDodaac;

            this.createFacilityPermit(this.permitsToEdit[i]);
          } else { // the edited facilityPermit has an id - thus do an update
            this.updateFacilityPermit(this.permitsToEdit[i]);
          }
        }
      }
      this.notificationService.successMsg('Facility Permits saved');
      this.setEditing(false);
    }
  }

  public setPermitType(permitIndex, permitTypeId: string) {
    for (const type of this.permitTypes) {
      if (type.id === permitTypeId) {
        this.permitsToEdit[permitIndex].permitTypeRef = Object.assign({}, type);
        break;
      }
    }
  }

  public updateFacilityPermit(facilityPermit: FacilityPermit) {
    delete facilityPermit.isReadOnly;
    delete facilityPermit.isMarkedForDelete;
    this.facilityService.updateFacilityPermit(facilityPermit).subscribe(updatedFacilityPermit => {
      this.refreshFacilityServiceFacilityPermits();
    });
  }

  private setEditing(isEditing: boolean): void {
    this.editingPermits = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }
}
