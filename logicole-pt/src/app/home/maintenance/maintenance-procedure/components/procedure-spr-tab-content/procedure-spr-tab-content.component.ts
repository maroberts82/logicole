import {Component, OnInit, ViewChild} from '@angular/core';
import {BaseMaintenanceProcedureComponent} from '../base-maintenance-procedure/base-maintenance-procedure.component';
import {Task, TaskType} from '@lc-maintenance-procedure-models';
import {ElementConstants} from '@lc-constants/*';
import {ProcedureTasksComponent} from '../procedure-tasks/procedure-tasks.component';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {takeUntil} from 'rxjs/operators';
import {LoginService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-procedure-spr-tab-content',
  templateUrl: './procedure-spr-tab-content.component.html'
})
export class ProcedureSprTabContentComponent extends BaseMaintenanceProcedureComponent implements OnInit {

  public readonly sprTaskType: string = TaskType.SCHEDULED_PARTS_REPLACEMENT;
  public isAllowedToEdit: boolean = false;

  @ViewChild(ProcedureTasksComponent)
  public sprTasksComponent: ProcedureTasksComponent;

  constructor(private loginService: LoginService,
              private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private permissionService: PermissionService) {
    super();
  }

  public ngOnInit(): void {
    this.isAllowedToEdit = this.permissionService.checkElements(ElementConstants.MAINTENANCE_PROCEDURES_SPR_TASKS_EDIT) &&
      this.isMaintenanceProcedureAtUsersNode(this.loginService.getCurrentUserProfileNodeRefId()) && this.maintenanceProcedure.isDraft;
  }

  public addTask(task: Task): void {
    this.maintenanceProcedureApiService.addScheduledPartsReplacementTask(this.maintenanceProcedure.id, task).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.maintenanceProcedure = maintenanceProcedure;
      this.sprTasksComponent.onTaskAddedSuccessfully();
    });
  }

  public updateTask(task: Task): void {
    this.maintenanceProcedureApiService.updateScheduledPartsReplacementTask(this.maintenanceProcedure.id, task).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.maintenanceProcedure = maintenanceProcedure;
      this.sprTasksComponent.onTaskUpdatedSuccessfully();
    });
  }

  public deleteTask(task: Task): void {
    this.maintenanceProcedureApiService.deleteScheduledPartsReplacementTask(this.maintenanceProcedure.id, task).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.maintenanceProcedure = maintenanceProcedure;
      this.sprTasksComponent.onTaskDeletedSuccessfully();
    });
  }
}
