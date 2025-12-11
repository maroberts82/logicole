import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {WorkOrdersApiService} from '../../../work-orders/services/work-orders-api.service';
import {WorkOrdersService} from '../../../work-orders/services/work-orders.service';
import {Comment} from '../../../work-orders/models/comment.model';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcExportSettings, LcHeaderButton} from '@lc-common-components';
import {takeUntil} from 'rxjs/operators';
import {WorkOrder} from '../../../work-orders/models/work-order.model';
import {LoginService, NotificationService} from '../../../../services/core';
import {UserProfileRef} from '../../../../models/user-profile-ref.model';
import {WorkOrderSurvey} from '../../../work-orders/models/work-order-survey.model';
import {UtilService} from '../../../../services/util.service';
import {ElementConstants} from '../../../../constants';
import {PermissionService} from '../../../../services/permission.service';
import {ServiceRequestService} from '../../services/service-request.service';
import {ServiceRequestApiService} from '../../services/service-request-api.service';

@Component({
  selector: 'lc-service-request-survey',
  templateUrl: './service-request-survey.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class ServiceRequestSurveyComponent implements OnInit, OnChanges, OnDestroy {
  @Input() public workOrder: WorkOrder;
  @Input() public surveyDetailsCardCollapsed: boolean = false;
  @Input()
  public isEditDisabled: boolean;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();

  @ViewChild('workOrderSurveyForm') public workOrderSurveyForm: NgForm;
  @ViewChild('workOrderSurveyCommentsForm') public workOrderSurveyCommentsForm: NgForm;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public surveyRatingOptions: Array<string> = [];
  public rating: string = '';
  public isSurveyLoading: boolean;
  public isRatingEmpty: boolean = true;
  public isScoreEmpty: boolean = true;
  public surveyDetailsBeingEdited: boolean = false;
  public hasServiceRequestSurveyPermission: boolean;
  public isAllowedToUpdateSurvey: boolean;
  public newComment: Comment;
  public commentsInEdit: Map<string, Comment> = new Map<string, Comment>();
  public displaySurveyComments: Array<Comment> = [];
  public maxDateToday: Date = new Date();

  @ViewChild(LcDataWrapperComponent)
  private surveyCommentsDataWrapperComponent: LcDataWrapperComponent;

  private surveyCommentsExportSettings: LcExportSettings = {
    generateHeaders: true,
    fileName: 'workOrderSurveyComments',
    columns: [
      {fieldName: 'userDisplay', header: 'Name'},
      {fieldName: 'created', header: 'Created'},
      {fieldName: 'text', header: 'Comment'}
    ]
  };

  private newCommentHeaderButton: LcHeaderButton = {
    actionId: 'newComment', text: 'New', icon: 'fa-plus'
  };

  public surveyCommentsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'surveyCommentsDataWrapper',
    title: 'Comments',
    headerButtons: [],
    isInnerObject: true,
    filterSettings: {
      fields: [
        'userDisplay',
        'created',
        'text'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'userDisplay', label: 'Name'},
        {name: 'created', label: 'Created Date'},
        {name: 'text', label: 'Comment'}
      ],
      sortDirection: '-',
      defaultSortField: 'created'
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    exportSettings: this.surveyCommentsExportSettings,
    showRefresh: true
  };

  constructor(public workOrderService: WorkOrdersService,
              public serviceRequestService: ServiceRequestService,
              private workOrderApiService: WorkOrdersApiService,
              private serviceRequestApiService: ServiceRequestApiService,
              private loginService: LoginService,
              private notificationService: NotificationService,
              public utilService: UtilService,
              private permissionService: PermissionService) {
  }

  public ngOnInit(): void {
    this.loadSurvey();

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrderService.updatePermissions$,
      this.updatePermissions.bind(this));
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.workOrder) {
      this.loadSurvey();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private updatePermissions(): void {
    this.isAllowedToUpdateSurvey = false;
    if (this.workOrder) {
      const isServiceRequest: boolean = (this.workOrder.isServiceRequest !== null) ? this.workOrder.isServiceRequest : false;
      const isAboveReviewStep: boolean = this.workOrder.workflowState.currentPosition > 2;
      this.hasServiceRequestSurveyPermission = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_SURVEY_EDIT)
        && isServiceRequest && isAboveReviewStep;
      if (this.workOrder.workOrderSurvey !== null && this.workOrder.workOrderSurvey.userProfileRef !== null) {
        if (this.loginService.getCurrentUser().profile.id === this.workOrder.workOrderSurvey.userProfileRef.id) {
          this.isAllowedToUpdateSurvey = true;
        }
      } else {
        this.isAllowedToUpdateSurvey = true;
      }
    }
  }

  private updateScoreAndRating(): void {
    this.isRatingEmpty = this.utilService.isNullOrEmpty(this.workOrder.workOrderSurvey.rating);
    this.isScoreEmpty = this.utilService.isNullOrEmpty(this.workOrder.workOrderSurvey.score);
  }

  private loadSurvey(): void {
    this.isSurveyLoading = true;
    this.loadSurveyRatingDropdown();
    if (this.serviceRequestService.currentServiceRequest.id) {
      this.loadSurveyDetails(this.serviceRequestService.currentServiceRequest.id);
    }
    this.isSurveyLoading = false;
  }

  private loadSurveyDetails(workOrderId: string): void {
    this.workOrderService.findById(workOrderId).pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.workOrder = workOrder;
      this.updatePermissions();
      this.updateDataWrapperButtons();
      this.updateScoreAndRating();
      if (this.workOrder.workOrderSurvey !== null && this.workOrder.workOrderSurvey.comments !== null) {
        this.workOrder.workOrderSurvey.comments = this.mapExtraFieldsForExport(workOrder.workOrderSurvey.comments);
        this.updateSurveyCommentsDataList();
      }
    });
  }

  private loadSurveyRatingDropdown() {
    this.workOrderService.getSurveyRating()
      .pipe(takeUntil(this.destroy$))
      .subscribe(data => {
        this.surveyRatingOptions = data;
      });
  }

  private populateComments(comments: Array<Comment>): void {
    if (comments) {
      this.workOrder.workOrderSurvey.comments = comments.length ? comments : [];
      this.updateSurveyCommentsDataList();
    }
  }

  private updateSurveyCommentsDataList(): void {
    this.displaySurveyComments = this.mapExtraFieldsForExport(this.workOrder.workOrderSurvey.comments);
    if (this.surveyCommentsDataWrapperComponent && this.surveyCommentsDataWrapperComponent.populateDataList) {
      this.surveyCommentsDataWrapperComponent.populateDataList(this.displaySurveyComments);
    }
  }

  private loadEditSurvey(): void {
    this.workOrderService.editWorkOrder = this.utilService.deepCopy(this.workOrder);
    this.workOrderService.editWorkOrder.workOrderSurvey = new WorkOrderSurvey();
    this.workOrderService.editWorkOrder.workOrderSurvey.userProfileRef = new UserProfileRef();
    if (this.workOrder.workOrderSurvey &&
      this.workOrder.workOrderSurvey.userProfileRef) {
      this.workOrderService.editWorkOrder.workOrderSurvey = this.utilService.deepCopy(this.workOrder.workOrderSurvey);
    } else {
      const userProfile: UserProfileRef = new UserProfileRef();
      userProfile.id = this.loginService.getCurrentUser().profile.id;
      userProfile.fullName = this.loginService.getCurrentUser().profile.lastName + ', ' + this.loginService.getCurrentUser().profile.firstName;
      this.workOrderService.editWorkOrder.workOrderSurvey.surveyDate = new Date();
      this.workOrderService.editWorkOrder.workOrderSurvey.userProfileRef = userProfile;
      this.workOrderService.editWorkOrder.workOrderSurvey.respondentName =
        this.loginService.getCurrentUser().profile.firstName + ' ' + this.loginService.getCurrentUser().profile.lastName;
    }
    this.surveyDetailsBeingEdited = true;
  }

  public updateDataWrapperButtons(): void {
    this.surveyCommentsDataWrapperSettings.headerButtons = [];
    if (!this.newComment && this.hasServiceRequestSurveyPermission && this.isAllowedToUpdateSurvey) {
      this.surveyCommentsDataWrapperSettings.headerButtons.push(this.newCommentHeaderButton);
    }
  }

  private mapExtraFieldsForExport(comments: Comment[]): Comment[] {
    return comments.map(comment => {
      let userDisplay: string = '';
      if (!this.utilService.isNullOrEmpty(comment.firstName)) {
        userDisplay += comment.firstName;
      }
      if (!this.utilService.isNullOrEmpty(comment.lastName)) {
        userDisplay += ' ' + comment.lastName;
      }

      return {
        ...comment,
        userDisplay: userDisplay
      };
    });
  }

  public onCommentsDisplayUpdated(comments: Comment[]): void {
    if (comments) {
      this.displaySurveyComments = comments.length ? comments : [];
    }
  }

  public onValidateSurveyComment(): boolean {
    return this.isRatingEmpty ? true : this.isScoreEmpty ? true : this.workOrderSurveyCommentsForm.invalid;
  }

  public onRatingChanged(rating: string): void {
    this.isRatingEmpty = this.utilService.isNullOrEmpty(rating);
  }

  public onScoreChanged(score: number): void {
    this.isScoreEmpty = this.utilService.isNullOrEmpty(score);
  }

  public onRefreshSurveyComments(): void {
    this.loadSurvey();
  }

  public onSaveSurvey() {
    this.saveSurvey();
  }

  public onEditSurvey(): void {
    this.loadEditSurvey();
    this.editTriggered.emit(true);
  }

  public onCancelEditSurvey() {
    this.surveyDetailsBeingEdited = false;
    this.updateScoreAndRating();
    this.editTriggered.emit(false);
  }

  public onNewSurveyComment(): void {
    if (this.isEditDisabled) {
      this.notificationService.warningMsg('Cannot add while another area is being edited');
      return;
    } else {
      this.newComment = new Comment();
      this.newComment.created = new Date();
      this.newComment.action = this.workOrder.workflowState.currentStep.previousActionName;
      this.newComment.step = this.workOrder.workflowState.currentStep.name;
      this.newComment.firstName = this.loginService.getCurrentUser().profile.firstName;
      this.newComment.lastName = this.loginService.getCurrentUser().profile.lastName;
      this.newComment.userId = this.loginService.getCurrentUser().profile.id;
      this.updateDataWrapperButtons();
      this.editTriggered.emit(true);
    }
  }

  public onAddSurveyComment(): void {
    if (this.surveyDetailsBeingEdited && this.workOrder.workOrderSurvey.comments === null) {
      this.saveSurveyAndAddComment(this.newComment);
    } else {
      this.addComment(this.newComment);
    }
  }

  public onCancelNewSurveyComment(): void {
    this.newComment = null;
    this.updateDataWrapperButtons();
    this.editTriggered.emit(false);
  }

  public onEditSurveyComment(comment: Comment): void {
    this.commentsInEdit.set(comment.id, this.utilService.deepCopy(comment));
    this.editTriggered.emit(true);
  }

  public onSaveSurveyComment(comment: Comment): void {
    this.saveComment(comment);
  }

  public onCancelEditSurveyComment(comment: Comment): void {
    this.commentsInEdit.delete(comment.id);
    this.updateDataWrapperButtons();
    this.editTriggered.emit(false);
  }

  public onRemoveSurveyComment(comment: Comment): void {
    comment.isMarkedForDelete = true;
    this.editTriggered.emit(true);
  }

  public onConfirmRemoveSurveyComment(comment: Comment): void {
    this.removeComment(comment);
  }

  public onCancelRemoveSurveyComment(comment: Comment): void {
    comment.isMarkedForDelete = false;
    this.editTriggered.emit(false);
  }

  private saveSurvey(): void {
    if (this.isSurveyValid()) {
      this.workOrderService.updateWorkOrderSurvey().pipe(
        takeUntil(this.destroy$)
      ).subscribe(workOrder => {
        this.workOrder = workOrder;
        this.serviceRequestService.refreshServiceRequests$.next(true);
        this.onCancelEditSurvey();
        this.notificationService.successMsg('Work Order Survey saved successfully');
      });
      this.editTriggered.emit(false);
    }
  }

  private saveSurveyAndAddComment(comment: Comment): void {
    if (this.isSurveyValid() && this.isSurveyCommentValid()) {
      this.workOrderService.updateWorkOrderSurvey().pipe(
        takeUntil(this.destroy$)
      ).subscribe(output => {
        this.workOrderService.addSurveyComment(output.id, comment)
          .pipe(takeUntil(this.destroy$))
          .subscribe(workOrder => {
            this.workOrder = workOrder;
            this.populateComments(workOrder.workOrderSurvey.comments);
            this.serviceRequestService.refreshServiceRequests$.next(true);
            this.onCancelEditSurvey();
            this.onCancelNewSurveyComment();
            this.notificationService.successMsg('Work Order Survey and comment saved successfully');
          });
      });
      this.editTriggered.emit(false);
    }
  }

  private addComment(comment: Comment): void {
    if (this.isSurveyCommentValid()) {
      this.workOrderService.addSurveyComment(this.workOrder.id, comment).pipe(
        takeUntil(this.destroy$)
      ).subscribe(workOrder => {
        this.populateComments(workOrder.workOrderSurvey.comments);
        this.serviceRequestService.refreshServiceRequests$.next(true);
        this.onCancelNewSurveyComment();
        this.notificationService.successMsg('Work Order Survey comment added successfully');
      });
      this.editTriggered.emit(false);
    }
  }

  private removeComment(comment: Comment): void {
    this.workOrderService.removeSurveyComment(this.workOrder.id, comment).pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.populateComments(workOrder.workOrderSurvey.comments);
      this.serviceRequestService.refreshServiceRequests$.next(true);
      this.onCancelEditSurveyComment(comment);
      this.notificationService.successMsg('Work Order Survey comment removed successfully');
    });
    this.editTriggered.emit(false);
  }

  private saveComment(comment: Comment): void {
    if (this.isSurveyCommentValid()) {
      this.workOrderService.saveSurveyComment(this.workOrder.id, comment).pipe(
        takeUntil(this.destroy$)
      ).subscribe(workOrder => {
        this.populateComments(workOrder.workOrderSurvey.comments);
        this.serviceRequestService.refreshServiceRequests$.next(true);
        this.onCancelEditSurveyComment(comment);
        this.notificationService.successMsg('Work Order Survey comment save successfully');
      });
      this.editTriggered.emit(false);
    }
  }

  private isSurveyValid(): boolean {
    if (this.workOrderSurveyForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.workOrderSurveyForm));
      return false;
    }
    return true;
  }

  private isSurveyCommentValid(): boolean {
    if (this.workOrderSurveyCommentsForm.invalid) {
      this.notificationService.errorMsgWithHtml(
        this.utilService.getFormValidationError(this.workOrderSurveyCommentsForm));
      return false;
    }
    return true;
  }
}
