import {
  Component,
  ElementRef, EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  Output,
  QueryList, SimpleChanges,
  ViewChildren
} from '@angular/core';
import {LoggerService, NotificationService} from '../../../../../services/core';
import {CdkDragDrop, moveItemInArray} from '@angular/cdk/drag-drop';
import {MaintenanceProcedureService} from '../../services/maintenance-procedure.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {UtilService} from '../../../../../services/util.service';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {Tasks} from '../../models/tasks.model';
import {v4 as uuid} from 'uuid';

@Component({
  selector: 'lc-tasks',
  templateUrl: './tasks.component.html',
  styleUrls: ['./tasks.component.scss']
})
export class TasksComponent implements OnChanges, OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public tasks: string[] = [];

  @Input()
  public charLimit: number;

  @ViewChildren('moveUpButton', {read: ElementRef}) private moveUpButtons: QueryList<ElementRef>;
  @ViewChildren('moveDownButton', {read: ElementRef}) private moveDownButtons: QueryList<ElementRef>;

  public editElement: string = ElementConstants.ASSET_MAINTENANCE_PROCEDURES_EDIT;
  public updateRpssElement: string = ElementConstants.ASSET_MAINTENANCE_RPSS_PROC_UPDATE;
  public canEdit: boolean;
  public editMode: boolean;
  public isReadOnly: boolean = false;
  public isAnyTaskMarkedForDelete: boolean = false;

  private isProcAuthoritative: boolean;
  public tasksToEdit: Array<Tasks>;
  private originalTasks: Array<Tasks>;

  constructor(public maintenanceProcedureService: MaintenanceProcedureService,
              private permissionService: PermissionService,
              private logger: LoggerService,
              private notificationService: NotificationService,
              public utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.subscribeToRefreshComponents();
    this.maintenanceProcedureService.procSaved = false;
    this.load();
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes?.tasks) {
      this.setTaskLists(this.tasks);
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }


  private load(): void {
    this.isProcAuthoritative = this.maintenanceProcedureService.isCurrentProcedureAuthoritative();
    if (this.isProcAuthoritative) {
      if (this.permissionService.checkElements(this.updateRpssElement)) {
        this.canEdit = true;
      }
    } else {
      if (this.permissionService.checkElements(this.editElement)) {
        this.canEdit = true;
      }
    }
    this.setTaskLists(this.tasks || []);
  }

  private subscribeToRefreshComponents(): void {
    this.logger.info('subscribeTOReloadComponents()');
    this.utilService.subscribeToRefresh(this.destroy$,
      this.maintenanceProcedureService.refreshComponents$,
      this.load.bind(this));
  }

  public onNewTask(): void {
    if (!this.maintenanceProcedureService.newMaintenanceProcedure) {
      this.editTasks();
    }

    this.tasksToEdit.unshift(new Tasks({description: '', isMarkedForDelete: false, isMarkedForEdit: true, id: uuid()}));
  }

  private editTasks(): void {
    this.editMode = true;
    this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
    this.maintenanceProcedureService.procSaved = false;
  }

  private updateTasks(data, successMsg): void {
    this.maintenanceProcedureService.saveTasks(data).pipe(
      takeUntil(this.destroy$)
    ).subscribe(maintenanceProcedure => {
      this.editMode = false;
      this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
      this.maintenanceProcedureService.procSaved = false;
      this.notificationService.successMsg(successMsg);
      this.setTaskLists(maintenanceProcedure.tasks || []);
    });
  }

  private setTaskLists(tasks: string[]) {
    this.originalTasks = tasks.map(task => new Tasks({...Tasks, description: task}));
    this.tasksToEdit = this.utilService.deepCopy(this.originalTasks);
  }

  public onDeleteConfirmation() {
    this.tasksToEdit = this.tasksToEdit.filter(task => !task.isMarkedForDelete);
    this.isAnyTaskMarkedForDelete = false;
  }

  public onSaveTasks(): void {
    if (this.tasksAreValid()) {
      const updateTaskList = this.tasksToEdit.map(task => task.description);
      this.updateTasks(updateTaskList, 'Tasks saved successfully');
    }
  }

  public tasksAreValid(): boolean {
    const isValid = !this.tasksToEdit.some(task => task.description == null || task.description.trim().length === 0);
    if (!isValid) {
      this.notificationService.errorMsg('Task values cannot be blank');
    }
    return isValid;
  }

  public onCancelEdits(): void {
    this.editMode = false;
    this.maintenanceProcedureService.isSectionBeingEdited = this.editMode;
    this.tasksToEdit = this.utilService.deepCopy(this.originalTasks);
  }

  public onDelete(task: Tasks, isForDelete: boolean): void {
    this.isAnyTaskMarkedForDelete = isForDelete;
    task.isMarkedForDelete = isForDelete;
  }

  public taskDropped(event: CdkDragDrop<Tasks[]>): void {
    moveItemInArray(this.tasksToEdit, event.previousIndex, event.currentIndex);
  }

  public trackIndex(index: number): number {
    return index;
  }

  public onEditTasks() {
    this.editTasks();
  }

  public moveItemUp(list: Tasks[], index: number) {
    const id = list[index].id;
    const newIndex = index - 1
    moveItemInArray(list, index, newIndex);
    setTimeout(() => {
      this.moveUpButtons.find(button => button.nativeElement.id === 'moveUpButton' + id)?.nativeElement.focus();
    });
  }

  public moveItemDown(list: Tasks[], index: number) {
    const id = list[index].id;
    const newIndex = index + 1
    moveItemInArray(list, index, newIndex);
    setTimeout(() => {
      this.moveDownButtons.find(button => button.nativeElement.id === 'moveDownButton' + id)?.nativeElement.focus();
    });
  }
}
