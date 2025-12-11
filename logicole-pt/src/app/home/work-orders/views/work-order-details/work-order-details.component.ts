import {Component, OnDestroy, OnInit} from '@angular/core';
import {WorkOrdersService} from '../../services/work-orders.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {Attachment, Note} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LoggerService, NotificationService} from '@lc-services/*';
import {Transition} from '@uirouter/core';
import {PermissionService} from '../../../../services/permission.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {WorkOrder} from '../../models/work-order.model';
import {WorkflowStepName} from '../../constants/workflow-step-name.enum';
import {UtilService} from '../../../../services/util.service';

@Component({
  selector: 'lc-work-order-details',
  templateUrl: './work-order-details.component.html'
})
export class WorkOrderDetailsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public readonly DETAILS_TAB = 'details';
  public readonly ATTACHMENTS_TAB = 'attachments';
  public readonly PARTS_AND_MATERIAL_TAB = 'partsAndMaterialTab';
  public readonly ASSOCIATED_RECORDS_TAB = 'associatedWorkOrdersTab';
  public readonly COST_ASSIGNMENT_TAB = 'costAssignmentTab';
  public readonly NOTES_TAB = 'notes';
  public readonly WORKFLOW_HISTORY_TAB = 'workflowHistoryTab';
  public readonly SURVEY_TAB = 'surveyTab';
  public readonly EQUIPMENT_TAB = 'equipmentTab';
  public readonly SPACE_TAB = 'spaceTab';
  public readonly IMPACTS_TAB = 'impactsTab';
  public activeTab;

  public maxFileSize: number;
  public hasNotesAddPermission: boolean;
  public hasAttachmentsAddPermission: boolean;
  public hasEditDetailsElementPermission: boolean;
  public hasServiceRequestSurveyPermission: boolean;
  public documentTypes: string[] = [];

  public workOrder: WorkOrder;
  public selectedWorkOrderIds: string[];
  public isChildInEdit: boolean = false;

  constructor(private navigationService: StateNavigationService,
              public workOrderService: WorkOrdersService,
              private logger: LoggerService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private utilService: UtilService,
              private transition: Transition) {
  }

  public ngOnInit(): void {
    if (this.transition.params()) {
      let idParam = this.transition.params().id;
      if (idParam === 'multi') {
        this.selectedWorkOrderIds = this.workOrderService.pagedWorkOrderIds;
        idParam = this.selectedWorkOrderIds[0];
      }
      this.loadWorkOrder(idParam);
    } else {
      this.activeTab = this.DETAILS_TAB;
    }
    this.hasEditDetailsElementPermission = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_DETAILS_EDIT);
    this.workOrderService.getMaxPostSize().pipe(takeUntil(this.destroy$)).subscribe(value => this.maxFileSize = value);
    this.workOrderService.getDocumentTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.documentTypes = result;
      });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private updatePermissions(): void {
    if (this.hasEditDetailsElementPermission && this.workOrder) {
      //let isServiceRequest: boolean;
      let isAboveReviewStep: boolean = false;
      this.workOrderService.checkIfAllowedToEditWorkOrder(this.workOrder.id).pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          //isServiceRequest = (this.workOrder.isServiceRequest !== null) ? this.workOrder.isServiceRequest : false;
          if (this.utilService.isNullOrUndefined(this.workOrder.workflowState)) {
            isAboveReviewStep = true;
          } else if (this.workOrder.workflowState?.currentPosition) {
            isAboveReviewStep = (this.workOrder.workflowState?.currentPosition || -1) > 2;
          }

          this.hasNotesAddPermission = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_NOTES_ADD)
            && this.workOrderService.isAllowedToEditWorkOrder;
          this.hasAttachmentsAddPermission = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_ATTACHMENTS_ADD)
            && this.workOrderService.isAllowedToEditWorkOrder;
          this.hasServiceRequestSurveyPermission = (isAboveReviewStep &&
            this.permissionService.checkElements(ElementConstants.WORK_ORDERS_SURVEY_EDIT));
        });
    }
  }

  private loadWorkOrder(id: string): void {
    this.workOrderService.findById(id).pipe(
      takeUntil(this.destroy$)
    ).subscribe(workOrder => {
      this.workOrder = workOrder;
      this.activeTab = this.setActiveTab(workOrder);
      this.updatePermissions();
    }, error => this.processLoadError(error));
  }

  private setActiveTab(workOrder: WorkOrder): string {
    let activeTab: string;
    if (this.utilService.isNullOrUndefined(this.activeTab)) {
      switch (workOrder.workflowState?.currentStep?.name) {
        case WorkflowStepName.QUALITY_CONTROL:
        case WorkflowStepName.QUALITY_ASSURANCE:
        case WorkflowStepName.FINAL_ACCEPTANCE:
          activeTab = this.workOrderService.isComingFromDashboard ? this.WORKFLOW_HISTORY_TAB : this.DETAILS_TAB;
          break;
        default:
          activeTab = this.DETAILS_TAB;
          break;
      }
    } else {
      activeTab = this.activeTab;
    }
    return activeTab;
  }

  public onBack(): void {
    this.navigationService.back();
  }

  public saveAttachment(attachment: Attachment): void {
    this.workOrderService.saveAttachment(this.workOrder.id, attachment).pipe(
      takeUntil(this.destroy$)
    ).subscribe(response => {
      const attachmentIndex = this.workOrder.attachments.findIndex(a => a.fileRef.fileId === attachment.fileRef.fileId);
      this.workOrder.attachments[attachmentIndex] = response;
      this.notificationService.successMsg('Attachment saved successfully');
    });
  }

  public addAttachment(attachment: Attachment): void {
    this.workOrderService.saveAttachment(this.workOrder.id, attachment).pipe(
      takeUntil(this.destroy$)
    ).subscribe(response => {
      this.workOrder.attachments.push(response);
      this.notificationService.successMsg('Attachment saved successfully');
    });
  }

  public removeAttachment(attachmentId: string): void {
    this.workOrderService.removeAttachment(this.workOrder.id, attachmentId).pipe(
      takeUntil(this.destroy$)
    ).subscribe(response => {
      this.workOrder.attachments = response;
      this.notificationService.successMsg('Attachment removed successfully');
    });
  }

  public onAddNote(note: Note): void {
    this.workOrderService.addNote(this.workOrder.id, note).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.workOrder.notes = response.notes;
      this.notificationService.successMsg('Note added successfully');
    });
  }

  public onSaveNote(note: Note): void {
    this.workOrderService.saveNote(this.workOrder.id, note).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.workOrder.notes = response.notes;
      this.notificationService.successMsg('Note saved successfully');
    });
  }

  public onRemoveNote(note: Note): void {
    this.workOrderService.removeNote(this.workOrder.id, note).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.workOrder.notes = response.notes;
      this.notificationService.successMsg('Note removed successfully');
    });
  }

  public generateUnscheduledWorkRequestForm() {
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_DETAILS_FORM_GENERATION, {id: [this.workOrder.id]});
  }

  private processLoadError(error: any) {
    if (error.error.indexOf('Unauthorized access') > 0) {
      this.notificationService.errorMsg('Unauthorized access');
    } else {
      this.notificationService.errorMsg('An unexpected error occurred');
    }
    this.navigationService.navigateToState(RouteConstants.WORK_ORDER_SEARCH);
  }

  public loadPagedWorkOrder(page: number) {
    const id = this.getPagedWorkOrderId(page);
    this.loadWorkOrder(id);
  }

  public getPagedWorkOrderId(pageNumber: number): string {
    const index = pageNumber - 1;
    if (index < this.selectedWorkOrderIds.length) {
      return this.selectedWorkOrderIds[index];
    } else {
      this.logger.error('Invalid work order id index');
      return null;
    }
  }

  public refreshWorkOrder(): void {
    this.loadWorkOrder(this.workOrder.id);
  }
}
