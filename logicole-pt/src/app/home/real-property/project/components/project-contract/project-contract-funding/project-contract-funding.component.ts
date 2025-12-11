import {
  AfterViewInit,
  Component,
  EventEmitter,
  Input, OnChanges, OnDestroy,
  OnInit,
  Output,
  QueryList,
  SimpleChanges,
  ViewChild,
  ViewChildren
} from '@angular/core';
import {NgForm} from '@angular/forms';
import {PopoverDirective} from 'ngx-bootstrap/popover';
import {Observable, Subject, Subscription} from 'rxjs';
import {RealPropertyProjectFund} from '../../../../models/real-property-project-fund.model';
import {RealPropertyLookupApiService} from '../../../../services/real-property-lookup-api.service';
import {ProjectLookupService} from '../../../../services/project-lookup.service';
import {PermissionService} from '../../../../../../services/permission.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {DmlesDatePipe} from '../../../../../../pipes/dmles-date.pipe';
import {ElementConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {v4 as uuid} from 'uuid';
import {CommodityCodeRef} from '../../../../../catalog/models/commodity-code-ref.model';
import {OrganizationCodeRef} from '../../../../models/organization-code-ref.model';
import {RealPropertyFunding} from '../../../../models/real-property-funding.model';
import {FundingNodeRef} from '../../../../../finance/models/funding-node-ref.model';
import {ProjectService} from '../../../../services/project.service';
import {StringArrayConcatPipe} from '../../../../../../pipes/string-array-concat.pipe';
import {ProjectContract} from '../../../models/project-contract.model';
import {Project} from '../../../models/project.model';
import {CurrencyPipe} from '@angular/common';
import {RealPropertyFundingNodeSummary} from '../../../../models/real-property-funding-node-summary.model';

type RequestedFundingCommodityCodeRef = CommodityCodeRef & { label: string };
type RequestedFundingOrganizationCodeRef = OrganizationCodeRef & { label: string };
type RequestedFundingNodeSummary = RealPropertyFundingNodeSummary & { label: string };

type RequestedRPProjectFund = RealPropertyProjectFund & {
  id: string,
  isNew: boolean,
  isMarkedForDelete: boolean
};

interface RequestedProjectFundingNodes {
  fundingNodeSummaries: RequestedFundingNodeSummary[];
  fiscalYear: string;
  contractType: string;
}

interface RequestedExpenseFundingNodes {
  fundingNodeSummaries: RequestedFundingNodeSummary[];
  projectFundingNodeId: string;
  contractType: string;
}

interface RequestedFundingCommodityCodes {
  commodityCodeRefs: RequestedFundingCommodityCodeRef[];
  fiscalYear: string;
  contractType: string;
  projectFundingNodeId: string;
  expenseFundingNodeId: string;
}

interface RequestedFundingOrganizationCodes {
  organizationCodeRefs: RequestedFundingOrganizationCodeRef[];
  fiscalYear: string;
  contractType: string;
  projectFundingNodeId: string;
  expenseFundingNodeId: string;
  commodityCodeId: string;
}

@Component({
  selector: 'lc-project-contract-funding',
  templateUrl: './project-contract-funding.component.html'
})
export class ProjectContractFundingComponent implements OnInit, OnDestroy, AfterViewInit, OnChanges {

  @Input() public project: Project;
  @Input() public contract: ProjectContract;
  @Input() public isEditable: boolean = true;
  @Output() public fundsSaved: EventEmitter<RealPropertyProjectFund[]> = new EventEmitter<RealPropertyProjectFund[]>();

  @ViewChild(NgForm) public fundsForm: NgForm;

  @ViewChildren(PopoverDirective) public popovers: QueryList<PopoverDirective>;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public loadingFunds: boolean = false;
  public funds: RealPropertyProjectFund[] = [];
  public totalAwardAmount: number = 0;
  public contractFundsCollapsed: boolean = false;
  public editingFunds: boolean = false;

  private popoverSubscriptions: Subscription[] = [];

  public fiscalYearOptions: string[] = [];

  public contractTypeOptions: string[] = [];

  public projectCenterOptions: { [key: string]: RequestedProjectFundingNodes[] }[] = [];
  public projectCenterSelectedOption: { [key: string]: RequestedFundingNodeSummary }[] = [];

  public expenseCenterOptions: { [key: string]: RequestedExpenseFundingNodes[] }[] = [];
  public expenseCenterSelectedOption: { [key: string]: RequestedFundingNodeSummary }[] = [];

  public commodityCodeOptions: { [key: string]: RequestedFundingCommodityCodes[] }[] = [];
  public commodityCodeSelectedOption: { [key: string]: RequestedFundingCommodityCodeRef }[] = [];

  public organizationCodeOptions: { [key: string]: RequestedFundingOrganizationCodes[] }[] = [];
  public organizationCodeSelectedOption: { [key: string]: RequestedFundingOrganizationCodeRef }[] = [];

  public fundsToEdit: RequestedRPProjectFund[] = [];

  public hasAwardedFundingUpdatePermission: boolean = false;

  constructor(public projectService: ProjectService,
              private realPropertyLookupService: RealPropertyLookupApiService,
              private projectLookupService: ProjectLookupService,
              private permissionService: PermissionService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              private datePipe: DmlesDatePipe,
              private currencyPipe: CurrencyPipe,
              private stringArrayConcatPipe: StringArrayConcatPipe) {
  }

  public ngOnInit(): void {
    if (this.contract.contractType === 'Design') {
      this.hasAwardedFundingUpdatePermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_DESIGN_AWARD_FUNDING_UPDATE);
    } else if (this.contract.contractType === 'Construction') {
      this.hasAwardedFundingUpdatePermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_CONSTRUCTION_AWARD_FUNDING_UPDATE);
    }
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
    if (changes?.contract && !changes.contract.firstChange) {
      this.initData();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditing(value: boolean) {
    this.editingFunds = value;
    this.projectService.editingChanged$.next(value);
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
    this.totalAwardAmount = 0;
    this.funds = (this.contract?.awardFundList || []).map(fund => {
      this.totalAwardAmount += (fund.amount || 0);
      return new RealPropertyProjectFund(fund)
    });
  }

  private loadFiscalYears(projectId: string, contactType: string) {
    this.fiscalYearOptions = [];
    this.projectService.getFiscalYearsFromProgrammedFunds(projectId, contactType)
      .pipe(takeUntil(this.destroy$))
      .subscribe(fiscalYears => {
        this.fiscalYearOptions = fiscalYears.sort();
        this.fundsToEdit.forEach(request => {
          this.loadProjectCenters(request);
        });
      });
  }

  private loadProjectCenters(request: RequestedRPProjectFund) {
    if (request?.fiscalYear) {
        this.projectService.getProjectCentersFromProgrammedFunds(this.project.id, request.fiscalYear, this.contract.contractType)
          .pipe(takeUntil(this.destroy$))
          .subscribe(fundingNodes => {
            this.setProjectCenterOptions(fundingNodes, request);
          });
    } else {
      this.resetProjectCenterOptions(request.id);
    }
  }

  private setProjectCenterOptions(fundingNodes: RealPropertyFundingNodeSummary[], request: RequestedRPProjectFund) {
    this.projectCenterOptions[request.id] = {};
    this.projectCenterOptions[request.id].fundingNodeSummaries = fundingNodes
      .map(fundingNode => ({
        ...new RealPropertyFundingNodeSummary(fundingNode),
        label: this.stringArrayConcatPipe.transform([fundingNode.name, fundingNode.description], ' - ')
      }))
      .sort((a, b) => {
        return a.label.localeCompare(b.label);
      });
    this.projectCenterOptions[request.id].fiscalYear = request.fiscalYear;
    this.setSelectedProjectCenter(request);
  }

  private resetProjectCenterOptions(requestId: string) {
    this.projectCenterOptions[requestId] = {};
    this.projectCenterOptions[requestId].fundingNodeSummaries = [];
    this.projectCenterOptions[requestId].fiscalYear = '';
    this.projectCenterSelectedOption[requestId] = null;
    this.resetExpenseCenterOptions(requestId);
  }

  private getSelectedProjectCenterId(request: RequestedRPProjectFund): string {
    let selectedId: string;
    selectedId = this.projectCenterSelectedOption[request.id]?.id;
    if (!selectedId) {
      selectedId = request?.funding?.projectFundingNodeRef?.id;
    }
    return selectedId;
  }

  private setSelectedProjectCenter(request: RequestedRPProjectFund) {
    const selectedId = this.getSelectedProjectCenterId(request);
    if (selectedId) {
      const selectedFundingNode = this.projectCenterOptions[request.id].fundingNodeSummaries.find(fundingNode => fundingNode.id === selectedId);
      if (selectedFundingNode) {
        this.projectCenterSelectedOption[request.id] = selectedFundingNode;
      } else {
        this.projectCenterSelectedOption[request.id] = null;
      }
    } else {
      this.projectCenterSelectedOption[request.id] = null;
    }

    this.loadExpenseCenters(request);
  }

  private loadExpenseCenters(request: RequestedRPProjectFund) {
    const projectCenterId = this.projectCenterSelectedOption[request.id]?.id;
    if (projectCenterId) {
        this.projectService.getExpenseCentersFromProgrammedFunds(this.project.id, request.fiscalYear, projectCenterId, this.contract.contractType)
          .pipe(takeUntil(this.destroy$))
          .subscribe(fundingNodes => {
            fundingNodes = this.utilService.sortByName(fundingNodes, 'name');
            this.setExpenseCenterOptions(fundingNodes, request);
          });
    } else {
      this.resetExpenseCenterOptions(request.id);
    }
  }

  private setExpenseCenterOptions(fundingNodes: RealPropertyFundingNodeSummary[], request: RequestedRPProjectFund) {
    this.expenseCenterOptions[request.id] = {};
    this.expenseCenterOptions[request.id].fundingNodeSummaries = fundingNodes
      .map(fundingNode => ({
        ...new RealPropertyFundingNodeSummary(fundingNode),
        label: this.stringArrayConcatPipe.transform([fundingNode.name, fundingNode.description], ' - ')
      }))
      .sort((a, b) => {
        return a.label.localeCompare(b.label);
      });
    this.expenseCenterOptions[request.id].projectFundingNodeId = request.funding?.projectFundingNodeRef?.id;
    this.setSelectedExpenseCenter(request);
  }

  private resetExpenseCenterOptions(requestId: string) {
    this.expenseCenterOptions[requestId] = {};
    this.expenseCenterOptions[requestId].fundingNodeSummaries = [];
    this.expenseCenterOptions[requestId].projectFundingNodeId = '';
    this.expenseCenterSelectedOption[requestId] = null;
  }

  private getSelectedExpenseCenterId(request: RequestedRPProjectFund): string {
    let selectedId: string;
    selectedId = this.expenseCenterSelectedOption[request.id]?.id;
    if (!selectedId) {
      selectedId = request.funding?.expenseFundingNodeRef?.id;
    }
    return selectedId;
  }

  private setSelectedExpenseCenter(fund: RequestedRPProjectFund) {
    const selectedFundingNode = this.expenseCenterOptions[fund.id].fundingNodeSummaries.find(fundingNode => fundingNode.id === this.getSelectedExpenseCenterId(fund));
    if (selectedFundingNode) {
      this.expenseCenterSelectedOption[fund.id] = selectedFundingNode;
    } else {
      this.expenseCenterSelectedOption[fund.id] = null;
    }
    this.loadCommodityCodes(fund);
  }

  private loadCommodityCodes(request: RequestedRPProjectFund) {
    const projectCenterId = this.getSelectedProjectCenterId(request);
    const expenseCenterId = this.getSelectedExpenseCenterId(request);

    const existingCommodityCodeRefKey = Object.keys(this.commodityCodeOptions)
      .find(key =>
        this.commodityCodeOptions[key].fiscalYear === request.fiscalYear
        && this.commodityCodeOptions[key].projectFundingNodeId === projectCenterId
        && this.commodityCodeOptions[key].expenseFundingNodeId === expenseCenterId
      );


    if (existingCommodityCodeRefKey) {
      this.setCommodityCodeRefOptions(this.commodityCodeOptions[existingCommodityCodeRefKey].commodityCodeRefs, request);
    } else {
      this.projectService.getCommodityCodesFromProgrammedFunds(this.project.id, request.fiscalYear, projectCenterId, expenseCenterId, this.contract.contractType)
        .pipe(takeUntil(this.destroy$))
        .subscribe(commodityCodes => {
          this.setCommodityCodeRefOptions(commodityCodes, request);
        });
    }
  }

  private setCommodityCodeRefOptions(commodityCodeRefs: CommodityCodeRef[], fund: RequestedRPProjectFund) {
    this.commodityCodeOptions[fund.id] = {};
    this.commodityCodeOptions[fund.id].commodityCodeRefs = commodityCodeRefs
      .map(commodityCodeRef => ({
        ...new CommodityCodeRef(commodityCodeRef),
        label: this.stringArrayConcatPipe.transform([commodityCodeRef.code, commodityCodeRef.name], ' - ')
      }))
      .sort((a, b) => {
        return a.label.localeCompare(b.label);
      });
    this.commodityCodeOptions[fund.id].fiscalYear = fund.fiscalYear;
    this.commodityCodeOptions[fund.id].projectFundingNodeId = fund.funding?.projectFundingNodeRef?.id;
    this.commodityCodeOptions[fund.id].expenseFundingNodeId = fund.funding?.expenseFundingNodeRef?.id;
    this.setSelectedCommodityCode(fund);
  }

  private getSelectedCommodityCodeId(fund: RequestedRPProjectFund): string {
    let selectedId: string;
    selectedId = this.commodityCodeSelectedOption[fund.id]?.id;
    if (!selectedId) {
      selectedId = fund.funding?.commodityCodeRef?.id;
    }
    return selectedId;
  }

  private setSelectedCommodityCode(fund: RequestedRPProjectFund) {
    const selectedCode = this.commodityCodeOptions[fund.id].commodityCodeRefs.find(code => code.id === this.getSelectedCommodityCodeId(fund));
    if (selectedCode) {
      this.commodityCodeSelectedOption[fund.id] = selectedCode;
      this.loadOrganizationCodes(fund);
    } else {
      this.commodityCodeSelectedOption[fund.id] = null;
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

  public commodityCodeChanged(commodityCodeRef: RequestedFundingCommodityCodes, fund: RequestedRPProjectFund) {
    if (this.utilService.isNullOrEmpty(commodityCodeRef)) {
      this.resetOrganizationCodeOptions(fund.id);
    } else {
      this.loadOrganizationCodes(fund);
    }
  }

  private loadOrganizationCodes(fund: RequestedRPProjectFund) {
    let getOrganizations: Observable<OrganizationCodeRef[]>;
    const projectCenterId = this.getSelectedProjectCenterId(fund);
    const expenseCenterId = this.getSelectedExpenseCenterId(fund);
    const commodityCodeId = this.getSelectedCommodityCodeId(fund);
    getOrganizations = this.projectService.getOrganizationCodesFromProgrammedFunds(this.project.id,
          fund.fiscalYear, projectCenterId, expenseCenterId, commodityCodeId, this.contract.contractType);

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

  private setOrganizationOptions(organizationCodeRefs: OrganizationCodeRef[], fund: RequestedRPProjectFund) {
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
    this.organizationCodeSelectedOption[fund.id] = fund.organizationCodeRef.id;
    this.setSelectedOrganizationCode(fund);
  }

  private setSelectedOrganizationCode(fund: RequestedRPProjectFund) {
    const selectedCode = this.organizationCodeOptions[fund.id].organizationCodeRefs.find(code => code.id === this.getSelectedOrganizationCodeId(fund));
    if (selectedCode) {
      this.organizationCodeSelectedOption[fund.id] = selectedCode;
    } else {
      this.organizationCodeSelectedOption[fund.id] = null;
    }
  }
  private getSelectedOrganizationCodeId(fund: RequestedRPProjectFund): string {
    let selectedId: string;
    selectedId = this.organizationCodeSelectedOption[fund.id]?.id;
    if (!selectedId) {
      selectedId = fund.organizationCodeRef?.id;
    }
    return selectedId;
  }
  private loadContractTypes() {
    this.projectLookupService.getProjectContractTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe(contractTypes => {
        this.contractTypeOptions = contractTypes.sort();
      });
  }

  public editFundsAwarded() {
    this.setEditing(true);
    if (this.contract.awardFundList) {
      this.fundsToEdit = this.contract.awardFundList.map(request => ({
        ...new RealPropertyProjectFund(request),
        id: uuid(),
        isNew: false,
        isMarkedForDelete: false
      }));
    }
    this.loadFiscalYears(this.project.id, this.contract.contractType);

    if (this.fundsToEdit.length === 0) {
      this.addFundAwarded();
    }
  }

  public cancelEditFundsAwarded() {
    this.setEditing(false);
    this.fundsToEdit = [];
  }

  public saveFundsAwarded() {
    if (this.fundsForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.fundsForm));
    } else {
      const fundsToSave: RealPropertyProjectFund[] = this.fundsToEdit
        .filter(fund => fund.isMarkedForDelete === false)
        .map(fund => {
          fund.funding.projectFundingNodeRef.id = this.projectCenterSelectedOption[fund.id]?.id;
          fund.funding.expenseFundingNodeRef.id = this.expenseCenterSelectedOption[fund.id]?.id;
          fund.funding.commodityCodeRef.id = this.commodityCodeSelectedOption[fund.id]?.id;
          fund.organizationCodeRef = this.organizationCodeOptions[fund.id].organizationCodeRefs.find(org => org.id === this.organizationCodeSelectedOption[fund.id]?.id);
          fund.contractType = this.contract.contractType;
          fund.amount = fund.amount || 0;
          return new RealPropertyProjectFund(fund);
        });

      if (this.validateNoDuplicates(fundsToSave)) {
        this.fundsSaved.emit(fundsToSave);
        this.setEditing(false);
      } else {
        this.notificationService.errorMsg('FY + Project + Expense + CommClass/EOR must be unique.');
      }
    }
  }

  private validateNoDuplicates(funds: RealPropertyProjectFund[]): boolean {
    let returnVal: boolean = true;

    if (funds && funds.length > 1) {
      for (let i = 0; returnVal && i < funds.sort((a, b) =>
        a.fiscalYear.localeCompare(b.fiscalYear)
        || a.funding?.projectFundingNodeRef?.id?.localeCompare(b.funding?.projectFundingNodeRef?.id)
        || a.funding?.expenseFundingNodeRef?.id?.localeCompare(b.funding?.expenseFundingNodeRef?.id)
        || a.funding?.commodityCodeRef?.id?.localeCompare(b.funding?.commodityCodeRef?.id)
      ).length; i++) {
        if (i > 0) {
          if (funds[i].fiscalYear === funds[i - 1].fiscalYear
            && funds[i].funding?.projectFundingNodeRef?.id === funds[i - 1].funding?.projectFundingNodeRef?.id
            && funds[i].funding?.expenseFundingNodeRef?.id === funds[i - 1].funding?.expenseFundingNodeRef?.id
            && funds[i].funding?.commodityCodeRef?.id === funds[i - 1].funding?.commodityCodeRef?.id
          ) {
            returnVal = false;
          }
        }
      }
      return returnVal;
    } else {
      return returnVal;
    }
  }

  public projectCenterChanged(fundingNodeSummary: RequestedFundingNodeSummary, fund: RequestedRPProjectFund) {
    if (this.utilService.isNullOrEmpty(fundingNodeSummary)) {
      this.resetOrganizationCodeOptions(fund.id);
      this.resetCommodityCodeOptions(fund.id);
      this.resetExpenseCenterOptions(fund.id);
    } else {
      this.loadExpenseCenters(fund);
    }
  }

  public expenseCenterChanged(fundingNodeSummary: RequestedFundingNodeSummary, fund: RequestedRPProjectFund) {
    if (this.utilService.isNullOrEmpty(fundingNodeSummary)) {
      this.resetOrganizationCodeOptions(fund.id);
      this.resetCommodityCodeOptions(fund.id);
    } else {
      this.loadCommodityCodes(fund);
    }
  }

  public fiscalYearChanged(fiscalYear: string, fund: RequestedRPProjectFund) {
    if (this.utilService.isNullOrEmpty(fiscalYear)) {
      this.resetOrganizationCodeOptions(fund.id);
      this.resetCommodityCodeOptions(fund.id);
      this.resetExpenseCenterOptions(fund.id);
      this.resetProjectCenterOptions(fund.id);
    } else {
      this.loadProjectCenters(fund);
    }
  }

  public addFundAwarded() {
    const fund: RequestedRPProjectFund = {
      ...new RealPropertyProjectFund(),
      id: uuid(),
      isNew: true,
      isMarkedForDelete: false
    };
    fund.funding = new RealPropertyFunding();
    fund.funding.projectFundingNodeRef = new FundingNodeRef();
    fund.funding.expenseFundingNodeRef = new FundingNodeRef();
    fund.funding.commodityCodeRef = new CommodityCodeRef();
    fund.organizationCodeRef = new OrganizationCodeRef();
    this.fundsToEdit.splice(0, 0, fund);
  }

  public removeAwardedFund(index: number) {
    this.fundsToEdit.splice(index, 1);
  }
}

