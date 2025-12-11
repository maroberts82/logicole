import {Component, EventEmitter, Input, Output, ViewChild} from '@angular/core';
import {SearchInput} from '../../../../../models/search-input.model';
import {Observable, Subject} from 'rxjs';
import {SearchResult} from '../../../../../models/search-result.model';
import {takeUntil, tap} from 'rxjs/operators';
import {CalibrationTask, MaintenanceProcedure, Task, TaskType} from '@lc-maintenance-procedure-models';
import {MaintenanceProcedureApiService} from '../../services/maintenance-procedure-api.service';
import {NgForm} from '@angular/forms';
import {UtilService} from 'app/services/util.service';
import {NotificationService} from '@lc-services/*';
import {SearchCriterion} from '../../../../../models/search-criterion.model';

class MaintenanceProcedureOption extends MaintenanceProcedure {
  public displayText: string;

  constructor(maintenanceProcedure: MaintenanceProcedure) {
    super(maintenanceProcedure);
    this.displayText = `${maintenanceProcedure.procedureTitle} ${maintenanceProcedure.procedureIdentifier}-${maintenanceProcedure.versionNumber}${maintenanceProcedure.isDraft ? '-Draft' : ''}`;
  }
}

@Component({
  selector: 'lc-procedure-task-copy',
  templateUrl: './procedure-task-copy.component.html'
})
export class ProcedureTaskCopyComponent {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  private readonly CALIBRATION = 'Calibration';

  @Input()
  public taskType: string;
  @Input()
  public procedureTaskId: string;
  @Input()
  public maintenanceProcedure: MaintenanceProcedure;
  @Output()
  public cancelCopy: EventEmitter<void> = new EventEmitter<void>();
  @Output()
  public saveCopyComplete: EventEmitter<MaintenanceProcedure> = new EventEmitter<MaintenanceProcedure>();

  @ViewChild('copyTaskForm')
  public copyTaskForm: NgForm;

  public copyFromMaintenanceProcedure: MaintenanceProcedure;
  public allTaskTypeOptions: string[];
  public taskTypeOptions: string[];
  public selectedTaskType: string;
  public tasks: Task[] = [];
  public selectedTasks: Task[] | CalibrationTask[] = [];
  public selectedTaskTextToShow: string;

  constructor(private maintenanceProcedureApiService: MaintenanceProcedureApiService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public searchForMaintenanceProcedures(): (searchInput: SearchInput) => Observable<SearchResult<MaintenanceProcedure>> {
    return (searchInput: SearchInput) => {
      searchInput.searchCriteria.push(this.createTaskTypeFilter());

      return this.maintenanceProcedureApiService.getSiteMaintenanceProcedures(searchInput).pipe(
        tap(value => value.results = value.results.map(mp => new MaintenanceProcedureOption(mp))),
        tap(value => this.selectDefault(value)),
        takeUntil(this.destroy$)
      );
    };
  }

  private createTaskTypeFilter(): SearchCriterion {
    const taskTypeFilter = this.taskType === TaskType.CALIBRATION || this.taskType === TaskType.ACCEPTANCE_CALIBRATION ? 'calibration' : 'other';
    return {method: "in", propName: "taskTypeFilter", propValues: [taskTypeFilter]};
  }

  // maintenanceProcedure isn't being refreshed with new/updated tasks so they aren't available for copy
  // for different task types, so this work around fixes that
  private selectDefault(value: SearchResult<MaintenanceProcedure>): void {
    if (!this.copyFromMaintenanceProcedure) {
      this.copyFromMaintenanceProcedure = value.results.find(mp => mp.id === this.maintenanceProcedure.id);
    }

    this.loadTaskTypes();
  }

  private loadTaskTypes(): void {
    this.maintenanceProcedureApiService.getTaskTypeOptions()
      .pipe(takeUntil(this.destroy$))
      .subscribe(taskTypes => this.setTaskTypeOptions(taskTypes));
  }

  private setTaskTypeOptions(taskTypeOptions: string[]): void {
    this.allTaskTypeOptions = this.filterNeededTaskTypes(taskTypeOptions);
    this.loadTaskTypeOptionsForProcedure();
  }

  private filterNeededTaskTypes(taskTypes: string[]): string[] {
    if (this.isCalibrationTaskType(this.taskType)) {
      return taskTypes.filter(type => this.isCalibrationTaskType(type));
    } else {
      return taskTypes.filter(type => !this.isCalibrationTaskType(type));
    }
  }

  private isCalibrationTaskType(taskType: string): boolean {
    return taskType.includes(this.CALIBRATION);
  }

  private loadTaskTypeOptionsForProcedure(): void {
    this.selectedTasks = [];
    this.selectedTaskTextToShow = null;
    this.selectedTaskType = null;
    this.taskTypeOptions = [].concat(this.allTaskTypeOptions);

    if (this.copyFromMaintenanceProcedure) {
      this.removeTaskTypeIfNullOrEmpty(TaskType.PREVENTIVE_MAINTENANCE, this.copyFromMaintenanceProcedure.preventiveMaintenanceTasks);
      this.removeTaskTypeIfNullOrEmpty(TaskType.CALIBRATION, this.copyFromMaintenanceProcedure.calibrationTasks);
      this.removeTaskTypeIfNullOrEmpty(TaskType.INSPECTION, this.copyFromMaintenanceProcedure.inspectionTasks);
      this.removeTaskTypeIfNullOrEmpty(TaskType.SCHEDULED_PARTS_REPLACEMENT, this.copyFromMaintenanceProcedure.scheduledPartsReplacementTasks);
      this.removeTaskTypeIfNullOrEmpty(TaskType.ACCEPTANCE_INSPECTION, this.copyFromMaintenanceProcedure.acceptanceInspectionTasks);
      this.removeTaskTypeIfNullOrEmpty(TaskType.ACCEPTANCE_CALIBRATION, this.copyFromMaintenanceProcedure.acceptanceCalibrationTasks);

      if (this.taskTypeOptions.length > 0) {
        this.selectedTaskType = this.taskTypeOptions[0];
        this.onSelectTaskType(this.selectedTaskType);
      }
    }
  }

  public onSelectProcedure(): void {
    this.loadTaskTypeOptionsForProcedure();
  }

  private removeTaskTypeIfNullOrEmpty(taskType: string, tasks: Task[]): void {
    if ((!tasks || tasks.length === 0) && this.taskTypeOptions.indexOf(taskType) >= 0) {
      this.taskTypeOptions.splice(this.taskTypeOptions.indexOf(taskType), 1);
    }
  }

  public onSelectTaskType(value?: string): void {
    if (!value) {
      this.selectedTaskType = null;
    }

    this.tasks = this.getTasks();
  }

  public onCancelCopy(): void {
    this.cancelCopy.emit();
  }

  public onSaveCopy(): void {
    if (this.copyTaskForm.valid) {
      if (this.isCalibrationTaskType(this.taskType)) {
        this.copyCalibrationTasks();
      } else {
        this.copyTasks();
      }
    } else {
      let errorsHtml = this.utilService.getFormValidationError(this.copyTaskForm) || '<ul></ul>';
      if (this.selectedTasks.length < 1) {
        errorsHtml = errorsHtml.replace('</ul>', '<li>Task Statement is a required field.</li></ul>');
      }
      this.notificationService.errorMsgWithHtml(errorsHtml);
    }
  }

  private copyCalibrationTasks(): void {
    const tasks: CalibrationTask[] = this.utilService.deepCopy(this.selectedTasks);
    this.maintenanceProcedureApiService.copyCalibrationTasks(this.maintenanceProcedure.id, this.taskType, tasks).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.saveSuccessful(maintenanceProcedure);
    });
  }

  private copyTasks(): void {
    const tasks: CalibrationTask[] = this.utilService.deepCopy(this.selectedTasks);
    this.maintenanceProcedureApiService.copyTasks(this.maintenanceProcedure.id, this.taskType, tasks).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.saveSuccessful(maintenanceProcedure);
    });
  }

  private saveSuccessful(maintenanceProcedure: MaintenanceProcedure): void {
    this.notificationService.successMsg('Tasks Copied Successfully');
    this.saveCopyComplete.emit(maintenanceProcedure);
  }

  private getTasks(): Task[] | CalibrationTask[] {
    if (!this.copyFromMaintenanceProcedure) {
      return;
    }
    let tasks: Task[] | CalibrationTask[];
    switch (this.selectedTaskType) {
      case TaskType.INSPECTION:
        tasks = this.copyFromMaintenanceProcedure.inspectionTasks;
        break;
      case TaskType.PREVENTIVE_MAINTENANCE:
        tasks = this.copyFromMaintenanceProcedure.preventiveMaintenanceTasks;
        break;
      case TaskType.CALIBRATION:
        tasks = this.copyFromMaintenanceProcedure.calibrationTasks;
        break;
      case TaskType.SCHEDULED_PARTS_REPLACEMENT:
        tasks = this.copyFromMaintenanceProcedure.scheduledPartsReplacementTasks;
        break;
      case TaskType.ACCEPTANCE_INSPECTION:
        tasks = this.copyFromMaintenanceProcedure.acceptanceInspectionTasks;
        break;
      case TaskType.ACCEPTANCE_CALIBRATION:
        tasks = this.copyFromMaintenanceProcedure.acceptanceCalibrationTasks;
        break;
      default:
        tasks = [];
    }

    return tasks;
  }

  public onUpdateSelectedTaskTextToShow(): void {
    this.selectedTaskTextToShow = this.selectedTasks && this.selectedTasks.length ? this.selectedTasks[0].text : '';
  }
}
