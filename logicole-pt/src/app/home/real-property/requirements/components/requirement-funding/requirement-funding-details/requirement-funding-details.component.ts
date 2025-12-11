import {
  AfterViewInit,
  Component,
  EventEmitter,
  Input,
  OnChanges,
  OnDestroy,
  OnInit,
  Output,
  QueryList,
  SimpleChanges,
  ViewChild,
  ViewChildren
} from '@angular/core';
import {Requirement} from '../../../models/requirement.model';
import {Observable, Subject, Subscription} from 'rxjs';
import {RealPropertyProjectFund} from '../../../../models/real-property-project-fund.model';
import {PopoverDirective} from 'ngx-bootstrap/popover';
import {finalize, takeUntil} from 'rxjs/operators';
import {RequirementsService} from '../../../../services/requirements.service';
import {CommodityCodeRef} from '../../../../../catalog/models/commodity-code-ref.model';
import {v4 as uuid} from 'uuid';
import {UtilService} from '../../../../../../services/util.service';
import {RealPropertyLookupApiService} from '../../../../services/real-property-lookup-api.service';
import {OrganizationCodeRef} from '../../../../models/organization-code-ref.model';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {FundingNodeRef} from '../../../../../finance/models/funding-node-ref.model';
import {RealPropertyFunding} from '../../../../models/real-property-funding.model';
import {PermissionService} from '../../../../../../services/permission.service';
import {ProjectLookupService} from '../../../../services/project-lookup.service';
import {DmlesDatePipe} from '../../../../../../pipes/dmles-date.pipe';
import {StringArrayConcatPipe} from '../../../../../../pipes/string-array-concat.pipe';
import {FundingType} from '../../../../models/funding-type.enum';
import {ContentConstants} from '@lc-constants/*';
import {RealPropertyFundingNodeSummary} from '../../../../models/real-property-funding-node-summary.model';
import {FundingStatus} from '../../../../../finance/enums/funding-status.enum';

type RequirementFundingCommodityCodeRef = CommodityCodeRef & { label: string };
type RequirementFundingOrganizationCodeRef = OrganizationCodeRef & { label: string };
type RequirementFundingNodeSummary = RealPropertyFundingNodeSummary & { label: string };
type RequirementRPProjectFund = RealPropertyProjectFund & {
  id: string,
  isNew: boolean,
  isMarkedForDelete: boolean,
  hasProgrammedFunds: boolean,
  projectStatus: string,
  expenseStatus: string,
  projectDisplayText: string,
  expenseDisplayText: string,
  isEditable: boolean
};

interface RequirementFiscalYears {
  fiscalYears: string[];
  contractType: string;
}

interface RequirementProjectFundingNodes {
  fundingNodeSummaries: RequirementFundingNodeSummary[];
  contractType: string;
  fiscalYear: string;
}

interface RequirementExpenseFundingNodes {
  fundingNodeSummaries: RequirementFundingNodeSummary[];
  contractType: string;
  fiscalYear: string;
  projectFundingNodeId: string;
}

interface RequirementFundingCommodityCodes {
  commodityCodeRefs: RequirementFundingCommodityCodeRef[];
  contractType: string;
  fiscalYear: string;
  projectFundingNodeId: string;
  expenseFundingNodeId: string;
}

interface RequirementFundingOrganizations {
  organizationCodeRefs: RequirementFundingOrganizationCodeRef[];
  contractType: string;
  fiscalYear: string;
  projectFundingNodeId: string;
  expenseFundingNodeId: string;
  commodityCodeId: string;
}

@Component({
  selector: 'lc-requirement-funding-details',
  templateUrl: './requirement-funding-details.component.html',
  styleUrls: ['./requirement-funding-details.component.scss']
})
export class RequirementFundingDetailsComponent implements OnInit, OnChanges, OnDestroy, AfterViewInit {

  @Input() public requirement: Requirement;
  @Input() public fundingType: FundingType;
  @Input() public isEditable: boolean = true;
  @Input() public hasEditPermission: boolean = false;
  @Output() public fundingChanges: EventEmitter<Requirement> = new EventEmitter<Requirement>();

  public FundingType = FundingType;

  @ViewChild(NgForm) public fundsForm: NgForm;

  @ViewChildren(PopoverDirective) public popovers: QueryList<PopoverDirective>;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public FundingStatus = FundingStatus;

  public loadingFunds: boolean = false;
  public funds: RealPropertyProjectFund[] = [];
  public fundsPanelCollapsed: boolean = false;
  public editingFunds: boolean = false;

  private popoverSubscriptions: Subscription[] = [];

  public contractTypeOptions: string[] = [];

  public fiscalYearOptions: { [key: string]: RequirementFiscalYears[] }[] = [];

  public projectCenterOptions: { [key: string]: RequirementProjectFundingNodes[] }[] = [];
  public projectCenterSelectedOption: { [key: string]: RequirementFundingNodeSummary }[] = [];

  public expenseCenterOptions: { [key: string]: RequirementExpenseFundingNodes[] }[] = [];
  public expenseCenterSelectedOption: { [key: string]: RequirementFundingNodeSummary }[] = [];

  public allCommodityCodeRefOptions: CommodityCodeRef[] = [];
  public commodityCodeOptions: { [key: string]: RequirementFundingCommodityCodes[] }[] = [];
  public commodityCodeSelectedOption: { [key: string]: RequirementFundingCommodityCodeRef }[] = [];

  public organizationCodeOptions: { [key: string]: RequirementFundingOrganizations[] }[] = [];
  public organizationCodeSelectedOption: { [key: string]: RequirementFundingOrganizationCodeRef }[] = [];

  public fundsToEdit: RequirementRPProjectFund[] = [];

  constructor(public requirementsService: RequirementsService,
              private realPropertyLookupService: RealPropertyLookupApiService,
              private projectLookupService: ProjectLookupService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private stringArrayConcatPipe: StringArrayConcatPipe,
              private datePipe: DmlesDatePipe) {
  }

  public ngOnInit(): void {
    this.initData();
  }

  public ngAfterViewInit() {
    this.processPopoverChanges(this.popovers);

    this.popovers.changes
      .pipe(takeUntil(this.destroy$))
      .subscribe(popovers => {
        this.processPopoverChanges(popovers);
      });
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes?.requirement && !changes.requirement.firstChange) {
      this.initData();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditing(value: boolean) {
    this.editingFunds = value;
    this.requirementsService.editingAnyComponent = value;
  }

  private processPopoverChanges(popovers: QueryList<PopoverDirective>): void {
    this.popoverSubscriptions.forEach(subscription => subscription.unsubscribe());
    this.popoverSubscriptions = [];

    popovers.forEach((popover: PopoverDirective) => {
      this.popoverSubscriptions.push(popover.onShown
        .pipe(takeUntil(this.destroy$))
        .subscribe(() => {
          popovers
            .filter(p => p !== popover)
            .forEach(p => p.hide());
        }));
    });
  }

  public initData() {
    switch (this.fundingType) {
      case FundingType.REQUESTED:
        this.funds = (this.requirement.requestFundList || []);
        break;
      case FundingType.PROGRAMMED:
        this.funds = (this.requirement.programmedFundList || []);
        break;
    }

    this.funds
      .sort((a, b) => {
        return b.contractType.localeCompare(a.contractType)
          || a.fiscalYear.localeCompare(b.fiscalYear)
          || (this.datePipe.transform(a.createdDate, ContentConstants.FORMAT_DATE) || '').localeCompare((this.datePipe.transform(b.createdDate, ContentConstants.FORMAT_DATE) || ''));
      });
  }

  private loadContractTypes() {
    this.contractTypeOptions = [];
    switch (this.fundingType) {
      case FundingType.REQUESTED:
        this.projectLookupService.getProjectContractTypes()
          .pipe(takeUntil(this.destroy$))
          .subscribe(contractTypes => {
            this.contractTypeOptions = contractTypes.sort();
            this.fundsToEdit.filter(fund => fund.isNew).forEach(fund => {
              this.loadFiscalYears(fund);
            });
          });
        break;
      case FundingType.PROGRAMMED:
        this.requirement.requestFundList.forEach(fund => {
          if ((this.contractTypeOptions.filter(contractTypeOption => contractTypeOption === fund.contractType)).length === 0) {
            this.contractTypeOptions.push(fund.contractType);
          }
        });
        this.fundsToEdit.filter(fund => fund.isNew).forEach(fund => {
          this.loadFiscalYears(fund);
        });
        break;
    }
  }

  private loadFiscalYears(fund: RequirementRPProjectFund) {
    if (fund?.contractType) {
      const existingFiscalYearKey = Object.keys(this.fiscalYearOptions)
        .find(key => this.fiscalYearOptions[key].contractType === fund.contractType);

      if (existingFiscalYearKey) {
        this.setFiscalYearOptions(this.fiscalYearOptions[existingFiscalYearKey].fiscalYears, fund);
      } else {

        let getFiscalYears: Observable<string[]>;
        switch (this.fundingType) {
          case FundingType.REQUESTED:
            getFiscalYears = this.requirementsService.getAllFundingFiscalYears();
            break;
          case FundingType.PROGRAMMED:
            getFiscalYears = this.requirementsService.getFiscalYearsForProgrammedFunds(this.requirement.id, fund.contractType);
            break;
        }

        getFiscalYears
          .pipe(takeUntil(this.destroy$))
          .subscribe(fiscalYears => {
            this.setFiscalYearOptions(fiscalYears, fund);
          });
      }
    } else {
      this.resetFiscalYearOptions(fund);
    }
  }

  private resetFiscalYearOptions(fund: RequirementRPProjectFund) {
    this.fiscalYearOptions[fund.id] = {};
    this.fiscalYearOptions[fund.id].fiscalYears = [];
    this.fiscalYearOptions[fund.id].contractType = '';
    fund.fiscalYear = null;
    this.resetProjectCenterOptions(fund.id);
  }

  private setFiscalYearOptions(fiscalYears: string[], fund: RequirementRPProjectFund) {
    this.fiscalYearOptions[fund.id] = {};
    this.fiscalYearOptions[fund.id].fiscalYears = fiscalYears.sort();
    this.fiscalYearOptions[fund.id].contractType = fund.contractType;
    this.setSelectedFiscalYear(fund);
  }

  private setSelectedFiscalYear(fund: RequirementRPProjectFund) {
    const selectedFiscalYear = this.fiscalYearOptions[fund.id].fiscalYears.find(fiscalYear => fiscalYear === this.getSelectedProjectCenterId(fund));
    if (!selectedFiscalYear) {
      fund.fiscalYear = null;
    }
    this.loadProjectCenters(fund);
  }

  private loadProjectCenters(fund: RequirementRPProjectFund) {
    if (fund?.fiscalYear) {
      const existingProjectCenterKey = Object.keys(this.projectCenterOptions)
        .find(key => this.projectCenterOptions[key].contractType === fund.contractType
          && this.projectCenterOptions[key].fiscalYear === fund.fiscalYear);

      if (existingProjectCenterKey) {
        this.setProjectCenterOptions(this.projectCenterOptions[existingProjectCenterKey].fundingNodeSummaries, fund);
      } else {

        let getProjectCenters: Observable<RealPropertyFundingNodeSummary[]>;
        switch (this.fundingType) {
          case FundingType.REQUESTED:
            getProjectCenters = this.requirementsService.getProjectFundingNodeSummaries(this.requirement.managedByNodeRef.id, fund.fiscalYear);
            break;
          case FundingType.PROGRAMMED:
            getProjectCenters = this.requirementsService.getProjectCentersForProgrammedFunds(this.requirement.id, fund.contractType, fund.fiscalYear);
            break;
        }

        getProjectCenters
          .pipe(takeUntil(this.destroy$))
          .subscribe(fundingNodes => {
            this.setProjectCenterOptions(fundingNodes, fund);
          });
      }
    } else {
      this.resetProjectCenterOptions(fund.id);
    }
  }

  private resetProjectCenterOptions(fundId: string) {
    this.projectCenterOptions[fundId] = {};
    this.projectCenterOptions[fundId].fundingNodeSummaries = [];
    this.projectCenterOptions[fundId].contractType = '';
    this.projectCenterOptions[fundId].fiscalYear = '';
    this.projectCenterSelectedOption[fundId] = null;
    this.resetExpenseCenterOptions(fundId);
  }

  private setProjectCenterOptions(fundingNodes: RealPropertyFundingNodeSummary[], fund: RequirementRPProjectFund) {
    this.projectCenterOptions[fund.id] = {};
    this.projectCenterOptions[fund.id].fundingNodeSummaries = fundingNodes
      .map(fundingNode => ({
        ...new RealPropertyFundingNodeSummary(fundingNode),
        label: this.setFundingNodeLabel(fundingNode)
      }))
      .sort((a, b) => {
        return a.label.localeCompare(b.label);
      });
    this.projectCenterOptions[fund.id].fiscalYear = fund.fiscalYear;
    this.projectCenterOptions[fund.id].contractType = fund.contractType;
    this.setSelectedProjectCenter(fund);
  }

  private getSelectedProjectCenterId(fund: RequirementRPProjectFund): string {
    let selectedId: string;
    selectedId = this.projectCenterSelectedOption[fund.id]?.id;
    if (!selectedId) {
      selectedId = fund?.funding?.projectFundingNodeRef?.id;
    }
    return selectedId;
  }

  private setSelectedProjectCenter(fund: RequirementRPProjectFund) {
    const selectedFundingNode = this.projectCenterOptions[fund.id].fundingNodeSummaries.find(fundingNode => fundingNode.id === this.getSelectedProjectCenterId(fund));
    if (selectedFundingNode) {
      this.projectCenterSelectedOption[fund.id] = selectedFundingNode;
    } else {
      this.projectCenterSelectedOption[fund.id] = null;
    }
    this.loadExpenseCenters(fund);
  }

  private loadExpenseCenters(fund: RequirementRPProjectFund) {
    const projectCenterId = this.projectCenterSelectedOption[fund.id]?.id;
    if (projectCenterId && fund.fiscalYear) {
      const existingExpenseCenterKey = Object.keys(this.expenseCenterOptions)
        .find(key => this.expenseCenterOptions[key].contractType === fund.contractType
          && this.expenseCenterOptions[key].fiscalYear === fund.fiscalYear
          && this.expenseCenterOptions[key].projectFundingNodeId === projectCenterId);

      if (existingExpenseCenterKey) {
        this.setExpenseCenterOptions(this.expenseCenterOptions[existingExpenseCenterKey].fundingNodeSummaries, fund);
      } else {

        let getExpenseCenters: Observable<RealPropertyFundingNodeSummary[]>;
        switch (this.fundingType) {
          case FundingType.REQUESTED:
            getExpenseCenters = this.requirementsService.getExpenseFundingNodeSummaries(projectCenterId, fund.fiscalYear);
            break;
          case FundingType.PROGRAMMED:
            getExpenseCenters = this.requirementsService.getExpenseCentersForProgrammedFunds(this.requirement.id, fund.contractType, fund.fiscalYear, projectCenterId);
            break;
        }

        getExpenseCenters
          .pipe(takeUntil(this.destroy$))
          .subscribe(fundingNodes => {
            this.setExpenseCenterOptions(fundingNodes, fund);
          });
      }
    } else {
      this.resetExpenseCenterOptions(fund.id);
    }
  }

  private setExpenseCenterOptions(fundingNodes: RealPropertyFundingNodeSummary[], fund: RequirementRPProjectFund) {
    this.expenseCenterOptions[fund.id] = {};
    this.expenseCenterOptions[fund.id].fundingNodeSummaries = fundingNodes
      .map(fundingNode => ({
        ...new RealPropertyFundingNodeSummary(fundingNode),
        label: this.setFundingNodeLabel(fundingNode)
      }))
      .sort((a, b) => {
        return a.label.localeCompare(b.label);
      });
    this.expenseCenterOptions[fund.id].contractType = fund.contractType;
    this.expenseCenterOptions[fund.id].fiscalYear = fund.fiscalYear;
    this.expenseCenterOptions[fund.id].projectFundingNodeId = fund.funding?.projectFundingNodeRef?.id;
    this.setSelectedExpenseCenter(fund);
  }

  private resetExpenseCenterOptions(fundId: string) {
    this.expenseCenterOptions[fundId] = {};
    this.expenseCenterOptions[fundId].fundingNodeSummaries = [];
    this.expenseCenterOptions[fundId].contractType = '';
    this.expenseCenterOptions[fundId].fiscalYear = '';
    this.expenseCenterOptions[fundId].projectFundingNodeId = '';
    this.expenseCenterSelectedOption[fundId] = null;
  }

  private getSelectedExpenseCenterId(fund: RequirementRPProjectFund): string {
    let selectedId: string;
    selectedId = this.expenseCenterSelectedOption[fund.id]?.id;
    if (!selectedId) {
      selectedId = fund.funding?.expenseFundingNodeRef?.id;
    }
    return selectedId;
  }

  private setSelectedExpenseCenter(fund: RequirementRPProjectFund) {
    const selectedFundingNode = this.expenseCenterOptions[fund.id].fundingNodeSummaries.find(fundingNode => fundingNode.id === this.getSelectedExpenseCenterId(fund));
    if (selectedFundingNode) {
      this.expenseCenterSelectedOption[fund.id] = selectedFundingNode;
    } else {
      this.expenseCenterSelectedOption[fund.id] = null;
    }
    this.loadCommodityCodes(fund);
  }

  private loadCommodityCodes(fund: RequirementRPProjectFund) {
    switch (this.fundingType) {
      case FundingType.REQUESTED:
        if ((this.allCommodityCodeRefOptions?.length || 0) > 0) {
          this.setCommodityCodeRefOptions(this.allCommodityCodeRefOptions, fund);
        } else {
          this.requirementsService.getCommodityCodeRefs(this.requirement.managedByNodeRef.id)
            .pipe(takeUntil(this.destroy$))
            .subscribe(commodityCodeRefs => {
              this.allCommodityCodeRefOptions = commodityCodeRefs.map(ref => new CommodityCodeRef(ref));
              this.setCommodityCodeRefOptions(this.allCommodityCodeRefOptions, fund);
            });
        }
        break;
      case FundingType.PROGRAMMED:
        const projectCenterId = this.getSelectedProjectCenterId(fund);
        const expenseCenterId = this.getSelectedExpenseCenterId(fund);

        const existingCommodityCodeRefKey = Object.keys(this.commodityCodeOptions)
          .find(key => this.commodityCodeOptions[key].contractType === fund.contractType
            && this.commodityCodeOptions[key].fiscalYear === fund.fiscalYear
            && this.commodityCodeOptions[key].projectFundingNodeId === projectCenterId
            && this.commodityCodeOptions[key].expenseFundingNodeId === expenseCenterId
          );

        if (existingCommodityCodeRefKey) {
          this.setCommodityCodeRefOptions(this.commodityCodeOptions[existingCommodityCodeRefKey].commodityCodeRefs, fund);
        } else {
          this.requirementsService.getCommodityCodesForProgrammedFunds(this.requirement.id, fund.contractType, fund.fiscalYear, projectCenterId, expenseCenterId)
            .pipe(takeUntil(this.destroy$))
            .subscribe(commodityCodes => {
              this.setCommodityCodeRefOptions(commodityCodes, fund);
            });
        }
    }
  }

  private resetCommodityCodeOptions(fundId: string) {
    this.commodityCodeOptions[fundId] = {};
    this.commodityCodeOptions[fundId].commodityCodeRefs = [];
    this.commodityCodeOptions[fundId].contractType = '';
    this.commodityCodeOptions[fundId].fiscalYear = '';
    this.commodityCodeOptions[fundId].projectFundingNodeId = '';
    this.commodityCodeOptions[fundId].expenseFundingNodeId = '';
    this.commodityCodeSelectedOption[fundId] = null;
  }

  private setCommodityCodeRefOptions(commodityCodeRefs: CommodityCodeRef[], fund: RequirementRPProjectFund) {
    this.commodityCodeOptions[fund.id] = {};
    this.commodityCodeOptions[fund.id].commodityCodeRefs = commodityCodeRefs
      .map(commodityCodeRef => ({
        ...new CommodityCodeRef(commodityCodeRef),
        label: this.stringArrayConcatPipe.transform([commodityCodeRef.code, commodityCodeRef.name], ' - ')
      }))
      .sort((a, b) => {
        return a.label.localeCompare(b.label);
      });
    this.commodityCodeOptions[fund.id].contractType = fund.contractType;
    this.commodityCodeOptions[fund.id].fiscalYear = fund.fiscalYear;
    this.commodityCodeOptions[fund.id].projectFundingNodeId = fund.funding?.projectFundingNodeRef?.id;
    this.commodityCodeOptions[fund.id].expenseFundingNodeId = fund.funding?.expenseFundingNodeRef?.id;
    this.setSelectedCommodityCode(fund);
  }

  private getSelectedCommodityCodeId(fund: RequirementRPProjectFund): string {
    let selectedId: string;
    selectedId = this.commodityCodeSelectedOption[fund.id]?.id;
    if (!selectedId) {
      selectedId = fund.funding?.commodityCodeRef?.id;
    }
    return selectedId;
  }

  private setSelectedCommodityCode(fund: RequirementRPProjectFund) {
    const selectedCode = this.commodityCodeOptions[fund.id].commodityCodeRefs.find(code => code.id === this.getSelectedCommodityCodeId(fund));
    if (selectedCode) {
      this.commodityCodeSelectedOption[fund.id] = selectedCode;
    } else {
      this.commodityCodeSelectedOption[fund.id] = null;
    }
  }

  private loadOrganizationCodes(fund: RequirementRPProjectFund) {
    let getOrganizations: Observable<OrganizationCodeRef[]>;
    switch (this.fundingType) {
      case FundingType.REQUESTED:
        getOrganizations = this.realPropertyLookupService.getOrganizationCodeRefs();
        break;
      case FundingType.PROGRAMMED:
        const projectCenterId = this.getSelectedProjectCenterId(fund);
        const expenseCenterId = this.getSelectedExpenseCenterId(fund);
        const commodityCodeId = this.getSelectedCommodityCodeId(fund);
        getOrganizations = this.requirementsService.getOrganizationCodesForProgrammedFunds(this.requirement.id, fund.contractType,
          fund.fiscalYear, projectCenterId, expenseCenterId, commodityCodeId);
    }

    getOrganizations
      .pipe(takeUntil(this.destroy$))
      .subscribe(organizationCodes => {
        this.setOrganizationOptions(organizationCodes, fund);
      });
  }

  private resetOrganizationCodeOptions(fundId: string) {
    this.organizationCodeOptions[fundId] = {};
    this.organizationCodeOptions[fundId].organizationCodeRefs = [];
    this.organizationCodeOptions[fundId].contractType = '';
    this.organizationCodeOptions[fundId].fiscalYear = '';
    this.organizationCodeOptions[fundId].projectFundingNodeId = '';
    this.organizationCodeOptions[fundId].expenseFundingNodeId = '';
    this.organizationCodeOptions[fundId].commodityCodeId = '';
    this.organizationCodeSelectedOption[fundId] = null;
  }

  private setOrganizationOptions(organizationCodeRefs: OrganizationCodeRef[], fund: RequirementRPProjectFund) {
    this.organizationCodeOptions[fund.id] = {};
    this.organizationCodeOptions[fund.id].organizationCodeRefs = organizationCodeRefs
      .map(organizationCodeRef => ({
        ...new OrganizationCodeRef(organizationCodeRef),
        label: this.stringArrayConcatPipe.transform([organizationCodeRef.code, organizationCodeRef.name], ' - ')
      }))
      .sort((a, b) => {
        return a.label.localeCompare(b.label);
      });
    this.organizationCodeOptions[fund.id].contractType = fund.contractType;
    this.organizationCodeOptions[fund.id].fiscalYear = fund.fiscalYear;
    this.organizationCodeOptions[fund.id].projectFundingNodeId = fund.funding?.projectFundingNodeRef?.id;
    this.organizationCodeOptions[fund.id].expenseFundingNodeId = fund.funding?.expenseFundingNodeRef?.id;
    this.organizationCodeOptions[fund.id].commodityCodeId = fund.funding?.commodityCodeRef?.id;
    this.setSelectedOrganizationCode(fund);
  }

  private setSelectedOrganizationCode(fund: RequirementRPProjectFund) {
    const selectedCode = this.organizationCodeOptions[fund.id].organizationCodeRefs.find(code => code.id === this.organizationCodeSelectedOption[fund.id]?.id);
    if (selectedCode) {
      this.organizationCodeSelectedOption[fund.id] = selectedCode;
    } else {
      this.organizationCodeSelectedOption[fund.id] = null;
    }
  }

  public editFunds() {
    if ((this.funds?.length || 0) === 0) {
      this.addFund();
      this.setEditing(true);
    } else {
      this.requirementsService.getProjectFundingNodeStatuses(this.requirement.id, this.fundingType.toLowerCase())
        .pipe(
          takeUntil(this.destroy$),
          finalize(() => {
            this.setEditing(true);
          })
        )
        .subscribe(fundingNodeSummaries => {

          this.fundsToEdit = this.funds.map(fund => {
            const projectStatus: string = fundingNodeSummaries.find(summary => summary.id === fund.funding?.projectFundingNodeRef?.id)?.status || FundingStatus.ACTIVE;
            const expenseStatus: string = fundingNodeSummaries.find(summary => summary.id === fund.funding?.expenseFundingNodeRef?.id)?.status || FundingStatus.ACTIVE;

            return {
              ...new RealPropertyProjectFund(fund),
              id: uuid(),
              isNew: false,
              isMarkedForDelete: false,
              hasProgrammedFunds: this.fundingType !== FundingType.PROGRAMMED && this.hasProgrammedFunds(fund),
              projectStatus: projectStatus,
              expenseStatus: expenseStatus,
              projectDisplayText: this.stringArrayConcatPipe.transform([fund.funding?.projectFundingNodeRef?.name, fund.funding?.projectFundingNodeRef?.description], ' - '),
              expenseDisplayText: this.stringArrayConcatPipe.transform([fund.funding?.expenseFundingNodeRef?.name, fund.funding?.expenseFundingNodeRef?.description], ' - '),
              isEditable: projectStatus === FundingStatus.ACTIVE && expenseStatus === FundingStatus.ACTIVE
            }
          });
        });
    }
  }

  private hasProgrammedFunds(rFund: RealPropertyProjectFund): boolean {
    return (this.requirement.programmedFundList?.length || 0) > 0
      && this.requirement.programmedFundList.findIndex(pFund =>
        pFund.contractType === rFund.contractType
        && pFund.fiscalYear === rFund.fiscalYear
        && pFund.funding?.projectFundingNodeRef?.id === rFund.funding?.projectFundingNodeRef?.id
        && pFund.funding?.expenseFundingNodeRef?.id === rFund.funding?.expenseFundingNodeRef?.id
        && pFund.funding?.commodityCodeRef?.id === rFund.funding?.commodityCodeRef?.id
        && pFund.organizationCodeRef?.id === rFund.organizationCodeRef?.id
      ) >= 0;
  }

  public cancelEditFunds() {
    this.setEditing(false);
    this.clearFundsState();
  }

  private setFundingNodeLabel(fundingNode: RealPropertyFundingNodeSummary): string {
    let label: string = this.stringArrayConcatPipe.transform([fundingNode.name, fundingNode.description], ' - ');
    if (fundingNode.status !== FundingStatus.ACTIVE) {
      label += (' - ' + (fundingNode.status || 'Unknown Status'));
    }
    return label;
  }

  public saveFunds() {
    if (this.fundsForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.fundsForm));
    } else {
      if (this.validateNewFundsActive(this.fundsToEdit)) {
        const fundsToSave: RealPropertyProjectFund[] = this.fundsToEdit
          .filter(fund => fund.isMarkedForDelete === false)
          .map(fund => {
            if (fund.isNew) {
              fund.funding.projectFundingNodeRef.id = this.projectCenterSelectedOption[fund.id]?.id;
              fund.funding.expenseFundingNodeRef.id = this.expenseCenterSelectedOption[fund.id]?.id;
              fund.funding.commodityCodeRef.id = this.commodityCodeSelectedOption[fund.id]?.id;
              fund.organizationCodeRef = this.organizationCodeOptions[fund.id].organizationCodeRefs.find(org => org.id === this.organizationCodeSelectedOption[fund.id]?.id);
            }
            return new RealPropertyProjectFund(fund);
          });


      if (this.validateDates(fundsToSave) && this.validateNoDuplicates(fundsToSave)) {
        let saveFunds: Observable<Requirement>;
        switch (this.fundingType) {
          case FundingType.REQUESTED:
            saveFunds = this.requirementsService.saveRequestFunds(this.requirement.id, fundsToSave);
            break;
          case FundingType.PROGRAMMED:
            saveFunds = this.requirementsService.saveProgrammedFunds(this.requirement.id, fundsToSave);
            break;
        }

        saveFunds
          .pipe(
            takeUntil(this.destroy$),
            finalize(() => {
              this.setEditing(false);
              this.clearFundsState();
              this.notificationService.successMsg(this.fundingType + ' Funding information saved successfully.');
            })
          )
          .subscribe(requirement => {
            this.fundingChanges.next(requirement);
          });
      }
      }
    }
  }
  private validateNewFundsActive(funds: RequirementRPProjectFund[]): boolean {
    let returnVal: boolean = true;

    if ((funds?.length || 0) > 0) {
      for (let i = 0; returnVal && i < funds.length; i++) {
        if (funds[i].isNew && (this.projectCenterSelectedOption[funds[i].id]?.status !== FundingStatus.ACTIVE || this.expenseCenterSelectedOption[funds[i].id]?.status !== FundingStatus.ACTIVE)) {
          returnVal = false;
          this.notificationService.errorMsg('All New Project and Expense Centers entries must be active.');
        }
      }
      return returnVal;
    } else {
      return returnVal;
    }
  }

  private validateNoDuplicates(funds: RealPropertyProjectFund[]): boolean {
    let returnVal: boolean = true;

    if (funds && funds.length > 1) {
      for (let i = 0; returnVal && i < funds.sort((a, b) =>
        a.contractType.localeCompare(b.contractType)
        || a.fiscalYear.localeCompare(b.fiscalYear)
        || a.funding?.projectFundingNodeRef?.id?.localeCompare(b.funding?.projectFundingNodeRef?.id)
        || a.funding?.expenseFundingNodeRef?.id?.localeCompare(b.funding?.expenseFundingNodeRef?.id)
        || a.funding?.commodityCodeRef?.id?.localeCompare(b.funding?.commodityCodeRef?.id)
        || a.organizationCodeRef?.id?.localeCompare(b.organizationCodeRef?.id)
        || this.datePipe.transform(a.createdDate)?.localeCompare(this.datePipe.transform(b.createdDate))
      ).length; i++) {
        if (i > 0) {
          if (funds[i].contractType === funds[i - 1].contractType
            && funds[i].fiscalYear === funds[i - 1].fiscalYear
            && funds[i].funding?.projectFundingNodeRef?.id === funds[i - 1].funding?.projectFundingNodeRef?.id
            && funds[i].funding?.expenseFundingNodeRef?.id === funds[i - 1].funding?.expenseFundingNodeRef?.id
            && funds[i].funding?.commodityCodeRef?.id === funds[i - 1].funding?.commodityCodeRef?.id
            && funds[i].organizationCodeRef?.id === funds[i - 1].organizationCodeRef?.id
            && this.datePipe.transform(funds[i].createdDate) === this.datePipe.transform(funds[i - 1].createdDate)
          ) {
            returnVal = false;
            this.notificationService.errorMsg('Contract Type + FY + Project + Expense + CommClass/EOR + Org + ' + this.fundingType + ' Date must be unique.');
          }
        }
      }
      return returnVal;
    } else {
      return returnVal;
    }
  }

  private validateDates(funds: RealPropertyProjectFund[]): boolean {
    let returnVal: boolean = true;
    if (this.fundingType === FundingType.PROGRAMMED && (funds?.length || 0) > 0 && (this.requirement.requestFundList?.length || 0) > 0) {
      for (let i = 0; returnVal && i < funds.length; i++) {
        const minDate: Date = this.requirement.requestFundList
          .filter(fund => fund.contractType === funds[i].contractType
            && fund.fiscalYear === funds[i].fiscalYear
            && fund.funding?.projectFundingNodeRef?.id === funds[i].funding?.projectFundingNodeRef?.id
            && fund.funding?.expenseFundingNodeRef?.id === funds[i].funding?.expenseFundingNodeRef?.id
            && fund.funding?.commodityCodeRef?.id === funds[i].funding?.commodityCodeRef?.id
            && fund.organizationCodeRef?.id === funds[i].organizationCodeRef?.id
          )
          .reduce((a, b) => {
            return this.datePipe.transform(a.createdDate, ContentConstants.FORMAT_DATE) < this.datePipe.transform(b.createdDate, ContentConstants.FORMAT_DATE) ? a : b;
          }).createdDate;

        if (!this.utilService.isNullOrEmpty(minDate)) {
          const minDateString = this.datePipe.transform(minDate, ContentConstants.FORMAT_DATE);
          if (this.datePipe.transform(funds[i].createdDate, ContentConstants.FORMAT_DATE) < minDateString) {
            returnVal = false;
            this.notificationService.errorMsg(FundingType.PROGRAMMED + ' Date must be on or after ' + FundingType.REQUESTED + ' Date (' + minDateString + ').');
          }
        }
      }
    }
    return returnVal;
  }

  public contractTypeChanged(contractType: string, fund: RequirementRPProjectFund) {
    if (this.utilService.isNullOrEmpty(contractType)) {
      this.resetOrganizationCodeOptions(fund.id);
      this.resetCommodityCodeOptions(fund.id);
      this.resetExpenseCenterOptions(fund.id);
      this.resetProjectCenterOptions(fund.id);
      this.resetFiscalYearOptions(fund);
    } else {
      this.loadFiscalYears(fund);
    }
  }

  public fiscalYearChanged(fiscalYear: string, fund: RequirementRPProjectFund) {
    if (this.utilService.isNullOrEmpty(fiscalYear)) {
      this.resetOrganizationCodeOptions(fund.id);
      this.resetCommodityCodeOptions(fund.id);
      this.resetExpenseCenterOptions(fund.id);
      this.resetProjectCenterOptions(fund.id);
    } else {
      this.loadProjectCenters(fund);
    }
  }

  public projectCenterChanged(fundingNodeSummary: RequirementFundingNodeSummary, fund: RequirementRPProjectFund) {
    if (this.utilService.isNullOrEmpty(fundingNodeSummary)) {
      this.resetOrganizationCodeOptions(fund.id);
      this.resetCommodityCodeOptions(fund.id);
      this.resetExpenseCenterOptions(fund.id);
    } else {
      this.loadExpenseCenters(fund);
    }
  }

  public expenseCenterChanged(fundingNodeSummary: RequirementFundingNodeSummary, fund: RequirementRPProjectFund) {
    if (this.utilService.isNullOrEmpty(fundingNodeSummary)) {
      this.resetOrganizationCodeOptions(fund.id);
      this.resetCommodityCodeOptions(fund.id);
    } else {
      this.loadCommodityCodes(fund);
    }
  }

  public commodityCodeChanged(commodityCodeRef: RequirementFundingCommodityCodeRef, fund: RequirementRPProjectFund) {
    if (this.utilService.isNullOrEmpty(commodityCodeRef)) {
      this.resetOrganizationCodeOptions(fund.id);
    } else {
      this.loadOrganizationCodes(fund);
    }
  }

  private clearFundsState() {
    this.fundsToEdit = [];
    this.fiscalYearOptions = [];
    this.projectCenterOptions = [];
    this.projectCenterSelectedOption = [];
    this.expenseCenterOptions = [];
    this.expenseCenterSelectedOption = [];
    this.allCommodityCodeRefOptions = [];
    this.commodityCodeOptions = [];
    this.commodityCodeSelectedOption = [];
    this.organizationCodeOptions = [];
    this.organizationCodeSelectedOption = [];
  }

  public addFund() {
    const fund: RequirementRPProjectFund = {
      ...new RealPropertyProjectFund(),
      id: uuid(),
      isNew: true,
      isMarkedForDelete: false,
      hasProgrammedFunds: false,
      projectStatus: FundingStatus.ACTIVE,
      expenseStatus: FundingStatus.ACTIVE,
      projectDisplayText: '',
      expenseDisplayText: '',
      isEditable: true
    };
    fund.funding = new RealPropertyFunding();
    fund.funding.projectFundingNodeRef = new FundingNodeRef();
    fund.funding.expenseFundingNodeRef = new FundingNodeRef();
    fund.funding.commodityCodeRef = new CommodityCodeRef();
    fund.organizationCodeRef = new OrganizationCodeRef();
    this.fundsToEdit.splice(0, 0, fund);

    if ((this.contractTypeOptions?.length || 0) === 0) {
      this.loadContractTypes();
    }
  }

  public removeFund(index: number) {
    this.fundsToEdit.splice(index, 1);
  }
}
