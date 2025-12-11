import {Component, OnInit, ViewChild} from '@angular/core';
import {BaseMaintenanceProcedureComponent} from '../base-maintenance-procedure/base-maintenance-procedure.component';
import {Task, TaskType} from '@lc-maintenance-procedure-models';
import {ElementConstants} from '@lc-constants/*';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {takeUntil} from 'rxjs/operators';
import {ProcedureTasksComponent} from '../procedure-tasks/procedure-tasks.component';
import {LoginService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-procedure-pm-tab-content',
  templateUrl: './procedure-pm-tab-content.component.html'
})
export class ProcedurePmTabContentComponent extends BaseMaintenanceProcedureComponent implements OnInit {

  public readonly pmTaskType: string = TaskType.PREVENTIVE_MAINTENANCE;
  public isAllowedToEdit: boolean = false;

  @ViewChild(ProcedureTasksComponent)
  public pmTasksComponent: ProcedureTasksComponent;

  constructor(private loginService: LoginService,
              private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private permissionService: PermissionService) {
    super();
  }

  public ngOnInit(): void {
    this.isAllowedToEdit = this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURES_PM_TASKS_EDIT) &&
      this.isMaintenanceProcedureAtUsersNode(this.loginService.getCurrentUserProfileNodeRefId()) && this.maintenanceProcedure.isDraft;
  }

  public addTask(task: Task): void {
    this.maintenanceProcedureApiService.addPreventiveMaintenanceTask(this.maintenanceProcedure.id, task).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.maintenanceProcedure = maintenanceProcedure;
      this.pmTasksComponent.onTaskAddedSuccessfully();
    });
  }

  public updateTask(task: Task): void {
    this.maintenanceProcedureApiService.updatePreventiveMaintenanceTask(this.maintenanceProcedure.id, task).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.maintenanceProcedure = maintenanceProcedure;
      this.pmTasksComponent.onTaskUpdatedSuccessfully();
    });
  }

  public deleteTask(task: Task): void {
    this.maintenanceProcedureApiService.deletePreventiveMaintenanceTask(this.maintenanceProcedure.id, task).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.maintenanceProcedure = maintenanceProcedure;
      this.refresh.emit();
      this.pmTasksComponent.onTaskDeletedSuccessfully();
    });
  }
}
