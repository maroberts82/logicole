import {Component, OnInit} from '@angular/core';
import {FacilityService} from '../../../../services/facility.service';
import {Facility} from '../../../../models/facility.model';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-facility-statement-of-conditions',
  templateUrl: './facility-statement-of-conditions.component.html',
  styles: []
})
export class FacilityStatementOfConditionsComponent implements OnInit {

  public collapsed: boolean = false;
  public editingStatementOfConditions: boolean = false;

  public facilityToEdit: Facility;
  public canEdit: boolean = false;

  constructor(public facilityService: FacilityService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.canEdit = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_REVIEW_SOC_EDIT);
  }

  public cancelEditStatementOfConditions() {
    this.setEditing(false);
  }

  public editStatementOfConditions() {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.setEditing(true);
    this.facilityToEdit = Object.assign({}, this.facilityService.selectedFacility);
  }

  public saveStatementOfConditions() {
    if (this.verifyForm()) {
      this.facilityService.saveStatementOfConditions(this.facilityToEdit).then((result) => {
        this.setEditing(false);
      }, error => {
        this.notificationService.errorMsg('Error Saving');
      });
    } else {
    }
  }

  public verifyForm() {
    let isValid = true;

    if (this.facilityToEdit.isStatementConditionRequired &&
      this.utilService.isNullOrEmpty(this.facilityToEdit.statementConditionReqDate)) {
      isValid = false;
      this.notificationService.errorMsg('Missing Statement \'Required By Date\'');
    }

    if (this.facilityToEdit.isEquivalencyRequired &&
      this.utilService.isNullOrEmpty(this.facilityToEdit.equivalencyDate)) {
      isValid = false;
      this.notificationService.errorMsg('Missing \'Equivalency Date\'');
    }

    return isValid;
  }

  private setEditing(isEditing: boolean): void {
    this.editingStatementOfConditions = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }
}
