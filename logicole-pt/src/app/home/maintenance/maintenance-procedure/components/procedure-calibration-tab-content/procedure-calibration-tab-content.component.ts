import {Component, OnInit, ViewChild} from '@angular/core';
import {BaseMaintenanceProcedureComponent} from '../base-maintenance-procedure/base-maintenance-procedure.component';
import {CalibrationTask, TaskType} from '@lc-maintenance-procedure-models';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {ElementConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {ProcedureCalibrationTasksComponent} from '../procedure-calibration-tasks/procedure-calibration-tasks.component';
import {PermissionService} from '../../../../../services/permission.service';
import {LoginService} from '@lc-services/*';

@Component({
  selector: 'lc-procedure-calibration-tab-content',
  templateUrl: './procedure-calibration-tab-content.component.html'
})
export class ProcedureCalibrationTabContentComponent extends BaseMaintenanceProcedureComponent implements OnInit {

  public readonly calibrationTaskType: string = TaskType.CALIBRATION;
  public isAllowedToEdit: boolean = false;

  @ViewChild(ProcedureCalibrationTasksComponent)
  public calTasksComponent: ProcedureCalibrationTasksComponent;

  constructor(private loginService: LoginService,
              private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private permissionService: PermissionService) {
    super();
  }

  public ngOnInit(): void {
    this.isAllowedToEdit = this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURES_CALIBRATION_TASKS_EDIT) &&
      this.isMaintenanceProcedureAtUsersNode(this.loginService.getCurrentUserProfileNodeRefId()) && this.maintenanceProcedure.isDraft;
  }

  public addTask(task: CalibrationTask): void {
    this.maintenanceProcedureApiService.addCalibrationTask(this.maintenanceProcedure.id, task).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.maintenanceProcedure = maintenanceProcedure;
      this.calTasksComponent.onTaskAddedSuccessfully();
    });
  }

  public updateTask(task: CalibrationTask): void {
    this.maintenanceProcedureApiService.updateCalibrationTask(this.maintenanceProcedure.id, task).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.maintenanceProcedure = maintenanceProcedure;
      this.calTasksComponent.onTaskUpdatedSuccessfully();
    });
  }

  public deleteTask(task: CalibrationTask): void {
    this.maintenanceProcedureApiService.deleteCalibrationTask(this.maintenanceProcedure.id, task).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.maintenanceProcedure = maintenanceProcedure;
      this.calTasksComponent.onTaskDeletedSuccessfully();
    });
  }
}
