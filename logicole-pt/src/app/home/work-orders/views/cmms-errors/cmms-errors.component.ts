import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {Installation} from '../../../real-property/models/installation.model';
import {Site} from '../../../real-property/models/site.model';
import {FacilitySummary} from '../../../real-property/models/facility-summary.model';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {finalize, map, takeUntil} from 'rxjs/operators';
import {CmmsError} from '../../models/cmms-error.model';
import {Subject} from 'rxjs';
import {CmmsErrorSearchCriteria} from '../../models/cmms-error-search-criteria.model';
import {RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-cmms-errors',
  templateUrl: './cmms-errors.component.html'
})
export class CmmsErrorsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public displayData: CmmsError[];

  public searchButtonClicked: boolean;
  @ViewChild('cmmsErrorSearchForm', {static: true})
  public cmmsErrorSearchForm: NgForm;
  @ViewChild('cmmsErrorDataWrapper', {static: true})
  public cmmsErrorDataWrapper: LcDataWrapperComponent;
  public cmmsErrorDataWrapperSettings: LcDataWrapperSettings = {
    id: 'cmmsErrorDataWrapper',
    title: 'External CMMS Errors',
    dataFields: [
      {
        label: 'Action Date',
        name: 'actionDate',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {
        label: 'Action Type',
        name: 'eCmmsActionType',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {label: 'Action Failed', name: 'failedYesNo', sortable: true, filterable: true, exportable: true},
      {
        label: 'Error Type',
        name: 'cmmsErrorTypeRef.errorType',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {label: 'Error Description', name: 'cmmsErrorTypeRef.description', sortable: true, filterable: true, exportable: true},
      {label: 'Work Order #', name: 'workOrderNumber', sortable: true, filterable: true, exportable: true},
      {
        label: 'External Work Order ID',
        name: 'externalWorkOrderId',
        sortable: true,
        filterable: true,
        exportable: true
      },
      {label: 'Site', name: 'siteRef.name', sortable: true, filterable: true, exportable: true},
      {
        label: 'Facility',
        name: 'facility',
        sortable: true,
        filterable: true,
        exportable: true
      }
    ],
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 20
    },
    exportSettings: {
      generateHeaders: true,
      fileName: 'externalCmmsErrors',
      exportAsExcelCsv: true
    }
  };

  public isSearching: boolean = false;
  public isInstallationsLoading: boolean = false;
  public isSitesLoading: boolean = false;
  public isFacilitiesLoading: boolean = false;

  public installations: Array<Installation> = [];
  public sites: Array<Site> = [];
  public facilities: Array<FacilitySummary> = [];

  public selectedDateRange: Date[];
  public selectedInstallation: Installation;
  public selectedSite: Site;
  public selectedFacility: FacilitySummary;

  constructor(private notificationService: NotificationService,
              public utilService: UtilService,
              private navigationService: StateNavigationService,
              private workOrdersService: WorkOrdersService,
              private workOrdersApiService: WorkOrdersApiService) {
  }

  public ngOnInit(): void {
    this.setDateRangeToPreset();
    this.loadInstallations();
    if (this.isSearchValid()) {
      this.onSearch();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onSearch(): void {
    this.searchButtonClicked = true;
    this.isSearching = true;

    this.workOrdersService.getCmmsErrors(this.buildSearchCriteria()).pipe(
      map(cmmsErrors => this.mapCmmsErrorFields(cmmsErrors)),
      takeUntil(this.destroy$),
      finalize(() => this.isSearching = false)
    ).subscribe(cmmsErrors => {
      this.cmmsErrorDataWrapper.populateDataList(cmmsErrors);
    });
  }

  public onSearchFilterChange(): void {
    if (this.searchButtonClicked) {
      this.onSearch();
    }
  }

  private buildSearchCriteria(): CmmsErrorSearchCriteria {
    const searchCriteria: CmmsErrorSearchCriteria = new CmmsErrorSearchCriteria();

    if (this.selectedDateRange) {
      searchCriteria.fromDate = this.selectedDateRange.length > 0 ? this.selectedDateRange[0] : null;
      searchCriteria.toDate = this.selectedDateRange.length > 1 ? this.selectedDateRange[1] : null;
    }

    if (this.selectedInstallation) {
      searchCriteria.installationId = this.selectedInstallation.id;
    }

    if (this.selectedSite) {
      searchCriteria.siteId = this.selectedSite.id;
    }

    if (this.selectedFacility) {
      searchCriteria.facilityId = this.selectedFacility.id;
    }

    return searchCriteria;
  }

  public onClearSearchInput(): void {
    this.selectedDateRange = null;
    this.selectedInstallation = null;
    this.selectedSite = null;
    this.selectedFacility = null;
    this.searchButtonClicked = false;
    this.cmmsErrorDataWrapper.populateDataList([]);
    this.setDateRangeToPreset();
  }

  public trackById(index: number, summary: CmmsError): string {
    return summary.id;
  }

  public updateDisplayData(data: CmmsError[]): void {
    this.displayData = data || [];
  }

  private loadInstallations(): void {
    this.isInstallationsLoading = true;
    this.installations = [];
    this.sites = [];
    this.facilities = [];
    this.workOrdersApiService.getAllInstallations().pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isInstallationsLoading = false)
    ).subscribe(installations => {
      this.installations = installations;
    });
  }

  private loadSites(): void {
    this.isSitesLoading = true;
    this.sites = [];
    this.facilities = [];
    this.workOrdersApiService.getSitesForInstallation(this.selectedInstallation.id).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isSitesLoading = false)
    ).subscribe(sites => {
      this.sites = sites;
      if (this.sites && this.sites.length === 1) {
        this.selectedSite = this.sites[0];
        this.loadFacilities();
      }
    });
  }

  private loadFacilities(): void {
    this.isFacilitiesLoading = true;
    this.facilities = [];
    this.workOrdersApiService.getActiveFacilitiesBySiteUid(this.selectedSite.rpsuid).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isFacilitiesLoading = false)
    ).subscribe(facilities => {
      this.facilities = this.utilService
        .sortResults(facilities, 'name', true)
        .map(facility => {
          return {
            ...facility,
            displayName: facility.facilityNumber + ' - ' + facility.name
          };
        });
    });
  }

  public onInstallationSelected(): void {
    if (this.selectedInstallation) {
      this.loadSites();
    }

    this.selectedSite = null;
    this.selectedFacility = null;
    this.onSearchFilterChange();
  }

  public onSiteSelected(): void {
    if (this.selectedSite) {
      this.loadFacilities();
    }

    this.selectedFacility = null;
    this.onSearchFilterChange();
  }

  public onRemove(id: string) {
    this.workOrdersService.deleteCmmsError(id).subscribe(() => {
      this.onSearch();
      this.notificationService.successMsg('External CMMS Error deleted successfully');
    });
  }

  private mapCmmsErrorFields(cmmsErrors: CmmsError[]): CmmsError[] {
    return cmmsErrors.map(cmmsError => {
      return {
        ...cmmsError,
        failedYesNo: `${cmmsError.cmmsErrorTypeRef?.actionFailed ? 'Yes' : 'No'}`,
        facility: `${cmmsError.facilityRef?.facilityNumber ? cmmsError.facilityRef?.facilityNumber + ' - ' : ' '} ${cmmsError.facilityRef?.name ? cmmsError.facilityRef?.name : ' '}`
      };
    });
  }

  public onWorkOrderClicked($event: MouseEvent, workOrderId: string): void {
    $event.preventDefault();
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.WORK_ORDER_DETAILS, {id: workOrderId});
  }

  private setDateRangeToPreset(): void {
    this.selectedDateRange = [];
    this.selectedDateRange[0] = this.utilService.getPastDate(7);
    this.selectedDateRange[1] = new Date();
  }

  private isSearchValid(showErrors?: boolean): boolean {
    let validForm = true;
    let errorMessages: string = '';

    if (this.selectedDateRange == null || this.selectedDateRange.length < 2) {
      errorMessages += 'A scheduled date range is required.';
      validForm = false;
    } else if (this.cmmsErrorSearchForm.invalid) {
      errorMessages += this.utilService.getFormValidationError(this.cmmsErrorSearchForm);
      validForm = false;
    }

    if (!validForm && showErrors) {
      this.notificationService.errorMsgWithHtml(errorMessages);
    }

    return validForm;
  }

}
