import {Component, OnInit, ViewChild} from '@angular/core';
import {MaintenanceProcedure} from '@lc-maintenance-procedure-models';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {NotificationService} from '@lc-services/*';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {RouteConstants} from '@lc-constants/*';
import {MaintenanceDomain} from '@lc-maintenance-models';
import {MaintenanceProcedureService} from "../../services/maintenance-procedure.service";

@Component({
  selector: 'lc-medical-equipment-maintenance-procedure-new',
  templateUrl: './medical-equipment-maintenance-procedure-new.component.html'
})
export class MedicalEquipmentMaintenanceProcedureNewComponent implements OnInit {
  protected destroy$: Subject<boolean> = new Subject<boolean>();

  public pageTitle: string = 'New Maintenance Procedure';
  public maintenanceProcedure: MaintenanceProcedure;
  public versionDate: Date = new Date();

  @ViewChild('maintenanceProcedureForm')
  public maintenanceProcedureForm: NgForm;

  constructor(private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private navigationService: StateNavigationService,
              private maintenanceProcedureService: MaintenanceProcedureService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.initializeNewProcedure();
  }

  private initializeNewProcedure(): void {
    this.maintenanceProcedure = new MaintenanceProcedure({
      isDraft: true,
      isActive: true,
      versionNumber: 1,
      maintenanceProcedureDomain: MaintenanceDomain.MEDICAL_EQUIPMENT
    } as MaintenanceProcedure);
  }

  public onCancel(): void {
    this.navigationService.back();
  }

  public onSave(): void {
    if (this.maintenanceProcedureForm.valid) {
      this.maintenanceProcedureApiService.createMaintenanceProcedureDraft(this.maintenanceProcedure).pipe(
        takeUntil(this.destroy$)
      ).subscribe(maintenanceProcedure => this.saveSuccessful(maintenanceProcedure.id));
    } else {
      this.showInvalidFormMessage();
    }
  }

  private showInvalidFormMessage(): void {
    this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.maintenanceProcedureForm));
  }

  private saveSuccessful(id: string): void {
    this.notificationService.successMsg('Maintenance Procedure saved successfully');
    this.maintenanceProcedureService.refreshMaintenanceProcedures$.next(true);
    this.navigationService.navigateToStateWithDataAndOptions(RouteConstants.MEDICAL_EQUIPMENT_MAINTENANCE_PROCEDURE_DETAILS, {id}, {location: 'replace'});
  }
}
