import {Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {Observable} from 'rxjs';
import {CalibrationTask, MaintenanceProcedure, SpecialCharacter} from '@lc-maintenance-procedure-models';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {NgForm} from '@angular/forms';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {NotificationService} from '@lc-services/*';
import {BaseMaintenanceComponent} from '../../../components/base-maintenance/base-maintenance.component';

@Component({
  selector: 'lc-procedure-calibration-tasks',
  templateUrl: './procedure-calibration-tasks.component.html'
})
export class ProcedureCalibrationTasksComponent extends BaseMaintenanceComponent<CalibrationTask> implements OnInit, OnChanges {
  @Input()
  public procedureTasksId: string;
  @Input()
  public label: string;
  @Input()
  public tasks: CalibrationTask[];
  @Input()
  public isAllowedToEdit: boolean = false;
  @Input()
  public includeLabelInHeader: boolean = false;
  @Input()
  public maintenanceProcedure: MaintenanceProcedure;
  @Input()
  public taskType: string;
  @Output()
  public addTask: EventEmitter<CalibrationTask> = new EventEmitter<CalibrationTask>();
  @Output()
  public updateTask: EventEmitter<CalibrationTask> = new EventEmitter<CalibrationTask>();
  @Output()
  public deleteTask: EventEmitter<CalibrationTask> = new EventEmitter<CalibrationTask>();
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
      {name: 'statement', label: 'Task Statement', filterable: true, sortable: true},
      {name: 'acceptableValuesText', label: 'Acceptable Values', filterable: true, sortable: true},
      {name: 'testPoint', label: 'Test Points', filterable: true, sortable: true}
    ],
    paginationSettings: {
      itemsPerPage: 10
    },
    headerButtons: [],
    isInnerObject: true
  };

  @ViewChild(NgForm)
  public taskForm: NgForm;

  public displayTasks: CalibrationTask[] = [];
  public task: CalibrationTask;
  public taskInDelete: CalibrationTask;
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

  protected editDisabledHasChanged(): void {
    this.populateDataWrapperHeaderButtons();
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

  public onNew(): void {
    this.task = new CalibrationTask();
    this.onEdit();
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

  public trackIndex(index: number, task: CalibrationTask): string {
    return task.taskId;
  }

  private reset(): void {
    this.task = null;
    this.taskInDelete = null;
    this.loadTasks();
    this.onCancelEdit();
  }

  public onDelete(task: CalibrationTask): void {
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

  public onCancelRemove(task: CalibrationTask): void {
    task.isMarkedForDelete = false;
    this.taskInDelete = null;
    this.onCancelEdit();
  }

  public onView(task: CalibrationTask): void {
    this.task = this.utilService.deepCopy(task);
  }

  public onEditTask(task: CalibrationTask): void {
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
