import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';
import {AuthoritativeAssemblage} from '../../../models/authoritative-assemblage.model';
import {AuthoritativeAssemblageStagingService} from '../../../services/authoritative-assemblage-staging.service';
import {AuthoritativeAssemblageStagingApiService} from '../../../services/authoritative-assemblage-staging-api.service';
import {RouteAssemblageConstants} from '../../../constants/route-assemblage.constants';
import {AssemblageService} from '../../../services/assemblage.service';
import {ElementAssemblageConstants} from '../../../constants/element-assemblage.constants';
import {PermissionService} from '../../../../../services/permission.service';
import {AssemblageApiService} from '../../../services/assemblage-api.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {AuthoritativeAssemblagesAdditionalDetailsComponent} from '../../../components/authoritative-assemblages-additional-details/authoritative-assemblages-additional-details.component';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-edit-staging-record',
  templateUrl: './edit-staging-record.component.html'
})
export class EditStagingRecordComponent implements OnInit, OnDestroy {

  public viewOnly = false;
  public hasApproverRole = false;
  public hasCreatorRole = false;
  public addButtonElement: string = ElementAssemblageConstants.AUTHORITATIVE_ASSEMBLAGE_STAGING_CREATE;
  public approveButtonElement: string = ElementAssemblageConstants.AUTHORITATIVE_ASSEMBLAGE_STAGING_APPROVE;
  public templateSearchButtonClicked: boolean = false;
  public templateSearchInput: string = '';
  public areTemplateResultsLoading: boolean = false;
  public templateCollapsed: boolean = false;
  public allTemplateSearchSummaries: Array<AuthoritativeAssemblage> = [];
  public displayTemplateSearchSummaries: Array<AuthoritativeAssemblage> = [];

  @ViewChild('templateSearchWrapper')
  public templateSearchWrapperComponent: LcDataWrapperComponent;
  public templateSearchWrapperSettings: LcDataWrapperSettings = {
    id: 'templateSearchWrapper',
    title: 'Stage Authoritative Assemblage Selection',
    dataFields: [
      {label: 'Identifier', name: 'identifier', sortable: true, filterable: true},
      {label: 'Increment', name: 'increment', sortable: true, filterable: true},
      {label: 'Description', name: 'description', sortable: true, filterable: true},
      {label: 'Sub Assemblage', name: 'subAssemblage', sortable: true, filterable: true},
      {label: 'Associated Organization', name: 'associatedOrganization', sortable: true, filterable: true},
      {label: 'Stock Number', name: 'stockNumber', sortable: true, filterable: true},
      {label: 'Status', name: 'workflowState.currentStep.name', sortable: true, filterable: true}
    ],
    headerButtons: [],
    paginationSettings: {
      itemsPerPage: 20
    }
  };
  public templateSearchPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  @ViewChild('authoritativeAssemblagesAdditionalDetailsComponent')
  public authoritativeAssemblagesAdditionalDetailsComponent: AuthoritativeAssemblagesAdditionalDetailsComponent;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              public assemblageService: AssemblageService,
              public authoritativeAssemblageStagingService: AuthoritativeAssemblageStagingService,
              public authoritativeAssemblageStagingApiService: AuthoritativeAssemblageStagingApiService,
              public assemblageApiService: AssemblageApiService,
              private utilService: UtilService,
              public permissionService: PermissionService) {
  }

  public ngOnInit(): void {
    if (this.permissionService.checkElements(this.addButtonElement)) {
      this.hasCreatorRole = true;
    }

    if (this.permissionService.checkElements(this.approveButtonElement)) {
      this.hasApproverRole = true;
    }

    if (!this.hasCreatorRole || (this.hasCreatorRole
      && (!this.utilService.isNullOrUndefined(this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.workflowState.currentStep)
        && this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.workflowState.currentStep.name !== 'Draft'))) {
      this.viewOnly = true;
    }

    if (this.hasCreatorRole && this.hasApproverRole) {
      this.assemblageApiService.getCurrentUserOrgMilServiceId()
        .subscribe(milServiceId => {
         if (milServiceId !== this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.associatedOrganization &&
            !(this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.associatedOrganization === 'DF' && milServiceId === 'AF')) {
            this.hasApproverRole = false;
          }
        });
    }
  }

  public onSaveRecord(): void {
    const valid = this.validateRecord(this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage);
    if (valid) {
      this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.updateDate = new Date();
      this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.type = 'Standard';
      this.authoritativeAssemblageStagingService.saveAuthoritativeAssemblageToStage(
        this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage,
        this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries)
        .subscribe(response => {
          this.notificationService.successMsg('Authoritative Assemblage has been saved.');
          this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage = new AuthoritativeAssemblage(response);
          this.updateAssemblageSummary();
        });
    }
  }

  public updateAssemblageSummary() {
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.displayAssociatedOrganization =
      this.authoritativeAssemblageStagingService.associatedOrganizationsLookupMap.get(this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.associatedOrganization).toString();
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.itemCount = (this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries.length).toString();
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.criticalItemsCount =
      (this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries.filter(p => p.criticalRef.criticalCode.length > 0).length).toString();
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.pilotUnitOrganizationRef =
      this.authoritativeAssemblageStagingService.mapPilotUnitDisplayText(this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.pilotUnitOrganizationRef);

    const assemblageSummary: AuthoritativeAssemblage =
      this.authoritativeAssemblageStagingService.allAuthoritativeAssemblageSearchSummaries.find(x => x.id === this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.id);
    if (assemblageSummary) {
      assemblageSummary.identifier = this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.identifier;
      assemblageSummary.increment = this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.increment;
      assemblageSummary.description = this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.description;
      assemblageSummary.subAssemblage = this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.subAssemblage;
      assemblageSummary.associatedOrganization = this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.associatedOrganization;
      assemblageSummary.stockNumber = this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.stockNumber;
      assemblageSummary.buildControlNumber = this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.buildControlNumber;
      assemblageSummary.workflowState = this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.workflowState;
      assemblageSummary.allowanceStandardManager = this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.allowanceStandardManager;
      assemblageSummary.unitTypeCode = this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.unitTypeCode;
      assemblageSummary.pilotUnitOrganizationRef = this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.pilotUnitOrganizationRef;
      assemblageSummary.levelOfCare = this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.levelOfCare;
      assemblageSummary.manpowerAndEquipmentForcePackaging = this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.manpowerAndEquipmentForcePackaging;
    } else {
      this.authoritativeAssemblageStagingService.allAuthoritativeAssemblageSearchSummaries.push(this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage);
      this.authoritativeAssemblageStagingService.displayedAssemblageSearchSummaries.push(this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage);

    }
  }

  public onSendForApproval(): void {
    const valid = this.validateRecord(this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage);
    if (valid) {
      this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.updateDate = new Date();
      this.authoritativeAssemblageStagingApiService.sendForApproval(
        this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage,
        this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries).subscribe(response => {
        this.notificationService.successMsg('Authoritative Assemblage has been sent for approval.');
        this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage = new AuthoritativeAssemblage(response);
        this.updateAssemblageSummary();
        this.viewOnly = true;
      });
    }
  }

  public onRecall(): void {
    this.authoritativeAssemblageStagingApiService.recall(
      this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage)
      .subscribe(response => {
        this.notificationService.successMsg('Authoritative Assemblage has been recalled.');
        this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage = new AuthoritativeAssemblage(response);
        this.updateAssemblageSummary();
        this.viewOnly = false;
        this.authoritativeAssemblageStagingService.loadAssociatedOrganizationData();
        this.authoritativeAssemblageStagingService.loadPilotUnits();
    });
  }

  public onApprove(): void {
    const valid = this.validateRecordForApproval(this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage);

    if (valid) {
      this.authoritativeAssemblageStagingApiService.approve(
        this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage).subscribe(response => {
        this.notificationService.successMsg('Authoritative Assemblage has approved.');
        this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage = new AuthoritativeAssemblage(response);
        this.updateAssemblageSummary();
      });
    }
  }

  public onReject(): void {
    const valid = this.validateRecordForReject(this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage);

    if (valid) {
      this.authoritativeAssemblageStagingApiService.reject(
        this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage).subscribe(response => {
        this.notificationService.successMsg('Authoritative Assemblage has been rejected.');
        this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage = new AuthoritativeAssemblage(response);
        this.updateAssemblageSummary();
      });
    }
  }


  public goBack(): void {
    this.navigationService.navigateToState(RouteAssemblageConstants.VIEW_STAGING_RECORDS);
  }

  private validateRecord(authoritativeAssemblage: AuthoritativeAssemblage): boolean {
    let authoritativeAssemblageValid = true;

    if (this.utilService.isNullOrEmpty(authoritativeAssemblage.associatedOrganization)) {
      authoritativeAssemblageValid = false;
      this.notificationService.errorMsg('Associated Organization is a required field.');
    }
    if (this.utilService.isNullOrEmpty(authoritativeAssemblage.identifier)) {
      authoritativeAssemblageValid = false;
      this.notificationService.errorMsg('Identifier is a required field.');
    }
    if (this.utilService.isNullOrEmpty(authoritativeAssemblage.increment)) {
      authoritativeAssemblageValid = false;
      this.notificationService.errorMsg('Increment is a required field.');
    }
    if (this.utilService.isNullOrEmpty(authoritativeAssemblage.subAssemblage)) {
      authoritativeAssemblageValid = false;
      this.notificationService.errorMsg('Sub Assemblage Type is a required field.');
    }
    if (this.utilService.isNullOrEmpty(authoritativeAssemblage.description)) {
      authoritativeAssemblageValid = false;
      this.notificationService.errorMsg('Description is a required field.');
    }
    if (this.utilService.isNullOrEmpty(authoritativeAssemblage.allowanceStandardManager)) {
      authoritativeAssemblageValid = false;
      this.notificationService.errorMsg('Allowance Standard Manager is a required field.');
    }
    if (this.utilService.isNullOrEmpty(authoritativeAssemblage.unitTypeCode)) {
      authoritativeAssemblageValid = false;
      this.notificationService.errorMsg('Unit Type Code is a required field.');
    }
    if (this.utilService.isNullOrEmpty(authoritativeAssemblage.pilotUnitOrganizationRef)) {
      authoritativeAssemblageValid = false;
      this.notificationService.errorMsg('Pilot Unit is a required field.');
    }
    if (this.utilService.isNullOrEmpty(authoritativeAssemblage.manpowerAndEquipmentForcePackaging)) {
      authoritativeAssemblageValid = false;
      this.notificationService.errorMsg('Manpower and Equipment Force Packaging is a required field.');
    }
    if (!this.utilService.isNullOrEmpty(authoritativeAssemblage.levelOfCare) && parseInt(authoritativeAssemblage.levelOfCare, 10) > 6) {
      authoritativeAssemblageValid = false;
      this.notificationService.errorMsg('Level of Care must be a number between 1-6');
    }

    return authoritativeAssemblageValid;
  }

  private validateRecordForReject(authoritativeAssemblage: AuthoritativeAssemblage): boolean {
    let authoritativeAssemblageValid = true;

    if (this.utilService.isNullOrEmpty(authoritativeAssemblage.rejectComments)) {
      authoritativeAssemblageValid = false;
      this.notificationService.errorMsg('Reject reason is a required field when Rejecting.');
    }

    return authoritativeAssemblageValid;
  }

  private validateRecordForApproval(authoritativeAssemblage: AuthoritativeAssemblage): boolean {
    let authoritativeAssemblageValid = true;

    if (!this.utilService.isNullOrEmpty(authoritativeAssemblage.rejectComments)) {
      authoritativeAssemblageValid = false;
      this.notificationService.errorMsg('Reject reason is only allowed when Rejecting.');
    }

    return authoritativeAssemblageValid;
  }

  public executeTemplateSearch(search?: string): void {
    this.templateSearchInput = search;
    this.templateSearchButtonClicked = true;
    this.getTemplateSearchResultsAndAggregations();
  }

  public getTemplateSearchResultsAndAggregations(): void {
    this.areTemplateResultsLoading = true;
    this.allTemplateSearchSummaries = [];
    this.authoritativeAssemblageStagingApiService.getSearchResultsAndAggregations(
      this.templateSearchInput)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => {
          this.areTemplateResultsLoading = false;
        }))
      .subscribe(response => {
          this.processTemplateSearchResponse(response);
        }
      );
  }

  private processTemplateSearchResponse(response) {
    this.allTemplateSearchSummaries = response.results;
    this.templateSearchWrapperComponent.populateDataList(this.allTemplateSearchSummaries);
    this.areTemplateResultsLoading = false;
  }

  public clearTemplateSearchInput(): void {
    this.templateSearchButtonClicked = false;
    this.templateSearchInput = '';
  }

  public templateSearchAllDataUpdated(data: any): void {
    this.allTemplateSearchSummaries = data.length ? data : [];
  }

  public templateSearchDataDisplayUpdated(data: any): void {
    this.displayTemplateSearchSummaries = data.length ? data : [];
  }

  public trackActiveTemplateSectionSummary(index: number, a: AuthoritativeAssemblage) {
    return a.id;
  }

  public populateStageAuthoritativeAssemblage(a: AuthoritativeAssemblage) {
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.associatedOrganization = a.associatedOrganization;
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.identifier = a.identifier;
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.increment = a.increment;
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.subAssemblage = a.subAssemblage;
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.description = a.description;
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.buildControlNumber = a.buildControlNumber;
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.stockNumber = a.stockNumber;
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.allowanceStandardManager = a.allowanceStandardManager;
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.unitTypeCode = a.unitTypeCode;
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.pilotUnitOrganizationRef = a.pilotUnitOrganizationRef;
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.levelOfCare = a.levelOfCare;
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.manpowerAndEquipmentForcePackaging = a.manpowerAndEquipmentForcePackaging;

    if (this.authoritativeAssemblagesAdditionalDetailsComponent) {
      this.authoritativeAssemblagesAdditionalDetailsComponent.authoritativeAssemblage = a;
      this.authoritativeAssemblagesAdditionalDetailsComponent.fromTemplate = true;
      this.authoritativeAssemblagesAdditionalDetailsComponent.getSearchResultsAndAggregationsForStaging();
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

}
