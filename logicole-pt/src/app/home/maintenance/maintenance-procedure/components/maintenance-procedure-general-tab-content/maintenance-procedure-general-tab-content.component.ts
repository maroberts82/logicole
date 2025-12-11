import {Component, OnInit, ViewChild} from '@angular/core';
import {BaseMaintenanceProcedureComponent} from '../base-maintenance-procedure/base-maintenance-procedure.component';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';
import {ElementConstants} from '@lc-constants/*';
import {NgForm} from '@angular/forms';
import {takeUntil} from 'rxjs/operators';
import {LoginService, NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-maintenance-procedure-general-tab-content',
  templateUrl: './maintenance-procedure-general-tab-content.component.html'
})
export class MaintenanceProcedureGeneralTabContentComponent extends BaseMaintenanceProcedureComponent implements OnInit {

  @ViewChild('maintenanceProcedureGeneralTabEditForm')
  public maintenanceProcedureGeneralTabEditForm: NgForm;
  public originalMaintenanceProcedure: MaintenanceProcedure;
  public isSaving: boolean = false;
  public isAllowedToEdit: boolean = false;
  public generalTabCardCollapsed: boolean;

  constructor(private loginService: LoginService,
              public maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService) {
    super();
  }

  public ngOnInit(): void {
    this.isAllowedToEdit = this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURE_EDIT) && this.isMaintenanceProcedureAtUsersNode(this.loginService.getCurrentUserProfileNodeRefId()) && this.maintenanceProcedure.isActive;
  }

  public onGeneralTabEdit(): void {
    this.originalMaintenanceProcedure = this.utilService.deepCopy(this.maintenanceProcedure);
    this.isInEdit = true;
    this.edit.emit(true);
  }

  public onUpdateGeneralInformation(): void {
    this.maintenanceProcedureApiService.updateGeneralInformation(this.maintenanceProcedure).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.maintenanceProcedure = maintenanceProcedure;
      this.notificationService.successMsg('Maintenance Procedure General Information saved successfully');
      this.onSuccessRefresh(maintenanceProcedure);
    });
  }

  public onCancelGeneralTabEdit(): void {
    this.maintenanceProcedure = this.originalMaintenanceProcedure;
    this.onCancelEdit();
  }

  public roundInspectionHoursRequired(): void {
    this.maintenanceProcedure.inspectionHoursRequired = +this.maintenanceProcedure.inspectionHoursRequired.toFixed(1);
  }

  public roundPreventiveMaintenanceHoursRequired(): void {
    this.maintenanceProcedure.preventativeMaintenanceHoursRequired = +this.maintenanceProcedure.preventativeMaintenanceHoursRequired.toFixed(1);
  }

  public roundCalibrationHoursRequired(): void {
    this.maintenanceProcedure.calibrationHoursRequired = +this.maintenanceProcedure.calibrationHoursRequired.toFixed(1);
  }

  public roundScheduledPartsReplacementHoursRequired(): void {
    this.maintenanceProcedure.scheduledPartsReplacementHoursRequired = +this.maintenanceProcedure.scheduledPartsReplacementHoursRequired.toFixed(1);
  }
}
