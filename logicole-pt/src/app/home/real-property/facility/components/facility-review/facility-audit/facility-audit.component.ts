import {Component, OnInit, ViewChild} from '@angular/core';
import {NotificationService} from '@lc-services/*';
import {FacilityService} from '../../../../services/facility.service';
import {Facility} from '../../../../models/facility.model';
import {UtilService} from '../../../../../../services/util.service';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-facility-audit',
  templateUrl: './facility-audit.component.html'
})
export class FacilityAuditComponent implements OnInit {

  @ViewChild('auditForm') public auditForm: NgForm;

  public collapsed: boolean = false;
  public editingAuditRecord: boolean = false;

  public facilityToEdit: Facility = new Facility();
  public canEdit: boolean = false;

  constructor(public facilityService: FacilityService,
              private utilService: UtilService,
              private permissionService: PermissionService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.canEdit = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_AUDIT_EDIT);
  }

  public cancelAuditRecord() {
    this.setEditing(false);
  }

  public editAuditRecord() {
    this.collapsed = false;
    this.setEditing(true);
    this.facilityToEdit = this.utilService.deepCopy(this.facilityService.selectedFacility);
  }

  public saveAuditRecord() {
    if (this.verifyForm()) {
      this.facilityService.saveAuditRecord(this.facilityToEdit).then((result) => {
        this.notificationService.successMsg('Record Audit Information Saved Successfully');
        this.setEditing(false);
      }, error => {
        this.notificationService.errorMsg('Error Saving Record Audit Information');
      });
    } else {
    }
  }

  public verifyForm(): boolean {
    if (this.auditForm.invalid) {
      this.notificationService.errorMsg('Missing Audit Information');
    }
    return this.auditForm.valid;
  }

  private setEditing(isEditing: boolean): void {
    this.editingAuditRecord = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }
}
