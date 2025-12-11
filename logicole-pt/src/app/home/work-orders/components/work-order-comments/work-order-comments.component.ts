import {
  Component,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  Output,
  SimpleChanges,
  ViewChild
} from '@angular/core';
import {Subject} from 'rxjs';
import {WorkOrdersService} from '../../services/work-orders.service';
import {Comment} from '../../models/comment.model';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcExportSettings, LcHeaderButton} from '@lc-common-components';
import {takeUntil} from 'rxjs/operators';
import {LoginService, NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {PermissionService} from '../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {WorkOrder} from '../../models/work-order.model';
import {WorkflowStepName} from '../../constants/workflow-step-name.enum';

@Component({
  selector: 'lc-work-order-comments',
  templateUrl: './work-order-comments.component.html'
})
export class WorkOrderCommentsComponent implements OnInit, OnChanges, OnDestroy {

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public isEditDisabled: boolean = false;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();

  private destroy$: Subject<boolean> = new Subject<boolean>();
  public newComment: Comment;
  public commentsInEdit: Map<string, Comment> = new Map<string, Comment>();
  public displayComments: Array<Comment> = [];
  public minDate: Date = new Date();
  public workflowStepList: Array<string> = [];
  public selectedWorkflowStep;
  public workflowStepPlaceholder: string;
  public loadingWorkflowStepList: boolean = false;
  public showDeleteActions: boolean = false;

  public isAllowedToUpdateCommentElement: boolean;
  public isAllowedToRemoveCommentElement: boolean;
  public isAllowedToAddCommentElement: boolean;

  @ViewChild(LcDataWrapperComponent, {static: true})
  private commentsDataWrapperComponent: LcDataWrapperComponent;

  private commentsExportSettings: LcExportSettings = {
    generateHeaders: true,
    fileName: 'workOrderComments',
    columns: [
      {fieldName: 'step', header: 'Step'},
      {fieldName: 'action', header: 'Action'},
      {fieldName: 'text', header: 'Comment'},
      {fieldName: 'followUpDate', header: 'Follow Up'},
      {fieldName: 'user', header: 'User'},
      {fieldName: 'created', header: 'Created'}
    ]
  };

  private newCommentHeaderButton: LcHeaderButton = {
    actionId: 'newComment', text: 'New', icon: 'fa-plus', isDisabled: this.isEditDisabled,
    tooltipSettings: {
      text: 'New Comment',
      placement: 'top',
      ariaLabel: 'New Comment'
    }
  };

  public commentDataWrapperSettings: LcDataWrapperSettings = {
    id: 'commentDataWrapper',
    title: 'Comments',
    headerButtons: [],
    isInnerObject: true,
    filterSettings: {
      fields: [
        'created',
        'text',
        'user',
        'followUpDate'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'step', label: 'Step'},
        {name: 'action', label: 'Action'},
        {name: 'text', label: 'Comment'},
        {name: 'followUpDate', label: 'Follow Up'},
        {name: 'user', label: 'User'},
        {name: 'created', label: 'Created'}
      ],
      sortDirection: '-',
      defaultSortField: 'created'
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    exportSettings: this.commentsExportSettings,
    showRefresh: true
  };

  constructor(public loginService: LoginService,
              public workOrdersService: WorkOrdersService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.updatePermissions();
    this.prepare();

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrdersService.refreshWorkOrders$,
      this.updateDataList.bind(this));

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrdersService.refreshComments$,
      this.onRefreshComments.bind(this));

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrdersService.updatePermissions$,
      this.updatePermissions.bind(this));
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes) {
      if (changes.workOrder) {
        this.prepare();
      }
      if (changes.isEditDisabled) {
        this.newCommentHeaderButton.isDisabled = changes.isEditDisabled.currentValue;
      }
    }

    if (changes && changes.isEditDisabled) {
      this.updateDataWrapperButtons();
    }
  }

  private prepare(): void {
    this.populateWorkflowStepList();
    this.workOrder.comments = this.mapExtraFields(this.workOrder.comments);
    this.updateDataList();
  }

  public updateDataWrapperButtons(): void {
    this.commentDataWrapperSettings.headerButtons = [];

    if (this.isAllowedToAddCommentElement && !this.utilService.isNullOrEmpty(this.workOrder.workflowState)) {
      this.newCommentHeaderButton.isDisabled = this.isEditDisabled;
      this.commentDataWrapperSettings.headerButtons.push(this.newCommentHeaderButton);
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onCommentsDisplayUpdated(comments: Comment[]): void {
    if (comments) {
      this.displayComments = comments;
    }
  }

  private populateComments(comments: Array<Comment>): void {
    this.workOrder.comments = comments;
    this.updateDataList();
  }

  private populateWorkflowStepList(): void {
    this.loadingWorkflowStepList = true;
    if (!this.utilService.isNullOrEmpty(this.workOrder.workflowState?.workflowStepHistories)) {
      this.workflowStepList = [];
      this.workOrder.workflowState.workflowStepHistories.forEach(history => {
        this.workflowStepList.push(history.workflowStepDefinition.name + ' - ' + history.workflowActionName);
      });
    }
    this.workflowStepPlaceholder = (this.workflowStepList.length === 0) ? '' : 'Select a Workflow step...';
    this.loadingWorkflowStepList = false;
  }

  private updateDataList(): void {
    let comments: Array<Comment> = this.workOrder.comments;
    comments = this.mapExtraFields(comments);
    this.commentsDataWrapperComponent.populateDataList(comments);
  }

  private mapExtraFields(comments: Comment[]) {
    return comments.map(comment => {
      let user: string = '';

      if (comment.firstName) {
        user += comment.firstName;
      }

      if (comment.lastName) {
        user += ' ' + comment.lastName;
      }

      return {
        ...comment,
        user: user,
        isQualityComment: this.isQualityComment(comment)
      };
    });
  }

  public onNewComment(): void {
    this.newComment = new Comment();
    this.editTriggered.emit(true);
  }

  public onCancelNewComment(): void {
    this.newComment = null;
    this.selectedWorkflowStep = null;
    this.editTriggered.emit(false);
  }

  public onAddComment(): void {
    this.workOrdersService.addComment(this.workOrder.id, this.newComment).pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.onCancelNewComment();
      this.populateComments(workOrder.comments);
      this.notificationService.successMsg('Comment added successfully');
    });
    this.editTriggered.emit(false);
  }

  public onRefreshComments(): void {
    this.workOrdersService.findById(this.workOrder.id).pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.populateComments(workOrder.comments);
      this.populateWorkflowStepList();
    });
  }

  public onSaveComment(comment: Comment): void {
    this.workOrdersService.saveComment(this.workOrder.id, comment).pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.onCancelEdit(comment);
      this.populateComments(workOrder.comments);
      this.notificationService.successMsg('Comment saved successfully');
    });
  }

  public onCancelEdit(comment: Comment): void {
    this.commentsInEdit.delete(comment.id);
    this.showDeleteActions = false;
    this.editTriggered.emit(false);
  }

  public onRemoveComment(comment: Comment): void {
    comment.isMarkedForDelete = true;
    this.showDeleteActions = true;
  }

  public onCancelRemoveComment(comment: Comment): void {
    comment.isMarkedForDelete = false;
    this.showDeleteActions = false;
  }

  public onConfirmRemoveComment(comment: Comment): void {
    this.workOrdersService.removeComment(this.workOrder.id, comment).pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.showDeleteActions = false;
      this.onCancelEdit(comment);
      this.populateComments(workOrder.comments);
      this.notificationService.successMsg('Comment removed successfully');
    });
  }

  public onEditComment(comment: Comment): void {
    this.commentsInEdit.set(comment.id, this.utilService.deepCopy(comment));
    this.showDeleteActions = true;
    this.editTriggered.emit(true);
  }

  public onWorkflowStepValueChange(comment: Comment, value: string): void {
    if (!this.utilService.isNullOrEmpty(value)) {
      const values: string[] = value.split('-');
      if (values.length > 0) {
        comment.step = values[0].trim();
        comment.action = values[1].trim();
      }
      this.selectedWorkflowStep = value;
    }
  }

  private updatePermissions(): void {
    this.isAllowedToAddCommentElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_COMMENTS_ADD)
      && this.workOrdersService.isAllowedToEditWorkOrder;
    this.isAllowedToUpdateCommentElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_COMMENTS_UPDATE)
      && this.workOrdersService.isAllowedToEditWorkOrder;
    this.isAllowedToRemoveCommentElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_COMMENTS_REMOVE)
      && this.workOrdersService.isAllowedToEditWorkOrder;

    this.updateDataWrapperButtons();
  }

  private isQualityComment(comment: Comment): boolean {
    return comment && (comment.step === WorkflowStepName.QUALITY_CONTROL || comment.step === WorkflowStepName.QUALITY_ASSURANCE);
  }
}
