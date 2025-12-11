import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {LoginService, StateNavigationService} from '@lc-services/*';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Subject} from 'rxjs';
import {AuthoritativeAssemblage} from '../../../models/authoritative-assemblage.model';
import {RouteAssemblageConstants} from '../../../constants/route-assemblage.constants';
import {AuthoritativeAssemblageStagingService} from '../../../services/authoritative-assemblage-staging.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {AuthoritativeAssemblageStagingApiService} from '../../../services/authoritative-assemblage-staging-api.service';
import {AuthoritativeAssemblageProduct} from '../../../models/authoritative-assemblage-product.model';
import {AssemblageService} from '../../../services/assemblage.service';
import {ElementAssemblageConstants} from '../../../constants/element-assemblage.constants';
import {PermissionService} from '../../../../../services/permission.service';
import {AssemblageLookupApiService} from '../../../services/assemblage-lookup-api.service';


@Component({
  selector: 'lc-view-staging-records',
  templateUrl: './view-staging-records.component.html'
})
export class ViewStagingRecordsComponent implements OnInit, OnDestroy {
  public searchInput: string = '';
  public loadingData: boolean = false;
  public addButtonElement: string = ElementAssemblageConstants.AUTHORITATIVE_ASSEMBLAGE_STAGING_CREATE;

  @ViewChild('authoritativeAssemblagesDataWrapper')
  public authoritativeAssemblagesDataWrapper: LcDataWrapperComponent;
  public authoritativeAssemblagesDataWrapperSettings: LcDataWrapperSettings = {
    id: 'authoritativeAssemblagesDataWrapper',
    headerButtons: [
      {
        actionId: 'newStagingRecord',
        text: 'New Staging',
        icon: 'fa-plus',
        isDisabled: !this.permissionService.checkElements(this.addButtonElement),
        tooltipSettings: {
          text: 'Click here to create a new Authoritative Assemblage Staging Record',
          ariaLabel: 'Click here to create a new Authoritative Assemblage Staging Record',
          placement: 'top'
        }
      },
    ],
    dataFields: [
      {label: 'Identifier', name: 'identifier', sortable: true, filterable: true, exportable: true},
      {label: 'Increment', name: 'increment', sortable: true, filterable: true, exportable: true},
      {label: 'Description', name: 'description', sortable: true, filterable: true, exportable: true},
      {label: 'Sub Assemblage', name: 'subAssemblage', sortable: true, filterable: true, exportable: true},
      {label: 'Associated Organization', name: 'associatedOrganization', sortable: true, filterable: true, exportable: true},
      {label: 'Stock Number', name: 'stockNumber', sortable: true, filterable: true, exportable: true},
      {label: 'Status', name: 'workflowState.currentStep.name', sortable: true, filterable: true, exportable: true},
      {label: 'Creator', name: 'createdBy', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: true,
    exportSettings: {
      generateHeaders: true,
      fileName: 'authoritativeAssemblagesStagingRecords',
      exportAsExcelCsv: true
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };
  public authoritativeAssemblageSearchPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  private destroy$: Subject<boolean> = new Subject<boolean>();
  constructor(private logger: LoggerService,
              private assemblageLookupApiService: AssemblageLookupApiService,
              private navigationService: StateNavigationService,
              public searchUtilityService: SearchUtilityService,
              public authoritativeAssemblageStagingApiService: AuthoritativeAssemblageStagingApiService,
              public authoritativeAssemblageStagingService: AuthoritativeAssemblageStagingService,
              public assemblageService: AssemblageService,
              public loginService: LoginService,
              public permissionService: PermissionService) {
  }

  public ngOnInit(): void {
    this.authoritativeAssemblageStagingService.loadAssociatedOrganizationDescriptions();
  }

  public executeSearch(search?: string): void {
    this.searchInput = search;
    this.getSearchResultsAndAggregations();
   }

  public getSearchResultsAndAggregations(): void {
    this.loadingData = true;
    this.authoritativeAssemblageStagingService.allAuthoritativeAssemblageSearchSummaries = [];
    this.authoritativeAssemblageStagingApiService.getSearchResultsAndAggregations(
      this.searchInput)
      .pipe(
        finalize(() => {
          this.loadingData = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(response => {
          this.processSearchResponse(response);
        }
      );
  }

  private processSearchResponse(response) {
    const authoritativeAssemblages = response.results;
    for (let i = 0; i < authoritativeAssemblages.length; i++) {
      authoritativeAssemblages[i].displayAssociatedOrganization = this.authoritativeAssemblageStagingService.associatedOrganizationsLookupMap.get(authoritativeAssemblages[i].associatedOrganization);
      this.authoritativeAssemblageStagingService.allAuthoritativeAssemblageSearchSummaries[i] = new AuthoritativeAssemblage(authoritativeAssemblages[i]);
    }
    this.authoritativeAssemblagesDataWrapper.populateDataList(this.authoritativeAssemblageStagingService.allAuthoritativeAssemblageSearchSummaries);
    this.loadingData = false;
  }

  public clearSearchInput(): void {
    this.searchInput = '';
  }

  public authoritativeAssemblageSearchAllDataUpdated(data: any): void {
    this.authoritativeAssemblageStagingService.allAuthoritativeAssemblageSearchSummaries = data.length ? data : [];
  }

  public authoritativeAssemblageSearchDataDisplayUpdated(data: any): void {
    this.authoritativeAssemblageStagingService.displayedAssemblageSearchSummaries = data.length ? data : [];
  }

  public trackActiveSectionSummary(index: number, authoritativeAssemblage: AuthoritativeAssemblage) {
    return authoritativeAssemblage.id;
  }

  public headerButtonClicked(actionId: string): void {
    if (actionId === 'newStagingRecord') {
      this.createRecord();
    }
  }

  private createRecord(): void {
    this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries = new Array<AuthoritativeAssemblageProduct>();
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage = new AuthoritativeAssemblage();
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage.allowanceStandardManager
      = this.loginService.getCurrentUser().profile.firstName + ' ' + this.loginService.getCurrentUser().profile.lastName;
    this.navigationService.navigateToState(RouteAssemblageConstants.EDIT_STAGING_RECORD);
  }

  public onAssemblageSummaryClick(assemblage: AuthoritativeAssemblage): void {
    this.assemblageService.allAuthoritativeAssemblageProductSearchSummaries = new Array<AuthoritativeAssemblageProduct>();
    this.authoritativeAssemblageStagingService.selectedAuthoritativeAssemblage = new AuthoritativeAssemblage(assemblage);
    this.navigationService.navigateToState(RouteAssemblageConstants.EDIT_STAGING_RECORD);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

}
