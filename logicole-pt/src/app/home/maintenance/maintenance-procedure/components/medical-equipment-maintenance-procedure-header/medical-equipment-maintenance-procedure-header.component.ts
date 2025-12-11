import {Component, OnInit, ViewChild} from '@angular/core';
import {BaseMaintenanceProcedureComponent} from '../base-maintenance-procedure/base-maintenance-procedure.component';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';
import {NgForm} from '@angular/forms';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {UtilService} from '../../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {ButtonTypeEnum, LcMessageBox2Component} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {MaintenanceProcedureService} from "../../services/maintenance-procedure.service";

@Component({
  selector: 'lc-medical-equipment-maintenance-procedure-header',
  templateUrl: './medical-equipment-maintenance-procedure-header.component.html'
})
export class MedicalEquipmentMaintenanceProcedureHeaderComponent extends BaseMaintenanceProcedureComponent implements OnInit {
  public pageTitle: string = 'Maintenance Procedure Details';
  public isAllowedToEdit: boolean = false;
  public isAllowedToCloneAgency: boolean = false;
  public isAllowedToFinalize: boolean = false;
  public isAllowedToInactivate: boolean = false;
  public isAllowedToPromote: boolean = false;
  public isAgencyLevel: boolean = false;
  public isAllowedToViewChecklist: boolean = false;
  private originalMaintenanceProcedure: MaintenanceProcedure;

  @ViewChild('maintenanceProcedureForm')
  public maintenanceProcedureForm: NgForm;

  public confirmMessageBoxConfiguration: MessageBoxConfiguration = {
    showYesNoButtons: true
  };
  @ViewChild('confirmFinalizeMessageBox')
  public confirmFinalizeMessageBox: LcMessageBox2Component;

  @ViewChild('confirmNewVersionMessageBox')
  public confirmNewVersionMessageBox: LcMessageBox2Component;

  @ViewChild('confirmInactivateMessageBox')
  public confirmInactivateMessageBox: LcMessageBox2Component;

  @ViewChild('confirmPromoteMessageBox')
  public confirmPromoteMessageBox: LcMessageBox2Component;

  @ViewChild('confirmCloneMessageBox')
  public confirmCloneMessageBox: LcMessageBox2Component;

  constructor(protected loginService: LoginService,
              private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private permissionService: PermissionService,
              private utilService: UtilService,
              private maintenanceProcedureService: MaintenanceProcedureService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService) {
    super();
  }

  public ngOnInit(): void {
    const maintenanceProcedureAtUsersNode = this.isMaintenanceProcedureAtUsersNode(this.loginService.getCurrentUserProfileNodeRefId());
    this.isAgencyLevel = !maintenanceProcedureAtUsersNode;

    this.isAllowedToEdit = this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURE_HEADER_EDIT) && maintenanceProcedureAtUsersNode && this.maintenanceProcedure.isActive;
    this.isAllowedToFinalize = this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURE_FINALIZE) && maintenanceProcedureAtUsersNode && this.maintenanceProcedure.isActive;
    this.isAllowedToInactivate = this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURE_INACTIVATE) && maintenanceProcedureAtUsersNode && this.maintenanceProcedure.isActive;
    this.isAllowedToPromote = this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURE_PROMOTE) && !maintenanceProcedureAtUsersNode && this.maintenanceProcedure.isActive;
    this.isAllowedToViewChecklist = this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURE_CHECKLIST) && maintenanceProcedureAtUsersNode;
    this.isAllowedToCloneAgency = this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURE_CLONE_AGENCY);
  }

  public onEdit(): void {
    this.originalMaintenanceProcedure = this.utilService.deepCopy(this.maintenanceProcedure);
    super.onEdit();
  }

  public onCancelEdit(): void {
    this.maintenanceProcedure = this.originalMaintenanceProcedure;
    this.originalMaintenanceProcedure = null;
    super.onCancelEdit();
  }

  public onUpdate(): void {
    if (this.maintenanceProcedureForm.valid) {
      this.updateHeaderInformation();
    } else {
      this.showInvalidFormMessage();
    }
  }

  private updateHeaderInformation(): void {
    this.maintenanceProcedureApiService.saveMaintenanceProcedureHeaderInformation(this.maintenanceProcedure)
      .pipe(takeUntil(this.destroy$))
      .subscribe((maintenanceProcedure) => {
        this.notificationService.successMsg('Maintenance Procedure header information has been updated successfully.');
        this.onSuccess();
        this.maintenanceProcedure = maintenanceProcedure;
        this.maintenanceProcedureService.refreshMaintenanceProcedures$.next(true);
      });
  }

  public onFinalizeClicked(): void {
    this.confirmFinalizeMessageBox.showDialog();
  }

  public onConfirmFinalize(value: ButtonTypeEnum): void {
    if (value === ButtonTypeEnum.Yes) {
      this.finalizeDraft();
    }
  }

  private finalizeDraft(): void {
    this.maintenanceProcedureApiService.finalizeMaintenanceProcedureDraft(this.maintenanceProcedure.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(maintenanceProcedure => {
        const id = maintenanceProcedure.id;
        this.maintenanceProcedureService.refreshMaintenanceProcedures$.next(true);
        this.navigationService.navigateToStateWithDataParameters(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURE_DETAILS, {id, timestamp: new Date().getTime()});
        this.notificationService.successMsg('Maintenance Procedure finalized successfully');
      });
  }

  public onPromoteClicked(): void {
    this.confirmPromoteMessageBox.showDialog();
  }

  public onConfirmPromote(value: ButtonTypeEnum): void {
    if (value === ButtonTypeEnum.Yes) {
      this.promoteProcedureToAgencyLevel();
    }
  }

  private promoteProcedureToAgencyLevel(): void {
    this.maintenanceProcedureApiService.promoteMaintenanceProcedureToAgencyLevel(this.maintenanceProcedure.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(maintenanceProcedure => {
        const id = maintenanceProcedure.id;
        this.maintenanceProcedureService.refreshMaintenanceProcedures$.next(true);
        this.navigationService.navigateToStateWithDataParameters(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURE_DETAILS, {id});
        this.notificationService.successMsg('Maintenance Procedure promoted; new Agency-Level Procedure created successfully');
      });
  }

  private showInvalidFormMessage(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.maintenanceProcedureForm));
  }

  public onNewVersion(): void {
    this.confirmNewVersionMessageBox.showDialog();
  }

  public onConfirmNewVersionButtonClicked($event: ButtonTypeEnum): void {
    if ($event === ButtonTypeEnum.Yes) {
      this.maintenanceProcedureApiService.createDraftFromId(this.maintenanceProcedure.id).pipe(
        takeUntil(this.destroy$)
      ).subscribe(maintenanceProcedure => {
        const id = maintenanceProcedure.id;
        this.maintenanceProcedureService.refreshMaintenanceProcedures$.next(true);
        this.navigationService.navigateToStateWithDataParameters(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURE_DETAILS, {id});
        this.notificationService.successMsg('New Version created successfully');
      });
    }
  }

  public onInactivateClicked(): void {
    this.confirmInactivateMessageBox.showDialog();
  }

  public onConfirmInactivateButtonClicked($event: ButtonTypeEnum): void {
    if ($event === ButtonTypeEnum.Yes) {
      this.maintenanceProcedureApiService.inactivateMaintenanceProcedure(this.maintenanceProcedure.id).pipe(
        takeUntil(this.destroy$)
      ).subscribe(maintenanceProcedure => {
        const id = maintenanceProcedure.id;
        this.maintenanceProcedureService.refreshMaintenanceProcedures$.next(true);
        this.navigationService.navigateToStateWithDataParameters(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURE_DETAILS, {id, timestamp: new Date().getTime()});
        this.notificationService.successMsg('Maintenance Procedure inactivated successfully');
      });
    }
  }

  public onCloneAgencyMaintenanceProcedure(): void {
    this.confirmCloneMessageBox.showDialog();
  }

  public onConfirmClone(value: ButtonTypeEnum): void {
    if (value === ButtonTypeEnum.Yes) {
      this.clone();
    }
  }

  private clone(): void {
    this.maintenanceProcedureApiService.cloneById(this.maintenanceProcedure.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(maintenanceProcedure => {
        const id = maintenanceProcedure.id;
        this.maintenanceProcedureService.refreshMaintenanceProcedures$.next(true);
        this.navigationService.navigateToStateWithDataParameters(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURE_DETAILS, {id});
        this.notificationService.successMsg('Maintenance Procedure cloned successfully');
      });
  }

  public onViewChecklist(): void {
    const id = this.maintenanceProcedure.id;
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURE_CHECKLIST, {id});
  }
}
