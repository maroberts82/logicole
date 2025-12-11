import {Component, OnInit, ViewChild} from '@angular/core';
import {BaseMaintenanceProcedureComponent} from '../base-maintenance-procedure/base-maintenance-procedure.component';
import {CalibrationTask, Task, TaskType} from '@lc-maintenance-procedure-models';
import {ElementConstants} from '@lc-constants/*';
import {ProcedureTasksComponent} from '../procedure-tasks/procedure-tasks.component';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {takeUntil} from 'rxjs/operators';
import {ProcedureCalibrationTasksComponent} from '../procedure-calibration-tasks/procedure-calibration-tasks.component';
import {PermissionService} from '../../../../../services/permission.service';
import {LoginService} from '@lc-services/*';

@Component({
  selector: 'lc-procedure-acceptance-tab-content',
  templateUrl: './procedure-acceptance-tab-content.component.html'
})
export class ProcedureAcceptanceTabContentComponent extends BaseMaintenanceProcedureComponent implements OnInit {

  public readonly acceptanceInspectionTaskType: string = TaskType.ACCEPTANCE_INSPECTION;
  public readonly acceptanceCalibrationTaskType: string = TaskType.ACCEPTANCE_CALIBRATION;

  public isAllowedToEditInspectionTasks: boolean = false;
  public isAllowedToEditCalibrationTasks: boolean = false;

  @ViewChild(ProcedureTasksComponent)
  public acceptanceInspectionTasksComponent: ProcedureTasksComponent;

  @ViewChild(ProcedureCalibrationTasksComponent)
  public calTasksComponent: ProcedureCalibrationTasksComponent;

  constructor(private loginService: LoginService,
              private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private permissionService: PermissionService) {
    super();
  }

  public ngOnInit(): void {
    const maintenanceProcedureAtUsersNode = this.isMaintenanceProcedureAtUsersNode(this.loginService.getCurrentUserProfileNodeRefId());
    const isDraft = this.maintenanceProcedure.isDraft;
    this.isAllowedToEditInspectionTasks = this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURES_ACCEPTANCE_INSPECTION_TASKS_EDIT) &&
      maintenanceProcedureAtUsersNode && isDraft;
    this.isAllowedToEditCalibrationTasks = this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURES_ACCEPTANCE_CALIBRATION_TASKS_EDIT) &&
      maintenanceProcedureAtUsersNode && isDraft;
  }

  public addAcceptanceInspectionTask(task: Task): void {
    this.maintenanceProcedureApiService.addAcceptanceInspectionTask(this.maintenanceProcedure.id, task).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.maintenanceProcedure = maintenanceProcedure;
      this.acceptanceInspectionTasksComponent.onTaskAddedSuccessfully();
    });
  }

  public updateAcceptanceInspectionTask(task: Task): void {
    this.maintenanceProcedureApiService.updateAcceptanceInspectionTask(this.maintenanceProcedure.id, task).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.maintenanceProcedure = maintenanceProcedure;
      this.acceptanceInspectionTasksComponent.onTaskUpdatedSuccessfully();
    });
  }

  public deleteAcceptanceInspectionTask(task: Task): void {
    this.maintenanceProcedureApiService.deleteAcceptanceInspectionTask(this.maintenanceProcedure.id, task).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.maintenanceProcedure = maintenanceProcedure;
      this.acceptanceInspectionTasksComponent.onTaskDeletedSuccessfully();
    });
  }

  public addAcceptanceCalibrationTask(task: CalibrationTask): void {
    this.maintenanceProcedureApiService.addAcceptanceCalibrationTask(this.maintenanceProcedure.id, task).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.maintenanceProcedure = maintenanceProcedure;
      this.calTasksComponent.onTaskAddedSuccessfully();
    });
  }

  public updateAcceptanceCalibrationTask(task: CalibrationTask): void {
    this.maintenanceProcedureApiService.updateAcceptanceCalibrationTask(this.maintenanceProcedure.id, task).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.maintenanceProcedure = maintenanceProcedure;
      this.calTasksComponent.onTaskUpdatedSuccessfully();
    });
  }

  public deleteAcceptanceCalibrationTask(task: CalibrationTask): void {
    this.maintenanceProcedureApiService.deleteAcceptanceCalibrationTask(this.maintenanceProcedure.id, task).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.maintenanceProcedure = maintenanceProcedure;
      this.calTasksComponent.onTaskDeletedSuccessfully();
    });
  }
}
