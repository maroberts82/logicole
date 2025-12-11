import {Component, EventEmitter, Input, OnDestroy, OnInit, Optional, Output} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {NgForm} from '@angular/forms';
import {WorkflowAction} from '../models/workflow-action.model';
import {WorkflowItem} from '../models/workflow-item';
import {WorkflowService} from '../../../services/workflow.service';
import {PermissionService} from '../../../services/permission.service';
import {UtilService} from '../../../services/util.service';
import {NotificationService} from '../../../services/core';

@Component({
  selector: 'lc-workflow-actions',
  templateUrl: './lc-workflow-actions.component.html'
})
export class LcWorkflowActionsComponent implements OnInit, OnDestroy {
  @Input() public actionHasForm: string[] = [];
  @Input() public hideActionMessage: string[] = [];
  @Input() public isDisabled: boolean;
  @Output() public beforeAction: EventEmitter<string> = new EventEmitter();
  @Output() public actionError: EventEmitter<string> = new EventEmitter();
  @Output() public actionSuccess: EventEmitter<WorkflowItem> = new EventEmitter();
  @Output() public cancelAction: EventEmitter<string> = new EventEmitter();
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public selectedAction: WorkflowAction;

  constructor(public workflowService: WorkflowService,
              @Optional() public actionForm: NgForm,
              private permissionService: PermissionService,
              private utilService: UtilService,
              private notificationService: NotificationService) {
  }

  public ngOnInit(): void {
    this.workflowService.onError.subscribe(error => this.actionError.next(error));
    this.workflowService.onSuccess.subscribe(workflowItem => this.onActionSuccess(workflowItem));
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onSelectAction(action: WorkflowAction): void {
    if (this.actionHasForm.indexOf(action.name) >= 0) {
      this.selectedAction = action;
      this.beforeAction.emit(action.name);
    } else {
      this.onAction(action);
    }
  }

  public onAction(action: WorkflowAction): void {
    if (this.isActionValid()) {
      this.workflowService.performAction(action, this.hideActionMessage.indexOf(action.name) >= 0)
        .pipe(takeUntil(this.destroy$)).subscribe();
    }
  }

  public isActionValid(): boolean {
    if (this.actionForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.actionForm));
    }

    return this.actionForm.valid;
  }

  public onActionSuccess(workflowItem: WorkflowItem): void {
    this.selectedAction = null;
    this.actionSuccess.next(workflowItem);
  }

  public onCancelAction(): void {
    this.cancelAction.next(this.selectedAction.name);
    this.selectedAction = null;
  }
}
