import {Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {NgForm} from '@angular/forms';
import {MaintenanceProcedure, SpecialCharacter, Task} from '@lc-maintenance-procedure-models';
import {Observable} from 'rxjs';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {NotificationService} from '@lc-services/*';
import {BaseMaintenanceComponent} from '../../../components/base-maintenance/base-maintenance.component';

@Component({
  selector: 'lc-procedure-tasks',
  templateUrl: './procedure-tasks.component.html'
})
export class ProcedureTasksComponent extends BaseMaintenanceComponent<Task> implements OnInit, OnChanges {

  @Input()
  public procedureTasksId: string;
  @Input()
  public label: string;
  @Input()
  public tasks: Task[];
  @Input()
  public isAllowedToEdit: boolean = false;
  @Input()
  public includeLabelInHeader: boolean = false;
  @Input()
  public maintenanceProcedure: MaintenanceProcedure;
  @Input()
  public taskType: string;
  @Output()
  public addTask: EventEmitter<Task> = new EventEmitter<Task>();
  @Output()
  public updateTask: EventEmitter<Task> = new EventEmitter<Task>();
  @Output()
  public deleteTask: EventEmitter<Task> = new EventEmitter<Task>();
  @Output()
  public maintenanceProcedureUpdated: EventEmitter<MaintenanceProcedure> = new EventEmitter<MaintenanceProcedure>();

  @ViewChild(LcDataWrapperComponent, {static: true})
  public tasksDataWrapper: LcDataWrapperComponent;
  public tasksDataWrapperSettings: LcDataWrapperSettings = {
    id: 'tasksDataWrapper',
    title: 'Tasks',
    sortSettings: {
      defaultSortField: 'statement',
      sortDirection: ''
    },
    dataFields: [
      {name: 'statement', label: 'Task Statement', filterable: true, sortable: true}
    ],
    paginationSettings: {
      itemsPerPage: 10
    },
    headerButtons: [],
    isInnerObject: true
  };

  @ViewChild(NgForm)
  public taskForm: NgForm;

  public displayTasks: Task[] = [];
  public task: Task;
  public taskInDelete: Task;
  public specialCharacters$: Observable<SpecialCharacter[]>;

  private addTaskHeaderButton: LcHeaderButton = {
    actionId: 'newTask', text: 'New', icon: 'fa-plus',
    callback: () => this.onNew(),
    tooltipSettings: {
      text: 'New',
      ariaLabel: 'New Task',
      placement: 'top'
    }
  };
  private copyTaskHeaderButton: LcHeaderButton = {
    actionId: 'copyTask', text: 'Copy', icon: 'fa-copy',
    callback: () => this.startCopy(),
    tooltipSettings: {
      text: 'Copy',
      ariaLabel: 'Copy Task',
      placement: 'top'
    }
  };
  public showTaskCopy: boolean = false;

  constructor(private permissionService: PermissionService,
              private utilService: UtilService,
              private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private notificationService: NotificationService) {
    super();
  }

  public ngOnInit(): void {
    this.setDynamicValues();
    this.loadTasks();
    this.populateDataWrapperHeaderButtons();
    this.specialCharacters$ = this.maintenanceProcedureApiService.getSpecialCharacters();
  }

  private setDynamicValues() {
    this.tasksDataWrapperSettings.id = `${this.procedureTasksId}DataWrapper`;

    if (this.includeLabelInHeader) {
      this.tasksDataWrapperSettings.title = this.label + ' Tasks';
    }

    this.addTaskHeaderButton.tooltipSettings.ariaLabel = `New ${this.label} Task`;
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes && changes.tasks) {
      this.loadTasks();
    }

    if (changes && changes.isEditDisabled) {
      this.populateDataWrapperHeaderButtons();
    }
  }

  private loadTasks(): void {
    if (this.tasksDataWrapper && this.tasksDataWrapper.populateDataList && this.tasks) {
      this.tasksDataWrapper.populateDataList(this.tasks);
    }
  }

  private populateDataWrapperHeaderButtons(): void {
    this.tasksDataWrapperSettings.headerButtons = [];

    if (this.isAllowedToEdit) {
      this.addTaskHeaderButton.isDisabled = this.isEditDisabled;
      this.copyTaskHeaderButton.isDisabled = this.isEditDisabled;
      this.tasksDataWrapperSettings.headerButtons.push(this.addTaskHeaderButton);
      this.tasksDataWrapperSettings.headerButtons.push(this.copyTaskHeaderButton);
    }
  }

  public onCancel(): void {
    this.task = null;
    this.onCancelEdit();
  }

  public onSave(): void {
    if (!this.taskForm.valid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.taskForm));
    } else if (this.task.taskId) {
      this.onUpdateTask();
    } else {
      this.onAddTask();
    }
  }

  private onAddTask(): void {
    this.addTask.emit(this.task);
  }

  public onTaskAddedSuccessfully(): void {
    this.notificationService.successMsg(`Task created successfully`);
    this.reset();
  }

  private onUpdateTask(): void {
    this.updateTask.emit(this.task);
  }

  public onTaskUpdatedSuccessfully(): void {
    this.notificationService.successMsg(`Task updated successfully`);
    this.reset();
  }

  public trackIndex(index: number, task: Task): string {
    return task.taskId;
  }

  private reset(): void {
    this.task = null;
    this.taskInDelete = null;
    this.onCancelEdit();
  }

  public onDelete(task: Task): void {
    this.taskInDelete = task;
    task.isMarkedForDelete = true;
    this.onEdit();
  }

  public onConfirmDelete(): void {
    this.deleteTask.emit(this.taskInDelete);
  }

  public onTaskDeletedSuccessfully(): void {
    this.notificationService.successMsg(`Task deleted successfully`);
    this.reset();
  }

  public onCancelRemove(task: Task): void {
    task.isMarkedForDelete = false;
    this.taskInDelete = null;
    this.onCancelEdit();
  }

  public onNew(): void {
    this.task = new Task();
    this.onEdit();
  }

  public onView(task: Task): void {
    this.task = this.utilService.deepCopy(task);
  }

  public onEditTask(task: Task): void {
    this.task = this.utilService.deepCopy(task);
    this.onEdit();
  }

  public onSaveCopiesComplete(maintenanceProcedure: MaintenanceProcedure): void {
    this.showTaskCopy = false;
    this.onUpdate();
    this.maintenanceProcedureUpdated.emit(maintenanceProcedure);
  }

  private startCopy(): void {
    this.showTaskCopy = true;
    this.onEdit();
  }

  public onCancelCopy(): void {
    this.showTaskCopy = false;
    this.onCancelEdit();
  }
}
