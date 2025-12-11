import {AfterViewInit, Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../services/util.service';
import {Assemblage} from '../../models/assemblage.model';
import {NgForm} from '@angular/forms';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {AuthoritativeAssemblage} from '../../models/authoritative-assemblage.model';
import {AssemblageService} from '../../services/assemblage.service';
import {AssemblageApiService} from '../../services/assemblage-api.service';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {TextValue} from '../../../../models/text-value.model';
import {AssemblageLookupApiService} from '../../services/assemblage-lookup-api.service';
import {OperationalStatus} from '../../models/operational-status.model';
import {Scope} from '../../models/scope.model';
import {EquipmentReportingCodeRef} from '../../models/equipment-reporting-code-ref.model';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {SearchCriterion} from '../../../../models/search-criterion.model';
import {Managed} from '../../models/managed.model';
import {BuyerRef} from '../../../order/models/buyer-ref.model';
import {AssociatedOrganizationRef} from '../../models/associated-organization-ref.model';
import {ElementAssemblageConstants} from '../../constants/element-assemblage.constants';
import {RouteAssemblageConstants} from '../../constants/route-assemblage.constants';
import {AuthoritativeAssemblageStagingService} from '../../services/authoritative-assemblage-staging.service';
import {FundingNodeRef} from '../../../finance/models/funding-node-ref.model';
import {AssemblageFinanceData} from '../../models/assemblage-finance-data.model';
import {PermissionService} from '../../../../services/permission.service';

@Component({
  selector: 'lc-assemblage-header',
  templateUrl: './assemblage-header.component.html'
})
export class AssemblageHeaderComponent implements AfterViewInit, OnInit, OnDestroy {

  @ViewChild('assemblageHeaderForm') public assemblageHeaderForm: NgForm;

  @Input() public assemblage: Assemblage;
  @Input() public isNew: boolean = false;

  public allowEdit: boolean = false;
  public isEditing: boolean = false;
  public isStandard: boolean = false;
  public reportToJmar: boolean = true;
  public searchOptionsCollapsed: boolean = false;
  public areResultsLoading: boolean = false;
  public displayStandardAssemblageSelectionTable: boolean = false;
  public loadingOperationalStatus: boolean = false;
  public loadingEquipmentReportingCode: boolean = false;
  public loadingCustomer: boolean = false;
  public loadingScope: boolean = false;
  public loadingExpenseCenter: boolean = false;
  public loadingManaged: boolean = false;
  public nonStandardAssemblageSearchButtonClicked: boolean = false;
  public areNonStandardAssemblageResultsLoading: boolean = false;
  public nonStandardAssemblageCollapsed: boolean = false;
  public isAllSelected: boolean;
  public isDuping: boolean = false;
  public loadingAssociatedOrganization: boolean = false;

  public numberRequired: number = 1;

  public selectedExpenseCenter: string;
  public editElement: string = ElementAssemblageConstants.ASSEMBLAGE_EDIT;
  public nonStandardAssemblageSearchInput: string = '';
  public allowanceStandardManagerEmail: String;
  public allowanceStandardManagerPhone: String;

  public operationalStatusOptions: TextValue[] = [];
  public scopeOptions: TextValue[] = [];
  public customerOptions: TextValue[] = [];
  public expenseCenterOptions: TextValue[] = [];
  public managedOptions: TextValue[] = [];
  public managedOptionsDisplayed: TextValue[] = [];

  public assemblageCopy: Assemblage = new Assemblage();

  public scope: Scope[];
  public customer: BuyerRef[];
  public expenseCenters: FundingNodeRef[] = [];
  public financeData: AssemblageFinanceData[];
  public operationalStatus: OperationalStatus[];
  public equipmentReportingCodeRef: EquipmentReportingCodeRef[];
  public managed: Managed[];
  public associatedOrganizationRef: AssociatedOrganizationRef[];

  public buildControlNumbers: Array<string> = new Array<string>('');
  public assemblageLocations: Array<string> = new Array<string>('');
  public collapsedDetailsFlag: Array<boolean> = [];
  public subAssemblages: Array<AuthoritativeAssemblage> = [];
  public allNonStandardAssemblageSearchSummaries: Array<Assemblage> = [];
  public displayNonStandardAssemblageSearchSummaries: Array<Assemblage> = [];

  public associatedOrganizationsLookupMap: Map<String, String> = new Map<String, String>();

  @ViewChild('assemblageSearchWrapper')
  public assemblageSearchWrapperComponent: LcDataWrapperComponent;
  public assemblageSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'assemblageSearchWrapper',
    title: 'Authoritative Assemblage Selection',
    showExport: false,
    showRefresh: false,
    dataFields: [
      {name: 'identifier', label: 'Identifier', filterable: true, sortable: true},
      {name: 'increment', label: 'Increment', filterable: true, sortable: true},
      {name: 'displayAssociatedOrganization', label: 'Associated Organization', filterable: true, sortable: true},
      {name: 'authoritativeAssemblageDescription', label: 'Authoritative Assemblage Description', filterable: true, sortable: true}
    ],
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 200
    }
  };
  public assemblageSearchPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  @ViewChild('subAssemblageSearchWrapper')
  public subAssemblageSearchWrapperComponent: LcDataWrapperComponent;
  public subAssemblageSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'subAssemblageSearchWrapper',
    showExport: false,
    showRefresh: false,
    showHeading: false,
    dataFields: [
      {name: 'subAssemblage', label: 'Sub Assemblages', filterable: false, sortable: false}
    ],
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 200
    }
  };
  public subAssemblageSearchPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  @ViewChild('nonStandardAssemblageSearchWrapper')
  public nonStandardAssemblageSearchWrapperComponent: LcDataWrapperComponent;
  public nonStandardAssemblageSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'nonStandardAssemblageSearchWrapper',
    title: 'Non-Standard Assemblage Selection',
    dataFields: [
      {name: 'assemblage', label: 'Assemblage', filterable: true, sortable: true},
      {name: 'description', label: 'Description', filterable: true, sortable: true},
      {name: 'displayAssociatedOrganization', label: 'Associated Organization', filterable: true, sortable: true},
    ],
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 200
    }
  };
  public nonStandardAssemblageSearchPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public assemblageService: AssemblageService,
              private assemblageApiService: AssemblageApiService,
              private assemblageLookupApiService: AssemblageLookupApiService,
              public utilService: UtilService,
              public searchUtilityService: SearchUtilityService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              public authoritativeAssemblageStagingService: AuthoritativeAssemblageStagingService) {
  }

  public ngOnInit() {
    this.isEditing = false;
    this.isDuping = false;
    this.allowEdit = this.permissionService.checkElements(this.editElement);

    if (this.isNew) {
      this.loadDropDowns();
      this.isStandard = true;
      if (this.assemblage.identifier.length === 0) {
        this.displayStandardAssemblageSelectionTable = true;
        this.setStandardNotStandardAssemblage();
      } else {
        this.setSubAssemblageData();
      }
    } else {
      this.loadAssemblage();
    }
  }

  private loadDropDowns() {
    this.loadEquipmentReportingCodeData();
    this.loadOperationalStatusData();
    this.loadScopeData();
    this.loadManagedData();
    this.loadAssociatedOrganizationData();
    this.authoritativeAssemblageStagingService.loadPilotUnits();
  }

  public setStandardNotStandardAssemblage() {
    this.setAssemblage(new Assemblage);
    this.displayStandardAssemblageSelectionTable = this.isStandard;
    this.nonStandardAssemblageSearchButtonClicked = false;
    this.assemblage.type = this.isStandard ? 'Standard' : 'Non-Standard';
    if (this.isStandard) {
      this.getHeaderSearchResultsAndAggregations();
    } else {
      this.assemblageApiService.getCurrentUserOrgMilServiceId()
        .pipe(takeUntil(this.destroy$))
        .subscribe(milServiceId => {
          this.assemblageLookupApiService.getAssociatedOrganizationRefByCode(milServiceId)
            .pipe(takeUntil(this.destroy$))
            .subscribe((associatedOrganizationRef: AssociatedOrganizationRef) => {
              if (null != associatedOrganizationRef) {
                this.assemblage.associatedOrganizationRef.id = associatedOrganizationRef.id;
                this.assemblage.associatedOrganizationRef.code = associatedOrganizationRef.code;
                this.assemblage.associatedOrganizationRef.name = associatedOrganizationRef.name;
                this.assemblage.associatedOrganizationRef = this.mapAssociatedOrganizationDisplayText(this.assemblage.associatedOrganizationRef);
              }
            });
        });
    }
    this.reportToJmar = this.isStandard;
    this.assemblage.operationalStatus = 'Mobility';
    this.assemblage.scope = 'LOG';
    this.assemblage.managed = 'LOG';

    this.setScopeValues(this.assemblage.scope);
    this.subAssemblages.length = 0;
    this.buildControlNumbers = new Array<string>('');
    this.assemblageLocations = new Array<string>('');
    this.numberRequired = 1;
  }

  public setScopeValues(code: string): void {
    this.assemblage.customer = null;
    this.customerOptions = null;
    this.clearExpenseCenters();

    if (code === 'Customer') {
      this.managedOptionsDisplayed = this.managedOptions;
    } else {
      this.managedOptionsDisplayed = new Array(this.managedOptions[1]);
    }

    this.loadCustomerData();
  }

  public setFundValues(buyerId: string, assemblage: Assemblage): void {
    this.clearExpenseCenters();

    const selectedCustomer = this.customer.find(t => t.currentNodeRef.id === buyerId);
    this.assemblage.customerNodeRef = selectedCustomer.currentNodeRef;
    this.loadFundData(assemblage, buyerId);
  }

  public setFundValuesOnSelect(fundId: string): void {
    const selectedAuthorization = this.expenseCenters.find(t => t.id === fundId);
    this.assemblage.expenseCenter = selectedAuthorization;
    if (this.assemblage.scope === 'LOG') {
      for (let i = 0; i < this.financeData.length; i++) {
        if (this.financeData[i].direct.id === selectedAuthorization.id) {
          this.assemblage.financeData = this.financeData[i];
        }
      }
    } else if (this.assemblage.scope === 'Customer') {
      for (let i = 0; i < this.financeData.length; i++) {
        if (this.financeData[i].expenseCenters[0].id === selectedAuthorization.id) {
          this.assemblage.financeData = this.financeData[i];
        }
      }
    }
  }

  public ngAfterViewInit(): void {

  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onNext() {
    const selectedSubAssemblages = [];

    if (this.subAssemblages) {
      for (let i = 0; i < this.subAssemblages.length; i++) {
        if (this.subAssemblages[i].selected) {
          selectedSubAssemblages.push(this.subAssemblages[i]);
        }
      }
    }

    if (selectedSubAssemblages.length === 0) {
      this.notificationService.errorMsg('Please select at least one Assemblage.');
    } else {
      this.subAssemblages = selectedSubAssemblages;

      this.assemblage.identifier = this.subAssemblages[0].identifier;
      this.assemblage.increment = this.subAssemblages[0].increment;
      this.assemblage.description = this.subAssemblages[0].description;
      this.assemblage.stockNumber = this.subAssemblages[0].stockNumber;
      this.assemblage.subAssemblage = this.subAssemblages[0].subAssemblage;
      this.assemblage.publishedDate = this.subAssemblages[0].publishedDate;
      this.assemblage.updateDate = this.subAssemblages[0].updateDate;
      this.assemblage.allowanceStandardManager = this.subAssemblages[0].allowanceStandardManager;
      this.assemblage.unitTypeCode = this.subAssemblages[0].unitTypeCode;
      this.assemblage.pilotUnitOrganizationRef = this.subAssemblages[0].pilotUnitOrganizationRef;
      if (!this.utilService.isNullOrEmpty(this.assemblage.pilotUnitOrganizationRef)) {
        this.assemblage.pilotUnitOrganizationRef = this.authoritativeAssemblageStagingService.mapPilotUnitDisplayText(this.assemblage.pilotUnitOrganizationRef);
      }
      this.assemblage.levelOfCare = this.subAssemblages[0].levelOfCare;
      this.assemblage.manpowerAndEquipmentForcePackaging = this.subAssemblages[0].manpowerAndEquipmentForcePackaging;

      this.assemblageLookupApiService.getAssociatedOrganizationRefByCode(this.subAssemblages[0].associatedOrganization)
        .pipe(takeUntil(this.destroy$))
        .subscribe((associatedOrganizationRef: AssociatedOrganizationRef) => {
          if (associatedOrganizationRef) {
            this.assemblage.associatedOrganizationRef.id = associatedOrganizationRef.id;
            this.assemblage.associatedOrganizationRef.code = associatedOrganizationRef.code;
            this.assemblage.associatedOrganizationRef.name = associatedOrganizationRef.name;
            this.assemblage.associatedOrganizationRef = this.mapAssociatedOrganizationDisplayText(this.assemblage.associatedOrganizationRef);
          }
        });
      this.assemblageLookupApiService.getAllowanceStandardManagerInformation(this.assemblage.allowanceStandardManager)
        .pipe(takeUntil(this.destroy$))
        .subscribe((info) => {
          this.allowanceStandardManagerEmail = info[0];
          this.allowanceStandardManagerPhone = info[1];
      });

      this.displayStandardAssemblageSelectionTable = false;
    }
  }

  public getHeaderSearchResultsAndAggregations(): void {
    this.areResultsLoading = true;
    this.assemblageService.allAuthoritativeAssemblageSearchSummaries = [];
    if (this.associatedOrganizationsLookupMap.size === 0) {
      this.assemblageLookupApiService.getAssociatedOrganizationRefs()
        .pipe(
          finalize(() => { this.areResultsLoading = false; }),
          takeUntil(this.destroy$))
        .subscribe(orgs => {
          this.associatedOrganizationsLookupMap = new Map(this.utilService.sortByName(orgs, 'code')
            .map(m => [m.code, m.code + ' - ' + m.name]));
          this.assemblageApiService.getSearchResultsAndAggregationsForAssemblageCreate()
            .subscribe(response => { this.processSearchResponse(response); });
        });
    } else {
      this.assemblageApiService.getSearchResultsAndAggregationsForAssemblageCreate()
        .pipe(
          finalize(() => {this.areResultsLoading = false; }),
          takeUntil(this.destroy$))
        .subscribe(response => { this.processSearchResponse(response); });
    }
  }

  private processSearchResponse(response) {
    const authoritativeAssemblages = response.results;
    for (let i = 0; i < authoritativeAssemblages.length; i++) {
      authoritativeAssemblages[i].displayAssociatedOrganization = this.associatedOrganizationsLookupMap.get(authoritativeAssemblages[i].associatedOrganization);
      this.assemblageService.allAuthoritativeAssemblageSearchSummaries[i] = new AuthoritativeAssemblage(authoritativeAssemblages[i]);
    }
    this.assemblageSearchWrapperComponent.populateDataList(this.assemblageService.allAuthoritativeAssemblageSearchSummaries);
    this.setCollapsedFlags(true);
    this.areResultsLoading = false;
  }

  public assemblageSearchAllDataUpdated(data: any): void {
    this.assemblageService.allAuthoritativeAssemblageSearchSummaries = data.length ? data : [];
    this.setCollapsedFlags(true);
  }

  public assemblageSearchDataDisplayUpdated(data: any): void {
    this.assemblageService.displayedAssemblageSearchSummaries = data.length ? data : [];
    this.setCollapsedFlags(true);
  }

  public trackActiveSectionSummary(index: number, assemblage: AuthoritativeAssemblage) {
    return assemblage.id;
  }

  public trackActiveSubSectionSummary(index: number, assemblage: AuthoritativeAssemblage) {
    return assemblage.id;
  }

  public loadOperationalStatusData() {
    this.assemblageLookupApiService.getOperationalStatuses()
      .pipe(tap(() => this.loadingOperationalStatus = false),
            takeUntil(this.destroy$))
      .subscribe((operationalStatus: Array<OperationalStatus>) => {
        if (operationalStatus) {
          this.operationalStatus = this.utilService.sortByName(operationalStatus, 'code');
          this.operationalStatusOptions = this.operationalStatus.map(type => {
            return {
              text: type.code,
              value: type.code
            };
          });
        }
      });
  }

  public loadEquipmentReportingCodeData() {
    this.loadingEquipmentReportingCode = true;
    this.assemblageLookupApiService.getEquipmentReportingCodes()
      .pipe(tap(() => this.loadingEquipmentReportingCode = false),
            takeUntil(this.destroy$))
      .subscribe(refs => {
        this.equipmentReportingCodeRef = this.utilService.sortByName(refs, 'code')
          .map(ref => this.mapEquipmentReportingCodeDisplayText(ref));
      });
  }

  private mapEquipmentReportingCodeDisplayText(ref: EquipmentReportingCodeRef) {
    return {
      ...ref,
      displayText: `${ref.code} - ${ref.text}`
    };
  }

  public loadAssociatedOrganizationData() {
    this.loadingAssociatedOrganization = true;
    this.assemblageLookupApiService.getAssociatedOrganizationRefs()
      .pipe(tap(() => this.loadingAssociatedOrganization = false),
            takeUntil(this.destroy$))
      .subscribe(orgs => {
        this.associatedOrganizationRef = this.utilService.sortByName(orgs, 'code')
          .map(org => this.mapAssociatedOrganizationDisplayText(org));
      });
  }

  private mapAssociatedOrganizationDisplayText(ref: AssociatedOrganizationRef) {
    return {
      ...ref,
      displayText: `${ref.code} - ${ref.name}`
    };
  }

  public loadScopeData() {
    this.assemblageLookupApiService.getScopes()
      .pipe(tap(() => this.loadingScope = false),
            takeUntil(this.destroy$))
      .subscribe((scope: Array<Scope>) => {
        if (scope) {
          this.scope = this.utilService.sortByName(scope, 'code');
          this.scopeOptions = this.scope.map(type => {
            return {
              text: type.code,
              value: type.code
            };
          });
        }
      });
  }

  public loadCustomerData() {
    this.loadingCustomer = true;
    this.assemblageApiService.getCustomersForCurrentUserSite(this.assemblage.scope)
      .pipe(tap(() => this.loadingCustomer = false),
            takeUntil(this.destroy$))
      .subscribe((buyer: Array<BuyerRef>) => {
        if (buyer) {
          this.customer = this.utilService.sortByName(buyer, 'name');
          this.customerOptions = this.customer.map(type => {
            return {
              text: type.currentNodeRef.name,
              value: type.currentNodeRef.id
            };
          });
        }
      });
  }

  public loadFundData(assemblage: Assemblage, buyerId: string) {
    this.loadingExpenseCenter = true;

    this.assemblageApiService.getAssemblageFinanceData(buyerId, assemblage.scope === 'LOG')
      .pipe(
        finalize(() => { this.loadingExpenseCenter = false; }),
        takeUntil(this.destroy$))
      .subscribe(financeData => {
        if (financeData) {
          if (this.assemblage.scope === 'LOG') {
            this.loadLogOwnedFundData(financeData);
          } else if (this.assemblage.scope === 'Customer') {
            this.loadCustomerOwnedFundData(financeData);
          }
        }
      }, () => {
        this.notificationService.errorMsg('An error occurred while retrieving funding information for the selected customer.');
        this.expenseCenters = null;
        this.loadingExpenseCenter = false;
      });
  }

  private loadLogOwnedFundData(logOwned: AssemblageFinanceData[]) {
    for (let i = 0; i < logOwned.length; i++) {
      this.expenseCenters.push(logOwned[i].direct);
    }
    this.financeData = logOwned;
    this.setExpenseCenterOptions();
  }

  private loadCustomerOwnedFundData(custOwned: AssemblageFinanceData[]) {
    for (let i = 0; i < custOwned.length; i++) {
      for (let j = 0; j < custOwned[i].expenseCenters.length; j++) {
        this.expenseCenters.push(custOwned[i].expenseCenters[j]);
      }
    }
    this.financeData = custOwned;
    this.setExpenseCenterOptions();
  }

  private setExpenseCenterOptions() {
    this.expenseCenterOptions = this.expenseCenters.map(fundingNodeRef => {
      return {
        text: fundingNodeRef.name,
        value: fundingNodeRef.id
      };
    });
  }

  public loadManagedData() {
    this.assemblageLookupApiService.getManaged()
      .pipe(tap(() => this.loadingManaged = false),
            takeUntil(this.destroy$))
      .subscribe((managed: Array<Managed>) => {
        if (managed) {
          this.managed = this.utilService.sortByName(managed, 'code');
          this.managedOptions = this.managed.map(type => {
            return {
              text: type.code,
              value: type.code
            };
          });
        }
        this.managedOptionsDisplayed = this.isEditing ? this.managedOptions : new Array(this.managedOptions[1]);
      });
  }

  private loadAssemblage(): void {
    this.assemblageService.getAssemblageById(this.assemblage.id)
      .pipe(
        takeUntil(this.destroy$)
      ).subscribe(assemblage => {

      this.assemblage = new Assemblage(assemblage);
      this.isStandard = this.assemblage.type === 'Standard';
      this.reportToJmar = this.assemblage.reportToJmar === 'Y';
      this.numberRequired = Number(this.assemblage.numberRequired);
      this.displayStandardAssemblageSelectionTable = false;

      this.assemblageApiService.getItemCountByAssemblageId(this.assemblage.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(count => {
          this.assemblage.itemCount = count;
        });
      this.assemblageApiService.getCriticalItemCountByAssemblageId(this.assemblage.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(criticalCount => {
          this.assemblage.criticalItemsCount = criticalCount;
        });
    });
  }

  public updateNumberRequired(): void {
    if (Number.isInteger(this.numberRequired) && this.numberRequired !== 0) {
      while (this.buildControlNumbers.length !== this.numberRequired) {
        if (this.buildControlNumbers.length < this.numberRequired) {
          this.buildControlNumbers.push('');
          this.assemblageLocations.push('');
        } else {
          this.buildControlNumbers.pop();
          this.assemblageLocations.pop();
        }
      }
    }
  }

  public trackBuildControlNumbers(index: number) {
    return index;
  }

  public onSelectAllSubAssemblageClick(authoritativeAssemblage: AuthoritativeAssemblage): void {
    for (let i = 0; i < this.subAssemblages.length; i++) {
      this.subAssemblages[i].selected = authoritativeAssemblage.selected;
    }
  }

  public onSubAssemblageClickChange(selected: boolean): void {
    if (!selected) {
      this.assemblageService.displayedAssemblageSearchSummaries[this.collapsedDetailsFlag.indexOf(false)].selected = false;
    } else {
      if (this.subAssemblages.every(s => s.selected)) {
        this.assemblageService.displayedAssemblageSearchSummaries[this.collapsedDetailsFlag.indexOf(false)].selected = true;
      }
    }
  }

  public toggleCollapse(i) {
    this.subAssemblages = [];
    this.assemblageService.displayedAssemblageSearchSummaries[i].selected = false;

    if (!this.collapsedDetailsFlag[i]) {
      this.collapsedDetailsFlag[i] = true;
    } else {
      this.setCollapsedFlags(true);

      this.assemblageApiService.getAuthoritativeAssemblageByIdentifierAndIncrement(
        this.assemblageService.displayedAssemblageSearchSummaries[i].identifier, this.assemblageService.displayedAssemblageSearchSummaries[i].increment)
        .pipe(
          finalize(() => {
            this.areResultsLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(response => {
            this.subAssemblages = response;
            this.collapsedDetailsFlag[i] = !this.collapsedDetailsFlag[i];
            this.assemblageService.displayedAssemblageSearchSummaries[i].selected = true;
            this.onSelectAllSubAssemblageClick(this.assemblageService.displayedAssemblageSearchSummaries[i]);
          }
        );
    }

  }

  public setCollapsedFlags(param: boolean) {
    this.collapsedDetailsFlag = [];
    for (let i = 0; i < this.assemblageService.allAuthoritativeAssemblageSearchSummaries.length; i++) {
      this.collapsedDetailsFlag.push(param);
    }
  }

  public executeNonStandardAssemblageSearch(search?: string): void {
    if (search) {
      this.nonStandardAssemblageSearchInput = search;
    }
    this.nonStandardAssemblageSearchButtonClicked = true;
    this.getNonStandardAssemblageSearchResultsAndAggregations();
  }

  public getNonStandardAssemblageSearchResultsAndAggregations(): void {
    this.areNonStandardAssemblageResultsLoading = true;
    this.allNonStandardAssemblageSearchSummaries = [];
    this.assemblageApiService.getAssemblageSearchResultsAndAggregations(
      this.nonStandardAssemblageSearchInput,
      this.buildSearchCriteria(),
      false,
      '')
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.areResultsLoading = false;
        }))
      .subscribe(response => {
          this.processNonStandardAssemblageSearchResponse(response);
        }
      );
  }

  private buildSearchCriteria() {
    const searchCriteria: SearchCriterion[] = [];
    const searchCriterion: SearchCriterion = {
      propName: 'type',
      propValues: ['Non-Standard'],
      method: 'in'
    };
    searchCriteria.push(searchCriterion);
    return searchCriteria;
  }

  private processNonStandardAssemblageSearchResponse(response) {
    const assemblages = response.results;
    for (let i = 0; i < assemblages.length; i++) {
      assemblages[i].assemblage = assemblages[i].identifier.concat(' ').concat(assemblages[i].increment).concat(' ')
        .concat(assemblages[i].instance).concat(' ').concat(assemblages[i].subAssemblage);
      assemblages[i].displayAssociatedOrganization = assemblages[i].associatedOrganizationRef.code
        .concat(' - ').concat(assemblages[i].associatedOrganizationRef.name);
      this.allNonStandardAssemblageSearchSummaries[i] = new Assemblage(assemblages[i]);
    }
    this.nonStandardAssemblageSearchWrapperComponent.populateDataList(this.allNonStandardAssemblageSearchSummaries);
    this.areNonStandardAssemblageResultsLoading = false;
  }

  public clearNonStandardAssemblageSearchInput(): void {
    this.nonStandardAssemblageSearchButtonClicked = false;
    this.nonStandardAssemblageSearchInput = '';
  }

  public nonStandardAssemblageSearchAllDataUpdated(data: any): void {
    this.allNonStandardAssemblageSearchSummaries = data.length ? data : [];
  }

  public nonStandardAssemblageSearchDataDisplayUpdated(data: any): void {
    this.displayNonStandardAssemblageSearchSummaries = data.length ? data : [];
  }

  public trackActiveNonStandardAssemblageSectionSummary(index: number, assemblage: Assemblage) {
    return assemblage.id;
  }

  public populateNonStandardAssemblage(a: Assemblage) {
    this.buildControlNumbers = new Array<string>();
    this.assemblageLocations = new Array<string>();
    this.setAssemblage(a);
    this.buildControlNumbers.push(a.buildControlNumber);
    this.assemblageLocations.push(a.warehouseLocation);
    this.reportToJmar = this.assemblage.reportToJmar === 'Y';
    if (!this.utilService.isNullOrEmpty(this.assemblage.equipmentReportingCodeRef.code )) {
      this.assemblage.equipmentReportingCodeRef = this.mapEquipmentReportingCodeDisplayText(this.assemblage.equipmentReportingCodeRef);
    }
    this.setScopeValues(this.assemblage.scope);
  }

  private setAssemblage(a: Assemblage): void {
    this.assemblage.type = a.type;
    this.assemblage.identifier = a.identifier;
    this.assemblage.increment = a.increment;
    this.assemblage.associatedOrganizationRef = a.associatedOrganizationRef;
    this.assemblage.associatedOrganizationRef = this.mapAssociatedOrganizationDisplayText(this.assemblage.associatedOrganizationRef);
    this.assemblage.subAssemblage = a.subAssemblage;
    this.assemblage.description = a.description;
    this.assemblage.scope = a.scope;
    this.assemblage.customer = a.customer;
    this.assemblage.expenseCenter = a.expenseCenter;
    this.assemblage.financeData = a.financeData;
    this.assemblage.buildControlNumber = a.buildControlNumber;
    this.assemblage.operationalStatus = a.operationalStatus;
    this.assemblage.stockNumber = a.stockNumber;
    this.assemblage.projectCode = a.projectCode;
    this.assemblage.transOrgId = a.transOrgId;
    this.assemblage.warehouseLocation = a.warehouseLocation;
    this.assemblage.equipmentReportingCodeRef = a.equipmentReportingCodeRef;
    this.assemblage.reportToJmar = a.reportToJmar;
    this.assemblage.publishedDate = a.publishedDate;
    this.assemblage.updateDate = a.updateDate;
  }

  public editAssemblageData() {
    this.isEditing = true;
    this.assemblageService.isEditingDisabled = true;
    this.assemblageCopy = this.utilService.deepCopy(this.assemblage);
    this.setAssemblageInformation();
  }

  public updateAssemblage(): void {
    if (this.assemblageHeaderForm.invalid) {
       this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.assemblageHeaderForm));
     } else {
      this.isEditing = false;
      this.assemblageService.isEditingDisabled = false;
      this.assemblage.reportToJmar = this.reportToJmar ? 'Y' : 'N';
      this.assemblage.buildControlNumber = this.buildControlNumbers.pop();
      this.assemblage.warehouseLocation = this.assemblageLocations.pop();
      this.assemblage.subAssemblage = this.subAssemblages.pop().subAssemblage;
      const regenerateInstance = this.assemblage.identifier !== this.assemblageCopy.identifier ||
        this.assemblage.increment !== this.assemblageCopy.increment ||
        this.assemblage.subAssemblage !== this.assemblageCopy.subAssemblage;

      this.assemblageService.updateAssemblage(this.assemblage, regenerateInstance)
        .pipe(takeUntil(this.destroy$))
        .subscribe(updatedAssemblage => {
          const assemblageSummary: Assemblage = this.assemblageService.allAssemblageSearchSummaries.find(x => x.id === this.assemblage.id);
          if (assemblageSummary) {
            assemblageSummary.buildControlNumber = updatedAssemblage.buildControlNumber;
            assemblageSummary.stockNumber = updatedAssemblage.stockNumber;
            assemblageSummary.description = updatedAssemblage.description;
            assemblageSummary.assemblage = updatedAssemblage.identifier.concat(' ').concat(updatedAssemblage.increment).concat(' ')
              .concat(updatedAssemblage.instance).concat(' ').concat(updatedAssemblage.subAssemblage);
            assemblageSummary.displayAssociatedOrganization = updatedAssemblage.associatedOrganizationRef.code
              .concat(' - ').concat(updatedAssemblage.associatedOrganizationRef.name);
          }
          this.notificationService.successMsg('Assemblage ' + updatedAssemblage.identifier.concat(' ').concat(updatedAssemblage.increment).concat(' ')
            .concat(updatedAssemblage.instance).concat(' ').concat(updatedAssemblage.subAssemblage) + ' has been updated');
          this.assemblageService.refreshAssemblageManagement$.next(true);
          this.navigationService.navigateToStateWithDataParameters(RouteAssemblageConstants.ASSEMBLAGE_DETAILS, {
            'id': null,
            'assemblage': updatedAssemblage,
            'activeTab': 'Assemblage'
          });
        }, error => {
          this.notificationService.errorMsg('Assemblage ' + this.assemblage.identifier + ' could not be updated');
        });
    }
  }

  public cancelAssemblageEdit() {
    this.isEditing = false;
    this.assemblageService.isEditingDisabled = false;
    this.assemblage = this.assemblageCopy;
  }

  private setSubAssemblageData(): void {
    const a = new AuthoritativeAssemblage();
    a.subAssemblage = this.assemblage.subAssemblage;
    a.description = this.assemblage.description;
    a.id = this.assemblage.authoritativeAssemblageRef.id;
    this.subAssemblages.push(a);
  }

  public setAssemblageInformation(): void {
    this.subAssemblages.length = 0;
    this.buildControlNumbers = new Array<string>();
    this.assemblageLocations = new Array<string>();
    this.displayStandardAssemblageSelectionTable = false;
    this.loadDropDowns();
    this.loadCustomerData();
    this.loadFundData(this.assemblage, this.assemblage.customer);
    this.setSubAssemblageData();
    this.assemblage.associatedOrganizationRef = this.mapAssociatedOrganizationDisplayText(this.assemblage.associatedOrganizationRef);
    if (!this.utilService.isNullOrEmpty(this.assemblage.equipmentReportingCodeRef.code )) {
      this.assemblage.equipmentReportingCodeRef = this.mapEquipmentReportingCodeDisplayText(this.assemblage.equipmentReportingCodeRef);
    }
    this.buildControlNumbers.push(this.assemblage.buildControlNumber);
    this.assemblageLocations.push(this.assemblage.warehouseLocation);
    if (!this.utilService.isNullOrEmpty(this.assemblage.expenseCenter)) {
      this.selectedExpenseCenter = this.assemblage.expenseCenter.id;
    }
  }

  private clearExpenseCenters() {
    this.assemblage.expenseCenter = null;
    this.assemblage.financeData = null;
    this.selectedExpenseCenter = null;
    this.expenseCenters = [];
    this.expenseCenterOptions = [];
  }
}
