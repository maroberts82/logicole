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
import {RequirementReviewComment} from '../../models/requirement-workflow/requirement-review-comment';
import {LoginService, NotificationService} from '@lc-services/*';
import {RequirementReviewSummary} from '../../models/requirement-workflow/requirement-review-summary';
import {RequirementWorkflowActions} from '../../models/requirement-workflow/requirement-workflow-actions.enum';
import {RequirementsApiService} from '../../../services/requirements-api.service';
import {Requirement} from '../../models/requirement.model';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {Observable, Subject} from 'rxjs';
import {RequirementsService} from '../../../services/requirements.service';
import {WorkflowActionButton} from '../../models/requirement-workflow/workflow-action-button';
import {WorkflowAction} from '../../../../../common-components/lc-workflow/models/workflow-action.model';
import {RequirementReview} from '../../models/requirement-workflow/requirement-review';
import {ReviewStatus} from '../../constants/review-status';
import {UtilService} from '../../../../../services/util.service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcExportSettings, LcHeaderButton} from '@lc-common-components';
import {DmlesDateTimePipe} from '../../../../../pipes/dmles-date-time.pipe';
import {PermissionService} from '../../../../../services/permission.service';
import {ContentConstants, ElementConstants} from '@lc-constants/*';
import {RequirementWorkflowActionInput} from '../../models/requirement-workflow/requirement-workflow-action-input.model';
import {WorkflowStep} from '../../../../../common-components/lc-workflow/models/workflow-step.model';
import {RealPropertyProjectFund} from '../../../models/real-property-project-fund.model';
import {CommodityCodeRef} from '../../../../catalog/models/commodity-code-ref.model';
import {OrganizationCodeRef} from '../../../models/organization-code-ref.model';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {ProjectLookupService} from '../../../services/project-lookup.service';
import {NgForm} from '@angular/forms';
import {RealPropertyFunding} from '../../../models/real-property-funding.model';
import {FundingNodeRef} from '../../../../finance/models/funding-node-ref.model';
import {StringArrayConcatPipe} from '../../../../../pipes/string-array-concat.pipe';
import {FundingType} from '../../../models/funding-type.enum';
import {DmlesDatePipe} from '../../../../../pipes/dmles-date.pipe';
import {RealPropertyFundingNodeSummary} from '../../../models/real-property-funding-node-summary.model';
import {FundingStatus} from "../../../../finance/enums/funding-status.enum";

type WorkflowCommodityCodeRef = CommodityCodeRef & { label: string };
type WorkflowOrganizationCodeRef = OrganizationCodeRef & { label: string };
type WorkflowFundingNodeSummary = RealPropertyFundingNodeSummary & { label: string };

@Component({
  selector: 'lc-requirement-workflow',
  templateUrl: './requirement-workflow.component.html'
})
export class RequirementWorkflowComponent implements OnInit, OnDestroy, OnChanges {
  @Input() public requirement: Requirement = new Requirement();
  @Input() public isEditable: boolean = true;
  @Input() public hasInterimFacilityNumber: boolean = true;
  @Input() public workflowStepHistories: WorkflowStep[];
  @Output() public submitReviewClicked: EventEmitter<string[]> = new EventEmitter<string[]>();
  @Output() public workflowChanges: EventEmitter<Requirement> = new EventEmitter<Requirement>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public showButtonBar: boolean;
  public showAlert: boolean;
  public isProcessing: boolean;
  public showReviewActionButtons: boolean = true;
  public canAddToWorkflow: boolean;
  public canAddWorkflowComments: boolean;
  public canUpdateWorkflow: boolean;

  public coordinateReviewsCollapsed: boolean;

  // Rules
  public isRequestAtUsersLevel: boolean = true;
  public hasReviewActionPermission: boolean = true;
  public confirmActionMessage: string = '';
  public workflowReviewSummaryList: Array<RequirementReviewSummary> = [];

  public commentsInEdit: Map<string, RequirementReviewComment> = new Map<string, RequirementReviewComment>();

  public actionComment: string = null;
  public currentAction: RequirementWorkflowActions;
  public isRemovingComment: boolean = false;

  public newComment: RequirementReviewComment;
  public displayComments: Array<RequirementReviewComment> = [];

  public workflowActions = RequirementWorkflowActions;
  public workflowActionButtons: Array<WorkflowActionButton> = new Array<WorkflowActionButton>();
  public levelReviews: Array<RequirementReview> = new Array<RequirementReview>();

  // Funding-related properties
  public realPropertyProjectFund: RealPropertyProjectFund;
  public fundsRequired: boolean = false;
  public fiscalYearOptions: string[] = [];
  public contractTypeOptions: string[] = [];

  public projectCenterOptions: WorkflowFundingNodeSummary[] = [];
  public projectCenterSelectedOption: WorkflowFundingNodeSummary;

  public expenseCenterOptions: WorkflowFundingNodeSummary[] = [];
  public expenseCenterSelectedOption: WorkflowFundingNodeSummary;

  public commodityCodeOptions: WorkflowCommodityCodeRef[] = [];
  public commodityCodeSelectedOption: WorkflowCommodityCodeRef;

  public organizationCodeOptions: WorkflowOrganizationCodeRef[] = [];
  public organizationCodeSelectedOption: WorkflowOrganizationCodeRef;

  @ViewChild('fundsForm') public fundsForm: NgForm;

  @ViewChild(LcDataWrapperComponent)
  private commentsDataWrapperComponent: LcDataWrapperComponent;

  private newCommentHeaderButton: LcHeaderButton = {
    actionId: 'newComment', text: 'New', icon: 'fa-plus'
  };

  public commentDataWrapperSettings: LcDataWrapperSettings = {
    id: 'commentDataWrapper',
    title: 'Comments',
    isInnerObject: false,
    isCollapsible: true,
    headerButtons: [],
    dataFields: [
      {name: 'dateCreatedFormatted', label: 'Created', sortable: true, filterable: true, exportable: true},
      {name: 'text', label: 'Comment', sortable: true, filterable: true, exportable: true},
      {name: 'userName', label: 'User', sortable: true, filterable: true, exportable: true},
      {name: 'workflowStep', label: 'Level', sortable: true, filterable: true, exportable: true}
    ],
    filterSettings: {
      placeholder: 'Filter Comments',
      ariaLabel: 'Filter Comments'
    },
    sortSettings: {
      sortDirection: '-',
      defaultSortField: 'dateCreatedFormatted'
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'requirementComments'
    },
    showRefresh: false,
    showExport: false
  };


  constructor(public loginService: LoginService,
              public requirementService: RequirementsService,
              private realPropertyLookupService: RealPropertyLookupService,
              private projectLookupService: ProjectLookupService,
              public permissionService: PermissionService,
              public apiService: RequirementsApiService,
              public notification: NotificationService,
              private utilService: UtilService,
              private dateTimePipe: DmlesDateTimePipe,
              private datePipe: DmlesDatePipe,
              private stringArrayConcatPipe: StringArrayConcatPipe) {
  }

  public ngOnInit() {
    // this.loadData();
    // TODO: find out if the requirement is at the user's level / org, call BT
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_ADD_TO_WORKFLOW)) {
      this.showButtonBar = true;
      this.canAddToWorkflow = true;
    }

    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_ADD_WORKFLOW_COMMENTS)) {
      this.canAddWorkflowComments = true;
    }

    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_REQUIREMENT_WORKFLOW_UPDATE)) {
      this.showButtonBar = true;
      this.canUpdateWorkflow = true;
    }

    this.getActions();
    this.getReviews();
    this.getReviewStatusList();
    this.setCommentProperties();
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.requirement && !changes.requirement.firstChange) {
      const doAllUpdates: boolean = !this.utilService.compareObjectsById(changes.requirement.currentValue, changes.requirement.previousValue) ||
        changes.requirement.currentValue.isRecordActive !== changes.requirement.previousValue.isRecordActive;

      if (doAllUpdates) {
        this.getActions();
        this.getReviews();
        this.getReviewStatusList();
      }
      if (doAllUpdates
        || !this.utilService.compareObjectArraysById(changes.requirement.currentValue.comments, changes.requirement.previousValue.comments)) {
        this.setCommentProperties();
      }
    }
  }

  public onAddToWorkflow() {
    this.addToWorkflow();
  }

  public onButtonAction(action: string) {
    const workflowActionInput = new RequirementWorkflowActionInput({
      requirementId: this.requirement.id,
      action: null,
    });

    switch (action) {
      case this.workflowActions.submit: {
        this.submit();
        break;
      }
      case this.workflowActions.approve: {
        this.approve();
        break;
      }
      case this.workflowActions.cancel: {
        this.cancel();
        break;
      }
      case this.workflowActions.higherApproval: {
        this.higherApproval();
        break;
      }
      case this.workflowActions.deny: {
        this.deny();
        break;
      }
      case this.workflowActions.hold: {
        this.hold();
        break;
      }
      case this.workflowActions.resume: {
        this.resume();
        break;
      }
      case this.workflowActions.retract: {
        this.retract();
        break;
      }
      case this.workflowActions.rework: {
        this.rework();
        break;
      }
      case this.workflowActions.accept: {
        this.accept();
        break;
      }
      case this.workflowActions.reject: {
        this.reject();
        break;
      }
      case this.workflowActions.WF_FUNDS_REQUESTED: {
        if ((this.requirement.requestFundList?.length || 0) === 0) {
          this.showFundsRequested();
        } else {
          this.fundsRequested([]);
        }
        break;
      }
      case this.workflowActions.WF_FUNDS_PROGRAMMED: {
        if ((this.requirement.programmedFundList?.length || 0) === 0) {
          this.showFundsProgrammed();
        } else {
          this.fundsProgrammed([]);
        }
        break;
      }
      default: {
        if (this.workflowActions.WF_SME_REVIEW === action ||
          this.workflowActions.WF_SRM_REVIEW === action ||
          this.workflowActions.WF_LOCAL_FAC_SUSTAINMENT === action ||
          this.workflowActions.WF_FAC_SUSTAINMENT === action ||
          this.workflowActions.WF_WORK_INDUCTION === action ||
          this.workflowActions.WF_DEFERRED === action ||
          this.workflowActions.WF_CONCUR === action ||
          this.workflowActions.WF_PROJECT_MGT_PLANNING === action ||
          this.workflowActions.WF_CONTRACTING === action ||
          this.workflowActions.WF_AWARDED === action) {
          workflowActionInput.action = action;
          this.executeReqWorkflowAction$(workflowActionInput, action)
            .subscribe();
        }
        break;
      }
    }
  }

  private executeReqWorkflowAction$(workflowActionInput: RequirementWorkflowActionInput, message: string): Observable<Requirement> {
    this.isProcessing = true;
    return this.apiService.executeReqWorkflowAction(workflowActionInput)
      .pipe(
        tap(updatedRequirement => {
          this.workflowChanges.next(updatedRequirement);
          this.notification.successMsg(message);
          this.getActions();
        }),
        finalize(() => this.isProcessing = false),
        takeUntil(this.destroy$),
      );
  }

  private addToWorkflow(): void {
    this.isProcessing = true;
    this.apiService.addToWorkflow(this.requirement.id)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isProcessing = false;
      }))
      .subscribe((updatedRequirement: Requirement) => {
        this.workflowChanges.next(updatedRequirement);
        this.notification.successMsg('Requirement added to the workflow');
        this.getActions();
        this.getReviews();
        this.getReviewStatusList();
      });
  }

  private submit(): void {
    this.isProcessing = true;
    this.apiService.submitWorkflow(this.requirement.id)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isProcessing = false;
      }))
      .subscribe((updatedRequirement: Requirement) => {
        this.workflowChanges.next(updatedRequirement);
        this.notification.successMsg('Requirement submitted for approval');
        this.getActions();
        this.getReviews();
        this.getReviewStatusList();
      });
  }

  private approve(): void {
    this.isProcessing = true;
    this.apiService.approveWorkflow(this.requirement.id)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isProcessing = false;
      }))
      .subscribe((updatedRequirement: Requirement) => {
        this.workflowChanges.next(updatedRequirement);
        this.notification.successMsg('Requirement approved');
        this.getActions();
      });
  }

  private cancel(): void {
    if (!this.requirement.isPackageInd && !this.utilService.isNullOrEmpty(this.requirement.packageRefId)) {
      this.notification.errorMsg('The requirement ' + this.requirement.requirementNumber + ' associated to a Package cannot be cancelled unless it is unassociated first');
      return;
    } else {
      if (this.requirement.isPackageInd) {
        this.confirmActionMessage = 'All Associated Requirements will be cancelled. If you do not want the Associated Requirements cancelled then click Cancel and '
          + ' Unassociate them from the Package. ' + 'Do you want to cancel the Package ' + this.requirement.requirementNumber + ' and all the associated Requirements?';
      } else {
        this.confirmActionMessage = 'Press "Save" to cancel requirement ' + this.requirement.requirementNumber + ' or press "Cancel" to leave the requirement at its current workflow step.';
      }
    }
    this.onActionWithComment(RequirementWorkflowActions.cancel);
  }

  public submitCancel(workflowActionInput: RequirementWorkflowActionInput): void {
    this.isProcessing = true;
    this.apiService.cancelWorkflow(workflowActionInput)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isProcessing = false;
      }))
      .subscribe((updatedRequirement: Requirement) => {
        this.workflowChanges.next(updatedRequirement);
        this.commentDataWrapperSettings.headerButtons = [];
        this.requirementService.currentRequirementChanged$.next(updatedRequirement);
        this.requirementService.refreshRequirementManagement$.next(true);
        this.notification.successMsg('Cancelled the requirement ' + this.requirement.requirementNumber + ' successfully.');
        this.getActions();
      });
  }

  private higherApproval(): void {
    this.isProcessing = true;
    this.apiService.higherApprovalWorkflow(this.requirement.id)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isProcessing = false;
      }))
      .subscribe((updatedRequirement: Requirement) => {
        this.workflowChanges.next(updatedRequirement);
        this.notification.successMsg('Requirement sent for higher approval');
        this.getActions();
        this.getReviews();
        this.getReviewStatusList();
      });
  }

  private deny(): void {
    this.confirmActionMessage = 'Press "Save" to deny requirement ' + this.requirement.requirementNumber + ' or press "Cancel" to leave the requirement at its current workflow step.';
    this.onActionWithComment(RequirementWorkflowActions.deny);
  }

  private submitDeny(workflowActionInput: RequirementWorkflowActionInput): void {
    this.isProcessing = true;
    this.apiService.denyWorkflow(workflowActionInput)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isProcessing = false;
      }))
      .subscribe((updatedRequirement: Requirement) => {
        this.workflowChanges.next(updatedRequirement);
        this.requirementService.currentRequirementChanged$.next(updatedRequirement);
        this.requirementService.refreshRequirementManagement$.next(true);
        this.notification.successMsg('Requirement rejected');
        this.getActions();
      });
  }

  private hold(): void {
    this.isProcessing = true;
    this.apiService.holdWorkflow(this.requirement.id)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isProcessing = false;
      }))
      .subscribe((updatedRequirement: Requirement) => {
        this.workflowChanges.next(updatedRequirement);
        this.notification.successMsg('Requirement put on hold');
        this.getActions();
      });
  }

  private resume(): void {
    this.isProcessing = true;
    this.apiService.resumeWorkflow(this.requirement.id)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isProcessing = false;
      }))
      .subscribe((updatedRequirement: Requirement) => {
        this.workflowChanges.next(updatedRequirement);
        this.notification.successMsg(`Requirement's approval resumed`);
        this.getActions();
      });
  }

  private retract(): void {
    this.isProcessing = true;
    this.apiService.retractWorkflow(this.requirement.id)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isProcessing = false;
      }))
      .subscribe((updatedRequirement: Requirement) => {
        this.workflowChanges.next(updatedRequirement);
        this.notification.successMsg(`Requirement retracted`);
        this.getActions();
        this.getReviews();
        this.getReviewStatusList();
      });
  }

  private rework(): void {
    this.confirmActionMessage = 'Press "Save" to rework requirement ' + this.requirement.requirementNumber + ' or press "Cancel" to leave the requirement at its current workflow step.';
    this.onActionWithComment(RequirementWorkflowActions.rework);
  }

  public submitRework(workflowActionInput: RequirementWorkflowActionInput): void {
    this.isProcessing = true;
    this.apiService.reworkWorkflow(workflowActionInput)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isProcessing = false;
      }))
      .subscribe((updatedRequirement: Requirement) => {
        this.workflowChanges.next(updatedRequirement);
        this.notification.successMsg(`Requirement send back for rework`);
        this.getActions();
      });
  }

  private accept(): void {
    this.isProcessing = true;
    this.apiService.acceptWorkflow(this.requirement.id)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isProcessing = false;
      }))
      .subscribe((updatedRequirement: Requirement) => {
        this.workflowChanges.next(updatedRequirement);
        this.requirementService.currentRequirementChanged$.next(updatedRequirement);
        this.requirementService.refreshRequirementManagement$.next(true);
        this.notification.successMsg('Requirement Accepted');
        this.getActions();
      });
  }

  private reject(): void {
    this.isProcessing = true;
    this.apiService.rejectWorkflow(this.requirement.id)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isProcessing = false;
      }))
      .subscribe((updatedRequirement: Requirement) => {
        this.workflowChanges.next(updatedRequirement);
        this.notification.successMsg('Requirement Rejected');
        this.getActions();
      });
  }

  private fundsRequested(realPropertyProjectFund: RealPropertyProjectFund[]) {
    this.saveFundsWorkflow(realPropertyProjectFund, this.workflowActions.WF_FUNDS_REQUESTED);
  }

  private fundsProgrammed(realPropertyProjectFund: RealPropertyProjectFund[]) {
    this.saveFundsWorkflow(realPropertyProjectFund, this.workflowActions.WF_FUNDS_PROGRAMMED);
  }

  private showFundsRequested(): void {
    this.showFundsForm(this.workflowActions.WF_FUNDS_REQUESTED);
  }

  private showFundsProgrammed(): void {
    this.showFundsForm(this.workflowActions.WF_FUNDS_PROGRAMMED);
  }

  private showFundsForm(workflowAction: RequirementWorkflowActions) {
    this.confirmActionMessage = 'Funding information must be entered before setting a Requirement to ' + workflowAction + '.';
    this.currentAction = workflowAction;
    this.realPropertyProjectFund = new RealPropertyProjectFund();
    this.getContractTypes(workflowAction);
    this.fundsRequired = true;
  }

  private getContractTypes(workflowAction: RequirementWorkflowActions) {
    this.contractTypeOptions = [];
    switch (workflowAction) {
      case this.workflowActions.WF_FUNDS_REQUESTED:
        this.projectLookupService.getProjectContractTypes()
          .pipe(takeUntil(this.destroy$))
          .subscribe(contractTypes => {
            this.contractTypeOptions = contractTypes.sort();
          });
        break;
      case this.workflowActions.WF_FUNDS_PROGRAMMED:
        this.requirement.requestFundList.forEach(fund => {
          if ((this.contractTypeOptions.filter(contractTypeOption => contractTypeOption === fund.contractType)).length === 0) {
            this.contractTypeOptions.push(fund.contractType);
          }
        });
        this.contractTypeOptions.sort();
        break;
    }
  }

  public contractTypeChanged(contractType: string) {
    this.getFiscalYears(contractType, this.currentAction);
  }

  private getFiscalYears(contractType: string, workflowAction: RequirementWorkflowActions) {
    this.fiscalYearOptions = [];
    let getFiscalYears: Observable<string[]>;
    switch (workflowAction) {
      case this.workflowActions.WF_FUNDS_REQUESTED:
        getFiscalYears = this.requirementService.getAllFundingFiscalYears();
        break;
      case this.workflowActions.WF_FUNDS_PROGRAMMED:
        getFiscalYears = this.requirementService.getFiscalYearsForProgrammedFunds(this.requirement.id, contractType);
    }

    getFiscalYears
      .pipe(takeUntil(this.destroy$))
      .subscribe(fiscalYears => {
        this.fiscalYearOptions = fiscalYears.sort();
      });
  }

  public fiscalYearChanged(fiscalYear: string) {
    this.getProjectCenters(this.realPropertyProjectFund.contractType, fiscalYear, this.currentAction);
  }

  private getProjectCenters(contractType: string, fiscalYear: string, workflowAction: RequirementWorkflowActions) {
    this.projectCenterOptions = [];

    let getProjectCenters: Observable<RealPropertyFundingNodeSummary[]>;
    switch (workflowAction) {
      case this.workflowActions.WF_FUNDS_REQUESTED:
        getProjectCenters = this.requirementService.getProjectFundingNodeSummaries(this.requirement.managedByNodeRef.id, fiscalYear);
        break;
      case this.workflowActions.WF_FUNDS_PROGRAMMED:
        getProjectCenters = this.requirementService.getProjectCentersForProgrammedFunds(this.requirement.id, contractType, fiscalYear);
    }

    getProjectCenters
      .pipe(takeUntil(this.destroy$))
      .subscribe(fundingNodes => {
        this.projectCenterOptions = fundingNodes
          .map(fundingNode => ({
            ...new RealPropertyFundingNodeSummary(fundingNode),
            label: this.setFundingNodeLabel(fundingNode)
          }))
          .sort((a, b) => {
            return a.label.localeCompare(b.label);
          });
      });
  }

  public projectCenterChanged(fundingNodeSummary: RealPropertyFundingNodeSummary) {
    this.getExpenseCenters(this.realPropertyProjectFund.contractType, this.realPropertyProjectFund.fiscalYear,
      fundingNodeSummary?.id, this.currentAction);
  }

  private getExpenseCenters(contractType: string, fiscalYear: string, projectFundingNodeId: string, workflowAction: RequirementWorkflowActions) {
    this.expenseCenterOptions = [];

    if (projectFundingNodeId) {
      let getExpenseCenters: Observable<RealPropertyFundingNodeSummary[]>;
      switch (workflowAction) {
        case this.workflowActions.WF_FUNDS_REQUESTED:
          getExpenseCenters = this.requirementService.getExpenseFundingNodeSummaries(projectFundingNodeId, fiscalYear);
          break;
        case this.workflowActions.WF_FUNDS_PROGRAMMED:
          getExpenseCenters = this.requirementService.getExpenseCentersForProgrammedFunds(this.requirement.id, contractType, fiscalYear, projectFundingNodeId);
      }

      getExpenseCenters
        .pipe(takeUntil(this.destroy$))
        .subscribe(fundingNodes => {
          this.expenseCenterOptions = fundingNodes
            .map(fundingNode => ({
              ...new RealPropertyFundingNodeSummary(fundingNode),
              label: this.setFundingNodeLabel(fundingNode)
            }))
            .sort((a, b) => {
              return a.label.localeCompare(b.label);
            });
        });
    }
  }

  public expenseCenterChanged(fundingNodeSummary: RealPropertyFundingNodeSummary) {
    this.getCommodityCodes(this.realPropertyProjectFund.contractType, this.realPropertyProjectFund.fiscalYear,
      this.projectCenterSelectedOption.id, fundingNodeSummary?.id, this.currentAction);
  }

  private setFundingNodeLabel(fundingNode: RealPropertyFundingNodeSummary): string {
    let label: string = this.stringArrayConcatPipe.transform([fundingNode.name, fundingNode.description], ' - ');
    if (fundingNode.status !== FundingStatus.ACTIVE) {
      label += (' - ' + (fundingNode.status || 'Unknown Status'));
    }
    return label;
  }

  private getCommodityCodes(contractType: string, fiscalYear: string, projectFundingNodeId: string, expenseFundingNodeId: string, workflowAction: RequirementWorkflowActions) {

      let getCommodityCodes: Observable<CommodityCodeRef[]>;
      switch (workflowAction) {
        case this.workflowActions.WF_FUNDS_REQUESTED:
          getCommodityCodes = this.requirementService.getCommodityCodeRefs(this.requirement.managedByNodeRef?.id);
          break;
        case this.workflowActions.WF_FUNDS_PROGRAMMED:
          getCommodityCodes = this.requirementService.getCommodityCodesForProgrammedFunds(this.requirement.id, contractType, fiscalYear, projectFundingNodeId, expenseFundingNodeId);
      }

    getCommodityCodes
      .pipe(takeUntil(this.destroy$))
      .subscribe(commodityCodes => {
        this.commodityCodeOptions = commodityCodes
          .map(commodityCode => ({
            ...new CommodityCodeRef(commodityCode),
            label: this.stringArrayConcatPipe.transform([commodityCode.code, commodityCode.name], ' - ')
          }))
          .sort((a, b) => {
            return a.label.localeCompare(b.label);
          });
      });
  }

  public commodityCodeChanged(commodityCodeRef: CommodityCodeRef) {
    this.getOrganizationCodes(this.realPropertyProjectFund.contractType, this.realPropertyProjectFund.fiscalYear,
      this.projectCenterSelectedOption?.id, this.expenseCenterSelectedOption?.id, commodityCodeRef.id, this.currentAction);
  }

  private getOrganizationCodes(contractType: string, fiscalYear: string, projectFundingNodeId: string, expenseFundingNodeId: string,
                               commodityCodeId: string, workflowAction: RequirementWorkflowActions) {

    let getOrganizations: Observable<OrganizationCodeRef[]>;
    switch (workflowAction) {
      case this.workflowActions.WF_FUNDS_REQUESTED:
        getOrganizations = this.realPropertyLookupService.getOrganizationCodeRefs();
        break;
      case this.workflowActions.WF_FUNDS_PROGRAMMED:
        getOrganizations = this.requirementService.getOrganizationCodesForProgrammedFunds(this.requirement.id, contractType,
          fiscalYear, projectFundingNodeId, expenseFundingNodeId, commodityCodeId);
    }

    getOrganizations
      .pipe(takeUntil(this.destroy$))
      .subscribe(organizationCodes => {
        this.organizationCodeOptions = organizationCodes
          .map(organizationCode => ({
            ...new OrganizationCodeRef(organizationCode),
            label: this.stringArrayConcatPipe.transform([organizationCode.code, organizationCode.name], ' - ')
          }))
          .sort((a, b) => {
            return a.label.localeCompare(b.label);
          });
      });
  }

  public onFundAction() {
    if (this.fundsForm.invalid) {
      this.notification.errorMsgWithHtml(this.utilService.getFormValidationError(this.fundsForm));
    } else {

      this.isProcessing = true;

      this.initializeRPProjectFundProperties(this.realPropertyProjectFund);

      this.realPropertyProjectFund.funding.projectFundingNodeRef.id = this.projectCenterSelectedOption?.id;
      this.realPropertyProjectFund.funding.expenseFundingNodeRef.id = this.expenseCenterSelectedOption?.id;
      this.realPropertyProjectFund.funding.commodityCodeRef.id = this.commodityCodeSelectedOption?.id;
      this.realPropertyProjectFund.organizationCodeRef = this.organizationCodeOptions.find(org => org.id === this.organizationCodeSelectedOption?.id);

      this.saveFundsWorkflow([this.realPropertyProjectFund], this.currentAction);
    }
  }

  private saveFundsWorkflow(funds: RealPropertyProjectFund[], workflowAction: RequirementWorkflowActions) {
    if (this.validateDates(funds, workflowAction) && this.validateFundsActive()) {
      let fundsApi: Observable<Requirement>;
      switch (workflowAction) {
        case this.workflowActions.WF_FUNDS_REQUESTED:
          fundsApi = this.apiService.fundsRequestedWorkflow(this.requirement.id, funds);
          break;
        case this.workflowActions.WF_FUNDS_PROGRAMMED:
          fundsApi = this.apiService.fundsProgrammedWorkflow(this.requirement.id, funds);
          break;
      }

      fundsApi
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => this.isProcessing = false)
        )
        .subscribe((updatedRequirement: Requirement) => {
          this.workflowChanges.next(updatedRequirement);
          this.notification.successMsg(workflowAction);
          this.clearFundsAction();
          this.getActions();
        });
    }
  }

  private validateFundsActive(): boolean {
    let returnVal: boolean = true;
    if (this.projectCenterSelectedOption && this.expenseCenterSelectedOption
      && (this.projectCenterSelectedOption?.status !== FundingStatus.ACTIVE || this.expenseCenterSelectedOption?.status !== FundingStatus.ACTIVE)) {
      returnVal = false;
      this.notification.errorMsg('Project and Expense Center entries must be active.');
    }
    return returnVal;
  }

  private validateDates(funds: RealPropertyProjectFund[], workflowAction: RequirementWorkflowActions): boolean {
    let returnVal: boolean = true;
    if (workflowAction === this.workflowActions.WF_FUNDS_PROGRAMMED && (funds?.length || 0) > 0 && (this.requirement.requestFundList?.length || 0) > 0) {
      for (let i = 0; returnVal && i < funds.length; i++) {
        const minDate: Date = this.requirement.requestFundList
          .filter(fund => fund.fiscalYear === funds[i].fiscalYear
            && fund.funding?.projectFundingNodeRef?.id === funds[i].funding?.projectFundingNodeRef?.id
            && fund.funding?.expenseFundingNodeRef?.id === funds[i].funding?.expenseFundingNodeRef?.id
            && fund.funding?.commodityCodeRef?.id === funds[i].funding?.commodityCodeRef?.id
          )
          .reduce((a, b) => {
            return this.datePipe.transform(a.createdDate, ContentConstants.FORMAT_DATE) < this.datePipe.transform(b.createdDate, ContentConstants.FORMAT_DATE) ? a : b;
          }).createdDate;

        if (!this.utilService.isNullOrEmpty(minDate)) {
          const minDateString = this.datePipe.transform(minDate, ContentConstants.FORMAT_DATE);
          if (this.datePipe.transform(funds[i].createdDate, ContentConstants.FORMAT_DATE) < minDateString) {
            returnVal = false;
            this.notification.errorMsg(FundingType.PROGRAMMED + ' Date must be on or after ' + FundingType.REQUESTED + ' Date (' + minDateString + ').');
          }
        }
      }
    }
    return returnVal;
  }

  private initializeRPProjectFundProperties(realPropertyProjectFund: RealPropertyProjectFund) {
    if (this.utilService.isNullOrEmpty(realPropertyProjectFund)) {
      realPropertyProjectFund = new RealPropertyProjectFund();
    }
    if (this.utilService.isNullOrEmpty(realPropertyProjectFund.funding)) {
      realPropertyProjectFund.funding = new RealPropertyFunding();
    }
    if (this.utilService.isNullOrEmpty(realPropertyProjectFund.funding.projectFundingNodeRef)) {
      realPropertyProjectFund.funding.projectFundingNodeRef = new FundingNodeRef();
    }
    if (this.utilService.isNullOrEmpty(realPropertyProjectFund.funding.expenseFundingNodeRef)) {
      realPropertyProjectFund.funding.expenseFundingNodeRef = new FundingNodeRef();
    }
    if (this.utilService.isNullOrEmpty(realPropertyProjectFund.funding.commodityCodeRef)) {
      realPropertyProjectFund.funding.commodityCodeRef = new CommodityCodeRef();
    }
  }

  public onCancelFundAction() {
    this.clearFundsAction();
  }

  private clearFundsAction() {
    this.fundsRequired = false;
    this.currentAction = null;
    this.confirmActionMessage = null;
    this.realPropertyProjectFund = null;
    this.projectCenterOptions = [];
    this.projectCenterSelectedOption = null;
    this.expenseCenterOptions = [];
    this.expenseCenterSelectedOption = null;
    this.commodityCodeOptions = [];
    this.commodityCodeSelectedOption = null;
    this.organizationCodeOptions = [];
    this.organizationCodeSelectedOption = null;
  }

  private getActions() {
    this.isProcessing = true;
    this.apiService.getActions(this.requirement.id).pipe(
      takeUntil(this.destroy$),
      tap(() => {
        this.isProcessing = false;
      })
    ).subscribe(actions => {
      if (actions) {
        this.workflowActionButtons = actions.filter(action => action !== null).map((action: WorkflowAction) => {
          const wfaButton: WorkflowActionButton = new WorkflowActionButton();
          wfaButton.text = action.name;
          wfaButton.icon = action.icon;
          wfaButton.title = action.name;
          wfaButton.id = action.name;

          switch (action.type) {
            case 'SUCCESS': {
              wfaButton.cssClass = 'btn-success';
              break;
            }
            case 'ERROR': {
              wfaButton.cssClass = 'btn-danger';
              break;
            }
            default: {
              break;
            }
          }
          return wfaButton;
        });
      }
    });
  }

  private getReviews() {
    this.isProcessing = true;
    this.apiService.getReviews(this.requirement.id).pipe(
      takeUntil(this.destroy$),
      tap(() => {
        this.isProcessing = false;
      })
    ).subscribe((reviews: RequirementReview[]) => {
      this.levelReviews = reviews;
    });
  }

  private getReviewStatusList() {
    this.isProcessing = true;
    this.apiService.getReviewStatusList(this.requirement.id).pipe(
      takeUntil(this.destroy$),
      tap(() => {
        this.isProcessing = false;
      })
    ).subscribe((reviews: RequirementReviewSummary[]) => {
      this.workflowReviewSummaryList = reviews;
    });
  }

  public onAddReview() {
    this.addReview();
  }

  private addReview() {
    this.isProcessing = true;
    this.apiService.addReview(this.requirement.id)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isProcessing = false;
      }))
      .subscribe((newReview: RequirementReview) => {
        this.levelReviews.push(newReview);
        this.notification.successMsg('Review added');
        this.getReviewStatusList();
      });
  }

  public onDeleteReview(reviewId: string) {
    this.deleteReview(reviewId);
  }

  private deleteReview(reviewId: string) {
    this.isProcessing = true;
    this.apiService.removeReview(this.requirement.id, reviewId)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isProcessing = false;
      }))
      .subscribe((reviews: RequirementReview[]) => {
        this.levelReviews = reviews;
        this.notification.successMsg('Review removed');
        this.getReviewStatusList();
      });
  }

  public onReviewSkipped(review: RequirementReview): void {
    if (!this.isProcessing) {
      this.isProcessing = true;
      const isSkipped: boolean = review.isSkipped;
      this.apiService.skipReview(this.requirement.id, review.reviewId, isSkipped)
        .pipe(takeUntil(this.destroy$), finalize(() => {
          this.isProcessing = false;
        }))
        .subscribe((review: RequirementReview) => {
          const index = this.levelReviews.findIndex(item => item.reviewId === review.reviewId);
          this.levelReviews[index] = review;
          this.notification.successMsg(isSkipped ? 'Review skipped' : 'Review needed');
          this.getReviewStatusList();
        });
    }
  }

  public onSendForReview(review: RequirementReview): void {
    this.isProcessing = true;
    review.reviewStatus = ReviewStatus.PENDING;

    this.apiService.submitReviewStatus(this.requirement.id, review)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isProcessing = false;
      }))
      .subscribe((review: RequirementReview) => {
        const index = this.levelReviews.findIndex(item => item.reviewId === review.reviewId);
        this.levelReviews[index] = review;
        this.notification.successMsg('Sent for review');
        this.getReviewStatusList();
      });

  }

  public submitReviewResult(requirementId: string, selectedReview: RequirementReview): void {
    this.apiService.submitReviewResult(requirementId, selectedReview)
      .subscribe((review: RequirementReview) => {
        if (review) {
          this.notification.successMsg('Submit review');
          this.requirementService.refreshRequirementWorkflow$.next(true);
          this.getReviewStatusList();
        } else {
          this.notification.errorMsg('Failed to submit review');
        }
      });
  }

  public onOpenSubmitReview(review: RequirementReview): void {
    this.requirementService.selectedReview = review;
    this.getReviewSubmitOptions().subscribe(reviewOptions => {
      if (reviewOptions) {
        this.submitReviewClicked.emit(reviewOptions);
      }
    });
  }

  private getReviewSubmitOptions(): Observable<string[]> {
    return this.apiService.getReviewSubmitOptions(this.requirement.id, this.requirementService.selectedReview.reviewId);
  }

  public onSendReviewRecall(review: RequirementReview): void {
    // TODO: BT call

    /*
    this.requestService.reviewSelected = review;
    this.requestService.setReviewStatus(ReviewStatus.RECALLED, review.selectedUserId).subscribe();
     */
  }

  public onOpenReviewRework(review: RequirementReview): void {
    // TODO: BT call

    /*
    this.requestService.comment = null;
    this.requestService.reviewSelected = review;
    this.sendReviewReworkMessageBox.showDialog();
     */
  }

  public onSendReviewResume(review: RequirementReview): void {
    // TODO: BT call
  }

  public onHoldReview(review: RequirementReview): void {
    // TODO: BT call

    /*
    this.requestService.reviewSelected = review;
    this.holdReviewClicked.emit();
     */
  }

  public onReviewerAssigned($event: any) {
    // TODO: BT call
  }


  private setCommentProperties() {
    this.requirement.comments.forEach(comment => {
      if (!comment['dateCreatedFormatted']) {
        comment['dateCreatedFormatted'] = this.dateTimePipe.transform(comment.created);
      }
    });
    this.updateCommentWrapperButtons();
    if (this.commentsDataWrapperComponent) {
      this.commentsDataWrapperComponent.populateDataList(this.requirement.comments);
    }
  }

  public onCommentsDisplayUpdated(comments: RequirementReviewComment[]): void {
    if (comments) {
      this.displayComments = comments;
    }
  }

  public onNewComment(): void {
    this.newComment = new RequirementReviewComment();
    this.updateCommentWrapperButtons();
  }

  public updateCommentWrapperButtons(): void {
    this.commentDataWrapperSettings.headerButtons = [];
    if (!this.newComment && !this.requirementService.readonlySelectedRequirement && this.canAddWorkflowComments && this.isEditable && !this.requirement.packageRefId && !this.isRemovingComment) {
      this.commentDataWrapperSettings.headerButtons.push(this.newCommentHeaderButton);
    }
  }

  public onCommentAdd(comment: RequirementReviewComment) {
    if (comment) {
      this.isProcessing = true;
      if (this.requirement.workflowState.currentStep) {
        comment.workflowStep = this.requirement.workflowState.currentStep.name;
      }
      this.apiService.addComment(this.requirement.id, comment).pipe(
        takeUntil(this.destroy$),
        tap(() => {
          this.isProcessing = false;
        })
      ).subscribe(comments => {
        this.newComment = null;
        this.requirement.comments = comments;
        this.workflowChanges.next(this.requirement);
        this.setCommentProperties();
      });

    }
  }

  public onCommentSave(comment: RequirementReviewComment) {
    if (comment) {
      this.isProcessing = true;
      this.apiService.saveComment(this.requirement.id, comment).pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.onCommentCancelEdit(comment);
          this.isProcessing = false;
        })
      ).subscribe(comments => {
        this.requirement.comments = comments;
        this.workflowChanges.next(this.requirement);
        this.setCommentProperties();
      });

    }
  }

  public onCancelNewComment(): void {
    this.newComment = null;
    this.updateCommentWrapperButtons();
  }

  public onCommentCancelEdit(comment: RequirementReviewComment): void {
    this.commentsInEdit.delete(comment.id);
  }

  public onRemoveComment(comment: RequirementReviewComment): void {
    this.toggleButtonsOnRemoveComment(true);
    comment.isMarkedForDelete = true;
  }

  public onCancelRemoveComment(comment: RequirementReviewComment): boolean {
    if (this.isProcessing) {
      return false;
    } else {
      comment.isMarkedForDelete = false;
      this.toggleButtonsOnRemoveComment(false);
      return true;
    }
  }

  public onConfirmRemoveComment(comment: RequirementReviewComment): boolean {
    if (this.isProcessing) {
      return false;
    } else {
      this.isProcessing = true;
      this.apiService.removeComment(this.requirement.id, comment).pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.isProcessing = false;
          this.toggleButtonsOnRemoveComment(false);
        })
      ).subscribe(comments => {
        this.requirement.comments = comments;
        this.workflowChanges.next(this.requirement);
        this.setCommentProperties();
      });

      return true;
    }
  }

  public onEditComment(comment: RequirementReviewComment): void {
    this.commentsInEdit.set(comment.id, this.utilService.deepCopy(comment));
  }

  private toggleButtonsOnRemoveComment(hide: boolean) {
    if (hide) {
      this.isRemovingComment = true;
      this.commentDataWrapperSettings.headerButtons = [];
    } else {
      this.isRemovingComment = false;
      this.updateCommentWrapperButtons();
    }
  }

  public onRefresh() {
    this.ngOnInit();
  }

  public getBackgroundColor(review: RequirementReview): string {
    if (review.reviewSelection) {
      if (review.reviewSelection === 'Recommend Approve') {
        return 'text-success';
      } else if (review.reviewSelection === 'Note Concern') {
        return 'text-danger';
      } else {
        return 'text-info';
      }
    }
    return null;
  }

  public getIcon(review: RequirementReview): string {
    if (!review.reviewSelection) {
      return '';
    }

    if (review.reviewSelection === 'Recommend Approve') {
      return 'text-success';
    } else if (review.reviewSelection === 'Note Concern') {
      return 'text-danger';
    } else {
      return 'text-info';
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private onActionWithComment(workflowAction: RequirementWorkflowActions): void {
    this.actionComment = '';
    this.currentAction = workflowAction;
  }

  public onCommentAddToAction() {
    const workflowActionInput = new RequirementWorkflowActionInput({
      requirementId: this.requirement.id,
      action: this.currentAction,
      comments: this.actionComment
    });

    switch (this.currentAction) {
      case RequirementWorkflowActions.cancel:
        this.submitCancel(workflowActionInput);
        break;
      case RequirementWorkflowActions.deny:
        this.submitDeny(workflowActionInput);
        break;
      case RequirementWorkflowActions.rework:
        this.submitRework(workflowActionInput);
        break;
    }

    this.clearActionComment();
  }

  public onCancelActionComment() {
    this.clearActionComment();
  }

  private clearActionComment() {
    this.actionComment = null;
    this.currentAction = null;
    this.confirmActionMessage = null;
  }
}
