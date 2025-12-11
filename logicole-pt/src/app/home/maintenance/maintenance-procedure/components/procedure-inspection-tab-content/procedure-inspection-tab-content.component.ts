import {Component, OnInit, ViewChild} from '@angular/core';
import {BaseMaintenanceProcedureComponent} from '../base-maintenance-procedure/base-maintenance-procedure.component';
import {Task, TaskType} from '@lc-maintenance-procedure-models';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {ElementConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {ProcedureTasksComponent} from '../procedure-tasks/procedure-tasks.component';
import {PermissionService} from '../../../../../services/permission.service';
import {LoginService} from '@lc-services/*';

@Component({
  selector: 'lc-procedure-inspection-tab-content',
  templateUrl: './procedure-inspection-tab-content.component.html'
})
export class ProcedureInspectionTabContentComponent extends BaseMaintenanceProcedureComponent implements OnInit {

  public isAllowedToEdit: boolean = false;

  @ViewChild(ProcedureTasksComponent)
  public inspectionTasksComponent: ProcedureTasksComponent;

  public readonly inspectionTaskType: string = TaskType.INSPECTION;

  constructor(private loginService: LoginService,
              private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private permissionService: PermissionService) {
    super();
  }

  public ngOnInit(): void {
    this.isAllowedToEdit = this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURES_INSPECTION_TASKS_EDIT) &&
      this.isMaintenanceProcedureAtUsersNode(this.loginService.getCurrentUserProfileNodeRefId()) && this.maintenanceProcedure.isDraft;
  }

  public addTask(task: Task): void {
    this.maintenanceProcedureApiService.addInspectionTask(this.maintenanceProcedure.id, task)
      .pipe(takeUntil(this.destroy$))
      .subscribe(maintenanceProcedure => {
        this.maintenanceProcedure = maintenanceProcedure;
        this.inspectionTasksComponent.onTaskAddedSuccessfully();
      });
  }

  public updateTask(task: Task): void {
    this.maintenanceProcedureApiService.updateInspectionTask(this.maintenanceProcedure.id, task)
      .pipe(takeUntil(this.destroy$))
      .subscribe(maintenanceProcedure => {
        this.maintenanceProcedure = maintenanceProcedure;
        this.inspectionTasksComponent.onTaskUpdatedSuccessfully();
      });
  }

  public deleteTask(task: Task): void {
    this.maintenanceProcedureApiService.deleteInspectionTask(this.maintenanceProcedure.id, task)
      .pipe(takeUntil(this.destroy$))
      .subscribe(maintenanceProcedure => {
        this.maintenanceProcedure = maintenanceProcedure;
        this.inspectionTasksComponent.onTaskDeletedSuccessfully();
      });
  }
}
