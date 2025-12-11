import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {finalize, switchMap, takeUntil, tap} from 'rxjs/operators';
import {ProjectApiService} from '../../../services/project-api.service';
import {Project} from '../../models/project.model';
import {Observable, Subject} from 'rxjs';
import {WorkflowAction} from '../../../../../common-components/lc-workflow/models/workflow-action.model';
import {WorkflowActionButton} from '../../../requirements/models/requirement-workflow/workflow-action-button';
import {ProjectWorkflowActions} from '../../models/project-workflow-actions.enum';
import {ProjectWorkflowActionInput} from '../../models/project-workflow-action-input.model';
import {PermissionService} from '../../../../../services/permission.service';
import {LoginService, NotificationService} from '@lc-services/*';
import {ContentConstants, ElementConstants} from '@lc-constants/*';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcExportSettings, LcHeaderButton} from '@lc-common-components';
import {ProjectReviewComment} from './project-review-comment';
import {ProjectService} from '../../../services/project.service';
import {DmlesDateTimePipe} from '../../../../../pipes/dmles-date-time.pipe';
import {UtilService} from '../../../../../services/util.service';
import {RealPropertyProjectFund} from '../../../models/real-property-project-fund.model';
import {CommodityCodeRef} from '../../../../catalog/models/commodity-code-ref.model';
import {OrganizationCodeRef} from '../../../models/organization-code-ref.model';
import {RealPropertyFunding} from '../../../models/real-property-funding.model';
import {FundingNodeRef} from '../../../../finance/models/funding-node-ref.model';
import {ProjectLookupService} from '../../../services/project-lookup.service';
import {StringArrayConcatPipe} from '../../../../../pipes/string-array-concat.pipe';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {NgForm} from '@angular/forms';
import {FundingType} from '../../../models/funding-type.enum';
import {DmlesDatePipe} from '../../../../../pipes/dmles-date.pipe';
import {RealPropertyFundingNodeSummary} from '../../../models/real-property-funding-node-summary.model';
import {FundingStatus} from '../../../../finance/enums/funding-status.enum';


type WorkflowCommodityCodeRef = CommodityCodeRef & { label: string };
type WorkflowOrganizationCodeRef = OrganizationCodeRef & { label: string };
type WorkflowFundingNodeSummary = RealPropertyFundingNodeSummary & { label: string };

@Component({
  selector: 'lc-project-workflow',
  templateUrl: './project-workflow.component.html'
})
export class ProjectWorkflowComponent implements OnInit, OnDestroy, OnChanges {
  @Input() public project: Project;
  @Input() public isEditable: boolean;
  @Output() public refreshWorkflowSteps = new EventEmitter<Project>();
  @Output() public cancelProjectClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public workflowChanges: EventEmitter<Project> = new EventEmitter<Project>();

  private projectUpdated$: Subject<boolean> = new Subject<boolean>();
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public isProcessing: boolean;
  public canAddWorkflowComments: boolean;
  public displayComments: Array<ProjectReviewComment> = [];
  public newComment: ProjectReviewComment;
  public actionComment: string = null;
  public isRemovingComment: boolean = false;
  public currentAction:  ProjectWorkflowActions;
  public commentsInEdit: Map<string, ProjectReviewComment> = new Map<string, ProjectReviewComment>();

  public workflowActionButtons: Array<WorkflowActionButton> = new Array<WorkflowActionButton>();
  public canUpdateWorkflow: boolean;
  public workflowActions = ProjectWorkflowActions;

  // Funding-related properties
  public realPropertyProjectFund: RealPropertyProjectFund;
  public fundsRequired: boolean = false;
  public fiscalYearOptions: string[] = [];
  public contractTypeOptions: string[] = [];
  public confirmActionMessage: string = '';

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

  private commentsExportSettings: LcExportSettings = {
    generateHeaders: true,
    fileName: 'projectComments',
    columns: [
      {fieldName: 'dateCreatedFormatted', header: 'Created', dataType: 'date'},
      {fieldName: 'text', header: 'Comment'},
      {fieldName: 'userName', header: 'User'}
    ]
  };

  private newCommentHeaderButton: LcHeaderButton = {
    actionId: 'newComment', text: 'New', icon: 'fa-plus'
  };

  public commentDataWrapperSettings: LcDataWrapperSettings = {
    id: 'commentDataWrapper',
    title: 'Comments',
    isInnerObject : false,
    isCollapsible : true,
    headerButtons: [],
    filterSettings: {
      fields: [
        'created',
        'text',
        'userName'
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'dateCreatedFormatted', label: 'Created'},
        {name: 'text', label: 'Comment'},
        {name: 'userName', label: 'User'}
      ],
      sortDirection: '-',
      defaultSortField: 'dateCreatedFormatted'
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    exportSettings: this.commentsExportSettings,
    showRefresh: false,
    showExport: false
  };

  constructor(private apiService: ProjectApiService,
              public projectService: ProjectService,
              private permissionService: PermissionService,
              private notification: NotificationService,
              public loginService: LoginService,
              private utilService: UtilService,
              private projectLookupService: ProjectLookupService,
              private realPropertyLookupService: RealPropertyLookupService,
              private dateTimePipe: DmlesDateTimePipe,
              private datePipe: DmlesDatePipe,
              private stringArrayConcatPipe: StringArrayConcatPipe) { }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      this.projectUpdated$.next(true);
      this.setCommentProperties();
    }
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_WORKFLOW_UPDATE)){
      this.canUpdateWorkflow = true;
      this.getActions();
      this.projectUpdated$.next(true);
    }
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_ADD_WORKFLOW_COMMENTS)){
      this.canAddWorkflowComments = true;
    }
    this.setCommentProperties();
  }

  private getActions() {
    this.projectUpdated$
      .pipe(
        switchMap(() => {
          this.isProcessing = true;
          return this.apiService.getWorkflowActions(this.project.id);
        }),
      takeUntil(this.destroy$),
      finalize(() => {
        this.isProcessing = false;
      })
      )
      .subscribe(actions => {
      if (actions){
        this.workflowActionButtons = actions.filter(action => action !== null).map( (action: WorkflowAction) => {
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

  public onAddToWorkflow() {
    this.isProcessing = true;
    this.apiService.addToWorkflow(this.project.id)
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.isProcessing = false;
      }))
      .subscribe((updatedProject: Project) => {
        this.refreshWorkflowSteps.emit(updatedProject);
        this.notification.successMsg('Project added to the workflow');
        this.getActions();
      });
  }

  public onButtonAction(action: string) {
    const workflowActionInput = new ProjectWorkflowActionInput({
      projectId: this.project.id,
      action: null,
    });
    switch (action) {
      case ProjectWorkflowActions.SEND_FOR_FUNDS_APPROVAL: {
        workflowActionInput.action = ProjectWorkflowActions.SEND_FOR_FUNDS_APPROVAL;
        this.executeWorkflowAction$(workflowActionInput, ProjectWorkflowActions.SEND_FOR_FUNDS_APPROVAL)
          .subscribe();
        break;
      }
      case ProjectWorkflowActions.START: {
        workflowActionInput.action = ProjectWorkflowActions.START;
        this.executeWorkflowAction$(workflowActionInput, ProjectWorkflowActions.START)
          .subscribe();
        break;
      }
      case ProjectWorkflowActions.CANCEL: {
        this.onActionWithComment(ProjectWorkflowActions.CANCEL);
        break;
      }
      case ProjectWorkflowActions.COMPLETE: {
        workflowActionInput.action = ProjectWorkflowActions.COMPLETE;
        this.executeWorkflowAction$(workflowActionInput, 'Project completed')
          .subscribe();
        break;
      }
      case ProjectWorkflowActions.HOLD: {
        this.onActionWithComment(ProjectWorkflowActions.HOLD);
        break;
      }
      case ProjectWorkflowActions.RESUME: {
        workflowActionInput.action = ProjectWorkflowActions.RESUME;
        this.executeWorkflowAction$(workflowActionInput, 'Project resumed')
          .subscribe();
        break;
      }
      case ProjectWorkflowActions.ACCEPT: {
        workflowActionInput.action = ProjectWorkflowActions.ACCEPT;
        this.executeWorkflowAction$(workflowActionInput, 'Project accepted')
          .subscribe((updatedProject: Project) => {
            this.projectService.currentProjectChanged$.next(updatedProject);
          });
        break;
      }
      case ProjectWorkflowActions.REJECT: {
        this.onActionWithComment(ProjectWorkflowActions.REJECT);
        break;
      }
      case ProjectWorkflowActions.FUNDS_REQUESTED: {
        if ((this.project.requestFundList?.length || 0) === 0) {
          this.showFundsRequested();
        } else {
          this.fundsRequested([]);
        }
        break;
      }
      case ProjectWorkflowActions.FUNDS_PROGRAMMED: {
        if ((this.project.programmedFundList?.length || 0) === 0) {
          this.showFundsProgrammed();
        } else {
          this.fundsProgrammed([]);
        }

        break;
      }
      default: {
        break;
      }
    }
  }

  private fundsRequested(realPropertyProjectFund: RealPropertyProjectFund[]) {
    this.saveFundsWorkflow(realPropertyProjectFund, this.workflowActions.FUNDS_REQUESTED);
  }

  private fundsProgrammed(realPropertyProjectFund: RealPropertyProjectFund[]) {
    this.saveFundsWorkflow(realPropertyProjectFund, this.workflowActions.FUNDS_PROGRAMMED);
  }

  private showFundsRequested(): void {
    this.showFundsForm(this.workflowActions.FUNDS_REQUESTED);
  }

  private showFundsProgrammed(): void {
    this.showFundsForm(this.workflowActions.FUNDS_PROGRAMMED);
  }

  private showFundsForm(workflowAction: ProjectWorkflowActions) {
    this.confirmActionMessage = 'Funding information must be entered before setting a Project to ' + workflowAction + '.';
    this.currentAction = workflowAction;
    this.realPropertyProjectFund = new RealPropertyProjectFund();
    this.getContractTypes(workflowAction);
    this.fundsRequired = true;
  }

  private getContractTypes(workflowAction: ProjectWorkflowActions) {
    this.contractTypeOptions = [];
    switch (workflowAction) {
      case this.workflowActions.FUNDS_REQUESTED:
        this.projectLookupService.getProjectContractTypes()
          .pipe(takeUntil(this.destroy$))
          .subscribe(contractTypes => {
            this.contractTypeOptions = contractTypes.sort();
          });
        break;
      case this.workflowActions.FUNDS_PROGRAMMED:
        this.project.requestFundList.forEach(fund => {
          if ((this.contractTypeOptions.filter(contractTypeOption => contractTypeOption === fund.contractType)).length === 0) {
            this.contractTypeOptions.push(fund.contractType);
          }
        });
        this.contractTypeOptions.sort();
        break;
    }
  }

  private getFiscalYears(workflowAction: ProjectWorkflowActions) {
    this.fiscalYearOptions = [];
    this.realPropertyProjectFund.fiscalYear = null;
    this.projectCenterOptions = [];
    this.projectCenterSelectedOption = null;
    this.expenseCenterOptions = [];
    this.expenseCenterSelectedOption = null;
    this.commodityCodeOptions = [];
    this.commodityCodeSelectedOption = null;
    this.organizationCodeOptions = [];
    this.organizationCodeSelectedOption = null


    let getFiscalYears: Observable<string[]>;
    switch (workflowAction) {
      case this.workflowActions.FUNDS_REQUESTED:
        getFiscalYears = this.projectService.getAllFundingFiscalYears();
        break;
      case this.workflowActions.FUNDS_PROGRAMMED:
        getFiscalYears = this.projectService.getFiscalYearsForProgrammedFunds(this.project.id, this.realPropertyProjectFund.contractType);
    }

    getFiscalYears
      .pipe(takeUntil(this.destroy$))
      .subscribe(fiscalYears => {
        this.fiscalYearOptions = fiscalYears.sort();
      });
  }

  public contractTypeChanged(contractType: string) {
    this.getFiscalYears(this.currentAction);
  }

  public fiscalYearChanged(fiscalYear: string) {
    this.getProjectCenters(fiscalYear, this.currentAction);
  }

  private getProjectCenters(fiscalYear: string, workflowAction: ProjectWorkflowActions) {
    this.projectCenterOptions = [];
    this.projectCenterSelectedOption = null;
    this.expenseCenterOptions = [];
    this.expenseCenterSelectedOption = null;
    this.commodityCodeOptions = [];
    this.commodityCodeSelectedOption = null;
    this.organizationCodeOptions = [];
    this.organizationCodeSelectedOption = null

    let getProjectCenters: Observable<RealPropertyFundingNodeSummary[]>;
    switch (workflowAction) {
      case this.workflowActions.FUNDS_REQUESTED:
        getProjectCenters = this.projectService.getProjectFundingNodeSummaries(this.project.managedByNodeRef.id, fiscalYear);
        break;
      case this.workflowActions.FUNDS_PROGRAMMED:
        getProjectCenters = this.projectService.getProjectCentersForProgrammedFunds(this.project.id, this.realPropertyProjectFund.contractType, fiscalYear);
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
    this.getExpenseCenters(this.realPropertyProjectFund.fiscalYear, fundingNodeSummary?.id, this.currentAction);
  }

  private getExpenseCenters(fiscalYear: string, projectFundingNodeId: string, workflowAction: ProjectWorkflowActions) {
    this.expenseCenterOptions = [];
    this.expenseCenterSelectedOption = null;
    this.commodityCodeOptions = [];
    this.commodityCodeSelectedOption = null;
    this.organizationCodeOptions = [];
    this.organizationCodeSelectedOption = null

    if (projectFundingNodeId) {
      let getExpenseCenters: Observable<RealPropertyFundingNodeSummary[]>;
      switch (workflowAction) {
        case this.workflowActions.FUNDS_REQUESTED:
          getExpenseCenters = this.projectService.getExpenseFundingNodeSummaries(projectFundingNodeId, fiscalYear);
          break;
        case this.workflowActions.FUNDS_PROGRAMMED:
          getExpenseCenters = this.projectService.getExpenseCentersForProgrammedFunds(this.project.id, this.realPropertyProjectFund.contractType, fiscalYear, projectFundingNodeId);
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
    this.getCommodityCodes(this.realPropertyProjectFund.fiscalYear, this.projectCenterSelectedOption.id, fundingNodeSummary?.id, this.currentAction);
  }

  private getCommodityCodes(fiscalYear: string, projectFundingNodeId: string, expenseFundingNodeId: string, workflowAction: ProjectWorkflowActions) {
    this.commodityCodeOptions = [];
    this.commodityCodeSelectedOption = null;
    this.organizationCodeOptions = [];
    this.organizationCodeSelectedOption = null

      let getCommodityCodes: Observable<CommodityCodeRef[]>;
      switch (workflowAction) {
        case this.workflowActions.FUNDS_REQUESTED:
          getCommodityCodes = this.projectService.getCommodityCodeRefs(this.project.managedByNodeRef?.id);
          break;
        case this.workflowActions.FUNDS_PROGRAMMED:
          getCommodityCodes = this.projectService.getCommodityCodesForProgrammedFunds(this.project.id, this.realPropertyProjectFund.contractType,
            fiscalYear, projectFundingNodeId, expenseFundingNodeId);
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
                               commodityCodeId: string, workflowAction: ProjectWorkflowActions) {
    this.organizationCodeOptions = [];
    this.organizationCodeSelectedOption = null

    let getOrganizations: Observable<OrganizationCodeRef[]>;
    switch (workflowAction) {
      case this.workflowActions.FUNDS_REQUESTED:
        getOrganizations = this.realPropertyLookupService.getOrganizationCodeRefs();
        break;
      case this.workflowActions.FUNDS_PROGRAMMED:
        getOrganizations = this.projectService.getOrganizationCodesForProgrammedFunds(this.project.id, contractType,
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

  private setFundingNodeLabel(fundingNode: RealPropertyFundingNodeSummary): string {
    let label: string = this.stringArrayConcatPipe.transform([fundingNode.name, fundingNode.description], ' - ');
    if (fundingNode.status !== FundingStatus.ACTIVE) {
      label += (' - ' + (fundingNode.status || 'Unknown Status'));
    }
    return label;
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

  private saveFundsWorkflow(funds: RealPropertyProjectFund[], workflowAction: ProjectWorkflowActions) {
    if (this.validateDates(funds, workflowAction) && this.validateFundsActive()) {
      let fundsApi: Observable<Project>;
      switch (workflowAction) {
        case this.workflowActions.FUNDS_REQUESTED:
          fundsApi = this.projectService.fundsRequestedWorkflow(this.project.id, funds);
          break;
        case this.workflowActions.FUNDS_PROGRAMMED:
          fundsApi = this.projectService.fundsProgrammedWorkflow(this.project.id, funds);
          break;
      }
      fundsApi
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => this.isProcessing = false)
        )
        .subscribe((updatedProject: Project) => {
          this.workflowChanges.next(updatedProject);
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


  private validateDates(funds: RealPropertyProjectFund[], workflowAction: ProjectWorkflowActions): boolean {
    let returnVal: boolean = true;
    if (workflowAction === this.workflowActions.FUNDS_PROGRAMMED && (funds?.length || 0) > 0 && (this.project.requestFundList?.length || 0) > 0) {
      for (let i = 0; returnVal && i < funds.length; i++) {
        const minDate: Date = this.project.requestFundList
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

  private onActionWithComment(workflowAction: ProjectWorkflowActions): void {
    this.actionComment = '';
    this.currentAction = workflowAction;
  }

  public onCancelActionComment(): void {
    this.actionComment = null;
    this.currentAction = null;
  }

  public onCommentAddToAction() {
    const workflowActionInput = new ProjectWorkflowActionInput({
      projectId: this.project.id,
      action: null,
      comments: this.actionComment
    });

    switch (this.currentAction) {
      case ProjectWorkflowActions.HOLD: {
        workflowActionInput.action = ProjectWorkflowActions.HOLD;
        this.executeWorkflowAction$(workflowActionInput, 'Project put on hold')
          .pipe(finalize(() => this.actionComment = null))
          .subscribe();
        break;
       }
      case ProjectWorkflowActions.REJECT: {
        workflowActionInput.action = ProjectWorkflowActions.REJECT;
        this.executeWorkflowAction$(workflowActionInput, 'Project rejected')
          .pipe(finalize(() => this.actionComment = null))
          .subscribe();
        break;
      }
      case ProjectWorkflowActions.CANCEL: {
        this.cancelProjectClicked.emit();
        break;
      }
      default: {
        break;
      }
    }

    if (this.currentAction !== ProjectWorkflowActions.CANCEL) {
      this.currentAction = null;
    }
  }

  public submitCancelProject(): void {
    const workflowActionInput = new ProjectWorkflowActionInput({
      projectId: this.project.id,
      action: ProjectWorkflowActions.CANCEL,
      comments: this.actionComment
    });
    this.executeWorkflowAction$(workflowActionInput, 'Project cancelled')
      .pipe(
        finalize(() => {
          this.actionComment = null;
          this.currentAction = null;
        })
      )
      .subscribe();
  }

  private executeWorkflowAction$(workflowActionInput: ProjectWorkflowActionInput, message: string): Observable<Project> {
    this.isProcessing = true;
    return this.apiService.executeWorkflowAction(workflowActionInput)
      .pipe(
        tap(project => {
          this.refreshWorkflowSteps.emit(project);
          this.notification.successMsg(message);
          this.projectService.refreshProjectManagementDataRequired$.next(true);
          this.getActions();
        }),
        finalize(() => this.isProcessing = false),
        takeUntil(this.destroy$),
      );
  }

  public onRefresh() {
    this.getActions();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private setCommentProperties() {
    this.project.comments.forEach(comment => {
      if (!comment['dateCreatedFormatted']) {
        comment['dateCreatedFormatted'] = this.dateTimePipe.transform(comment.created);
      }
    });
    this.updateCommentWrapperButtons();
    if (this.commentsDataWrapperComponent) {
      this.commentsDataWrapperComponent.populateDataList(this.project.comments);
    }
  }

  public onCommentsDisplayUpdated(comments: ProjectReviewComment[]): void {
    if (comments) {
      this.displayComments = comments;
    }
  }

  public onNewComment(): void {
    this.newComment = new ProjectReviewComment();
    this.updateCommentWrapperButtons();
  }

  public updateCommentWrapperButtons(): void {
    this.commentDataWrapperSettings.headerButtons = [];

    if (!this.newComment && this.canAddWorkflowComments && this.project.isRecordActive && this.isEditable && !this.isRemovingComment) {
      this.commentDataWrapperSettings.headerButtons.push(this.newCommentHeaderButton);
    }
  }

  public onCommentAdd(comment: ProjectReviewComment) {
    if (comment) {
      this.isProcessing = true;
      if (this.project.workflowState.currentStep) {
        comment.workflowStep = this.project.workflowState.currentStep.name;
      }
      this.apiService.addComment(this.project.id, comment).pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.isProcessing = false;
        })
      ).subscribe(comments => {
        this.newComment = null;
        this.project.comments = comments;
        this.workflowChanges.next(this.project);
        this.setCommentProperties();
      });

    }
  }

  public onCommentSave(comment: ProjectReviewComment) {
    if (comment) {
      this.isProcessing = true;
      this.apiService.saveComment(this.project.id, comment).pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.isProcessing = false;
        })
      ).subscribe(comments => {
        this.project.comments = comments;
        this.workflowChanges.next(this.project);
        this.onCommentCancelEdit(comment);
        this.setCommentProperties();
      });

    }
  }

  public onCancelNewComment(): void {
    this.newComment = null;
    this.updateCommentWrapperButtons();
  }

  public onCommentCancelEdit(comment: ProjectReviewComment): void {
    this.commentsInEdit.delete(comment.id);
  }

  public onRemoveComment(comment: ProjectReviewComment): void {
    this.toggleButtonsOnRemoveComment(true);
    comment.isMarkedForDelete = true;
  }

  public onCancelRemoveComment(comment: ProjectReviewComment): void {
    comment.isMarkedForDelete = false;
    this.toggleButtonsOnRemoveComment(false);
  }

  public onConfirmRemoveComment(comment: ProjectReviewComment): void {
    this.isProcessing = true;
    this.apiService.removeComment(this.project.id, comment).pipe(
      takeUntil(this.destroy$),
      finalize(() => {
        this.isProcessing = false;
        this.toggleButtonsOnRemoveComment(false);
      })
    ).subscribe(comments => {
      this.project.comments = comments;
      this.workflowChanges.next(this.project);
      this.setCommentProperties();
    });
  }

  public onEditComment(comment: ProjectReviewComment): void {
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
}
