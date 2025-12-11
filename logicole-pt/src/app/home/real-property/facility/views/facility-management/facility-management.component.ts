import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton, LcMessageBoxComponent, LcStatusFilterComponent} from '@lc-common-components';
import {FacilityService} from '../../../services/facility.service';
import {FacilityApiService} from '../../../services/facility-api.service';
import {Facility} from '../../../models/facility.model';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {FacilitySummary} from '../../../models/facility-summary.model';
import {PermissionService} from '../../../../../services/permission.service';
import {FacilityBulkUpdateService} from '../../../services/facility-bulk-update.service';
import {COBieApiService} from 'app/home/real-property/services/cobie-api.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {MessageBoxConfiguration} from '@lc-app-models';
import {COBieExportStatus} from '../../../cobie/models/cobie-export-status.model';
import {SearchInput} from '../../../../../models/search-input.model';

@Component({
  selector: 'lc-facility-management',
  templateUrl: './facility-management.component.html',
  styles: []
})
export class FacilityManagementComponent implements OnInit, OnDestroy {

  @ViewChild('facilitiesWrapper')
  public facilitiesWrapperComponent: LcDataWrapperComponent;
  public facilitiesWrapperSettings: LcDataWrapperSettings = {
    id: 'facilitiesWrapper',
    title: 'Facilities',
    headerButtons: [],
    filterSettings: {
      fields: [
        'siteRef.name',
        'name',
        'facilityNumber',
        'facilityRpuid',
        'yearBuilt',
        'facilityType',
        'assetType',
        'constructionType',
        'commandClaimantCode',
        'serviceAgencyName',
        'unitOfMeasureValueFormatted',
        'managedByNodeRef.name',
        'interestType'
      ],
      placeholder: 'Search...'
    },
    sortSettings: {
      sortFields: [
        {name: 'siteRef.name', label: 'Site Name'},
        {name: 'name', label: 'Facility Name'},
        {name: 'facilityNumber', label: 'Facility Number'},
        {name: 'facilityRpuid', label: 'RPUID'},
        {name: 'yearBuilt', label: 'Date Built'},
        {name: 'facilityType', label: 'Facility Type'},
        {name: 'assetType', label: 'Asset Type'},
        {name: 'constructionType', label: 'Construction Type'},
        {name: 'commandClaimantCode', label: 'Command Code'},
        {name: 'serviceAgencyName', label: 'Service/Agency'},
        {name: 'primaryUnitOfMeasureValueFormatForSort', label: 'Primary Measurement'},
        {name: 'interestType', label: 'Interest Type'},
        {name: 'managedByNodeRef.name', label: 'Responsible Organization'},
        {name: 'isFacilityActiveFormatted', label: 'Record Status'}
      ],
      sortDirection: '',
      defaultSortField: 'name'
    },
    exportSettings: {
      columns: [
        {
          header: 'Site Name',
          fieldName: 'siteRef.name'
        },
        {
          header: 'Facility Name',
          fieldName: 'name'
        },
        {
          header: 'Facility Number',
          fieldName: 'facilityNumber'
        },
        {
          header: 'RPUID',
          fieldName: 'facilityRpuid'
        },
        {
          header: 'Date Built',
          fieldName: 'yearBuiltFormatted'
        },
        {
          header: 'Facility Type',
          fieldName: 'facilityType'
        },
        {
          header: 'Asset Type',
          fieldName: 'assetType'
        },
        {
          header: 'Construction Type',
          fieldName: 'constructionType'
        },
        {
          header: 'Command Code',
          fieldName: 'commandClaimantCode'
        },
        {
          header: 'Service/Agency',
          fieldName: 'serviceAgencyName'
        },
        {
          header: 'Primary Measurement',
          fieldName: 'unitOfMeasureValueFormatted'
        },
        {
          header: 'Interest Type',
          fieldName: 'interestType'
        },
        {
          header: 'Responsible Organization',
          fieldName: 'managedByNodeRef.name'
        },
        {
          header: 'Record Status',
          fieldName: 'isFacilityActiveFormatted'
        },
      ],
      generateHeaders: true,
      fileName: 'facilities',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 200
    },
    showRefresh: true
  };

  @ViewChild(LcStatusFilterComponent, {static: true})
  public lcStatusFilterComponent: LcStatusFilterComponent;

  @ViewChild('exportCOBieMessageBox', {static: true})
  public exportCOBieMessageBox: LcMessageBoxComponent;
  public exportCOBieMessageConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  private showAdvancedOptionsHeaderButton: LcHeaderButton = {
    actionId: 'showAdvancedOptions',
    text: '',
    icon: 'fas fa-tasks',
    tooltipSettings: {
      text: 'Show Advanced Options',
      placement: 'right',
      ariaLabel: 'Show Advanced Options'
    }
  };

  private hideAdvancedOptionsHeaderButton: LcHeaderButton = {
    actionId: 'hideAdvancedOptions',
    text: 'Cancel',
    icon: 'fas fa-times'
  };

  private viewSelectedFacilitiesHeaderButton: LcHeaderButton = {
    text: 'View Selected',
    actionId: 'viewSelected',
    icon: 'fas fa-eye'
  };

  private setActiveHeaderButton: LcHeaderButton = {
    text: 'Set Active',
    actionId: 'setActive',
    icon: 'fas fa-book-open'
  };

  private setInactiveHeaderButton: LcHeaderButton = {
    text: 'Set Inactive',
    actionId: 'setInactive',
    icon: 'fas fa-book'
  };

  private importCOBieFileHeaderButton: LcHeaderButton = {
    text: 'Import COBie File',
    actionId: 'importCOBie',
    icon: 'fas fa-file-upload'
  };

  private exportCOBieDataHeaderButton: LcHeaderButton = {
    text: 'Export COBie Data',
    actionId: 'exportCOBie',
    icon: 'fas fa-file-download'
  };

  public canShowAdvanced: boolean = false;
  public canShowViewSelectedFacilities: boolean = false;
  public canSetActive: boolean = false;
  public canSetInactive: boolean = false;
  public canImportCOBie: boolean = false;
  public canExportCOBie: boolean = false;
  public isAdvancedOptionsEnabled: boolean = false;
  public isAllSelected: boolean = false;

  // The only thing that can currently be bulk-updated is status, and because status cascades into
  // potentially 10s of thousands of child records, we are limiting it to one facility right now.
  // If this is increased to more than about 5, then we need to re-think the way we are doing this.
  public MAX_BULK_UPDATE_FACILITIES: number = 1;

  public facilitiesPagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public searchText: string = '';
  public searchButtonClicked: boolean;
  public createFacilityElement: string = ElementConstants.REAL_PROPERTY_FACILITY_CREATE;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private arraySortPipe: ArraySortPipePipe,
              private cobieApiService: COBieApiService,
              private facilityApiService: FacilityApiService,
              private facilityBulkUpdateService: FacilityBulkUpdateService,
              public facilityService: FacilityService,
              private installationSiteApiService: InstallationSiteApiService,
              private installationSiteService: InstallationSiteService,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private realPropertyLookupService: RealPropertyLookupService,
              private stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.canShowAdvancedOptions();
    this.loadData();
    this.subscribeToRefreshFacilityManagementData();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private subscribeToRefreshFacilityManagementData(): void {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.facilityService.refreshFacilityManagementDataRequired$,
      this.getFacilitySearchResultsAndAggregations.bind(this, [true])
    );
  }

  private loadData(): void {
    this.facilityService.facilitySummariesStatus = this.facilityService.ACTIVE;
    this.clearSearchInput();
  }

  public clearSearchInput() {
    this.searchText = '';
  }

  public setSearchValue(search?: string) {
    this.searchText = search.toString();
  }

  public executeSearch(search?: string) {
    if (this.facilityService.isSearchValid(search)) {
      this.searchText = search.toString();
      this.searchButtonClicked = true;
      this.getFacilitySearchResultsAndAggregations(false);
    }
  }

  public getFacilitySearchResultsAndAggregations(keepSelections: boolean): void {
    if (this.facilityService.isSearchValid(this.searchText, true)) {
      const searchInput: SearchInput = new SearchInput();
      searchInput.searchText = this.searchText;
      if (this.facilityService.facilitySummariesStatus !== this.facilityService.ALL) {
        searchInput.searchCriteria = this.facilityService.buildSearchCriteria();
      }
      this.facilityApiService.getFacilitySummaries(searchInput)
        .pipe(
          finalize(() => {
            this.facilityService.areFacilitiesLoading = false;
          }),
          takeUntil(this.destroy$))
        .subscribe(facilities => {
          this.facilityService.currentFacilitySummaries = facilities;

          if (keepSelections) {
            this.facilityService.selectedFacilitySummaries.filter(a => this.facilityService.currentFacilitySummaries.some(b => a.id === b.id))
              .forEach(selectedFacility => {
                this.facilityService.currentFacilitySummaries.find(allFacility => allFacility.id === selectedFacility.id).selected = true;
              });
          }

          if (this.facilitiesWrapperComponent) {
            this.facilityService.formatFacilitySummaries();
            this.facilitiesWrapperComponent.populateDataList(this.facilityService.currentFacilitySummaries);
          }
        });
    }
  }

  public setStatus(newStatus: string) {
    if (this.facilityService.isSearchValid(this.searchText)) {
      this.facilityService.facilitySummariesStatus = newStatus;
      this.getFacilitySearchResultsAndAggregations(false);
    }
  }

  public facilitiesAllDataUpdated(facilitySummaries: FacilitySummary[]): void {
    this.facilityService.allFacilitySummaries = facilitySummaries.length ? facilitySummaries : [];
  }

  public facilitiesDataDisplayUpdated(facilitySummaries: FacilitySummary[]): void {
    this.facilityService.currentFacilitySummaries = facilitySummaries.length ? facilitySummaries : [];
  }

  public trackActiveFacility(index: number, facility: Facility): string {
    return facility.id;
  }

  public activeFacilitySummarySelected(facility: FacilitySummary): void {
    this.facilityService.selectedFacilitySummaries = [];
    this.facilityService.retrieveFacility(facility, true);
  }

  public goToNewFacilityView(): void {
    this.facilityService.selectedFacility = new Facility();
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_NEW_FACILITY);
  }

  public onHeaderButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'showAdvancedOptions':
        this.showAdvancedOptions();
        break;
      case 'hideAdvancedOptions':
        this.hideAdvancedOptions();
        break;
      case 'viewSelected':
        this.goToSelectedFacilities();
        break;
      case 'setActive':
        this.goToSetRecordStatus('ACTIVE');
        break;
      case 'setInactive':
        this.goToSetRecordStatus('INACTIVE');
        break;
      case 'importCOBie':
        this.goToImportCobie();
        break;
      case 'exportCOBie':
        this.gotToExportCobie();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  public toggleAllCheckboxes(selected: boolean): void {
    for (let i = 0; i < this.facilityService.allFacilitySummaries.length; i++) {
      this.facilityService.allFacilitySummaries[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.facilitiesWrapperComponent.populateDataList(this.facilityService.allFacilitySummaries);
  }

  public confirmExportCOBieTemplate(value: string): void {
    const exportFacilityId: string = this.facilityService.selectedFacilitySummaries[0].id;
    let exportTemplateOnly: boolean = false;
    if (value === 'Yes') {
      exportTemplateOnly = true;
    }

    this.cobieApiService.exportCOBieFile(exportTemplateOnly, exportFacilityId)
      .pipe(takeUntil(this.destroy$))
      .subscribe((cobieExportStatus: COBieExportStatus) => {
        this.notificationService.successMsg(cobieExportStatus.processingStatus);
      });
  }

  private canShowAdvancedOptions(): void {
    this.canShowAdvanced = false;

    this.canShowViewSelectedFacilities = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_VIEW);
    this.canSetActive = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_BULK_ACTIVE);
    this.canSetInactive = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_BULK_INACTIVE);
    this.canImportCOBie = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_COBIE_IMPORT);
    this.canExportCOBie = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_COBIE_EXPORT);

    if (this.canShowViewSelectedFacilities || this.canSetActive || this.canSetInactive || this.canImportCOBie || this.canExportCOBie) {
      this.canShowAdvanced = true;
      this.facilitiesWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
    }
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;

    if (this.canShowViewSelectedFacilities) {
      this.addHeaderButton(this.viewSelectedFacilitiesHeaderButton);
    }
    if (this.canSetActive) {
      this.addHeaderButton(this.setActiveHeaderButton);
    }
    if (this.canSetInactive) {
      this.addHeaderButton(this.setInactiveHeaderButton);
    }
    if (this.canImportCOBie) {
      this.addHeaderButton(this.importCOBieFileHeaderButton);
    }
    if (this.canExportCOBie) {
      this.addHeaderButton(this.exportCOBieDataHeaderButton);
    }
    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.removeHeaderButton(this.viewSelectedFacilitiesHeaderButton);
    this.removeHeaderButton(this.setActiveHeaderButton);
    this.removeHeaderButton(this.setInactiveHeaderButton);
    this.removeHeaderButton(this.importCOBieFileHeaderButton);
    this.removeHeaderButton(this.exportCOBieDataHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.facilitiesWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.facilitiesWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private goToSelectedFacilities(): void {
    this.facilityService.selectedFacilitySummaries = [];
    for (let i: number = 0; i < this.facilityService.allFacilitySummaries.length; i++) {
      const facilitySummary: FacilitySummary = this.facilityService.allFacilitySummaries[i];
      if (facilitySummary.selected) {
        this.facilityService.selectedFacilitySummaries.push(facilitySummary);
      }
    }
    if (this.facilityService.selectedFacilitySummaries.length > 0) {
      this.facilityService.currentFacilityPosition = 0;
      this.facilityService.retrieveFacility(this.facilityService.selectedFacilitySummaries[this.facilityService.currentFacilityPosition], true);
    } else {
      this.notificationService.errorMsg('Please select at least one facility.');
    }
  }

  private goToSetRecordStatus(state: string): void {
    this.facilityService.selectedFacilitySummaries = [];
    for (let i: number = 0; i < this.facilityService.allFacilitySummaries.length; i++) {
      const facilitySummary: FacilitySummary = this.facilityService.allFacilitySummaries[i];
      if (facilitySummary.selected) {
        this.facilityService.selectedFacilitySummaries.push(facilitySummary);
      }
    }

    if (this.facilityService.selectedFacilitySummaries.length === 0) {
      if (state === 'ACTIVE') {
        this.notificationService.errorMsg('At least one facility must be selected to do a set active.');
      } else {
        this.notificationService.errorMsg('At least one facility must be selected to do a set inactive.');
      }
      return;
    } else if (this.facilityService.selectedFacilitySummaries.length > this.MAX_BULK_UPDATE_FACILITIES) {
      this.notificationService.errorMsg(
        'Only ' + this.MAX_BULK_UPDATE_FACILITIES + (this.MAX_BULK_UPDATE_FACILITIES === 1 ? ' facility' : ' facilities')
        + ' can be set to ' + state.toLowerCase() + ' at a time.'
      );
      return;
    } else {
      this.facilityBulkUpdateService.setRecordStatus(state);
    }
  }

  private goToImportCobie(): void {
    this.facilityService.selectedFacilitySummaries = [];
    for (let i: number = 0; i < this.facilityService.allFacilitySummaries.length; i++) {
      const facilitySummary: FacilitySummary = this.facilityService.allFacilitySummaries[i];
      if (facilitySummary.selected) {
        this.facilityService.selectedFacilitySummaries.push(facilitySummary);
      }
    }

    if (this.facilityService.selectedFacilitySummaries.length !== 1) {
      this.notificationService.errorMsg('At most one facility must be selected to do a COBie Import.');
    } else {
      this.facilityApiService.isManagedByNodeRPFuncEnabled(this.facilityService.selectedFacilitySummaries[0].managedByNodeRef.id).subscribe(enabled => {
        if ( enabled ) {
          this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_FACILITY_COBIE_IMPORT);
        } else {
          this.notificationService.errorMsg('Cannot import COBie File because this site has Real Property Functionality disabled currently.');
        }
      });
    }
  }

  private gotToExportCobie(): void {
    this.facilityService.selectedFacilitySummaries = [];
    for (let i: number = 0; i < this.facilityService.allFacilitySummaries.length; i++) {
      const facilitySummary: FacilitySummary = this.facilityService.allFacilitySummaries[i];
      if (facilitySummary.selected) {
        this.facilityService.selectedFacilitySummaries.push(facilitySummary);
      }
    }

    if (this.facilityService.selectedFacilitySummaries.length !== 1) {
      this.notificationService.errorMsg('At most one facility must be selected to do a COBie Export.');
      return;
    } else {
      this.facilityApiService.isManagedByNodeRPFuncEnabled(this.facilityService.selectedFacilitySummaries[0].managedByNodeRef.id).subscribe(enabled => {
        if ( enabled ) {
          this.exportCOBieMessageBox.showDialog();
        } else {
          this.notificationService.errorMsg('Cannot Export COBie Data because this site has Real Property Functionality disabled currently.');
        }
      });
    }
  }
}
