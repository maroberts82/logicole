import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcYesNoFilterComponent} from '@lc-common-components';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {ServiceRequestService} from '../../services/service-request.service';
import {DmlesDatePipe} from '../../../../pipes/dmles-date.pipe';
import {LcDataWrapperHelperService} from '../../../../common-components/lc-data-wrapper/services/lc-data-wrapper-helper.service';
import {SearchUtilityService} from '../../../../services/search-utility.service';
import {UtilService} from '../../../../services/util.service';
import {SidePanelService} from '../../../../services/side-panel.service';
import {ServiceRequest} from '../../../../models/service-request.model';
import {ServiceRequestSearchCriteria} from '../../models/service-request-search-criteria.model';
import {ServiceRequestSearchScope} from '../../models/service-request-search-scope.model';

@Component({
  selector: 'lc-service-request-search',
  templateUrl: './service-request-search.component.html'
})
export class ServiceRequestSearchComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('isOpenFilter', {static: true})
  public isOpenFilter: LcYesNoFilterComponent;
  @ViewChild('surveyCompletedFilter', {static: true})
  public surveyCompletedFilter: LcYesNoFilterComponent;
  public searchOptionsCollapsed: boolean = false;
  public isSearchLoading: boolean;
  public MY_REQUESTS: ServiceRequestSearchScope = ServiceRequestSearchScope.USER;
  public MY_ORGS_REQUESTS: ServiceRequestSearchScope = ServiceRequestSearchScope.ORG;
  public activeFilter: ServiceRequestSearchScope = this.MY_REQUESTS;

  public displayServiceRequests: ServiceRequest[] = [];
  @ViewChild('serviceRequestsDataWrapper', {static: true})
  public serviceRequestsDataWrapper: LcDataWrapperComponent;
  public serviceRequestsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'serviceRequestsDataWrapper',
    title: 'Service Requests',
    sortSettings: {
      defaultSortField: 'requestDateDisplay',
      sortDirection: '-'
    },
    dataFields: [
      {name: 'workOrderNumber', label: 'Service Request #', sortable: true, filterable: true},
      {name: 'requestDateDisplay', label: 'Request Date', sortable: true, filterable: true},
      {name: 'priorityGroupRef.name', label: 'Priority', sortable: true, filterable: true},
      {name: 'siteRef.name', label: 'Site Name', sortable: true, filterable: true},
      {name: 'facilityRef.name', label: 'Facility Name', sortable: true, filterable: true},
      {name: 'facilityRef.facilityNumber', label: 'Facility Number', sortable: true, filterable: true},
      {name: 'requesterName', label: 'Requester', sortable: true, filterable: true},
      {name: 'subject', label: 'Subject', sortable: true, filterable: true},
      {name: 'statusDisplay', label: 'Status', sortable: true, filterable: true},
      {name: 'workflowState.currentStep.previousActionName', label: 'Last Action', sortable: true, filterable: true},
      {name: 'isSurveyCompletedDisplay', label: 'Survey Completed', sortable: true, filterable: true}
    ],
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 25
    }
  };
  public serviceRequestsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  constructor(private datePipe: DmlesDatePipe,
              private lcDataWrapperHelperService: LcDataWrapperHelperService,
              private logger: LoggerService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              public serviceRequestService: ServiceRequestService,
              public searchUtilityService: SearchUtilityService,
              private utilService: UtilService,
              public sidePanelService: SidePanelService) {
  }

  public ngOnInit(): void {
    this.onSearch();
    this.subscribeToRefresh();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onSearch(): void {
    this.isSearchLoading = true;
    const searchCriteria = this.buildSearchCriteria();
    this.serviceRequestService.getServiceRequests(searchCriteria).pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isSearchLoading = false)
    ).subscribe(serviceRequests => {
      this.serviceRequestsDataWrapper.populateDataList(this.mapExtraFieldsForExport(serviceRequests));
    });
  }

  private buildSearchCriteria(): ServiceRequestSearchCriteria {
    const searchCriteria = new ServiceRequestSearchCriteria();
    searchCriteria.closed = this.isOpenFilter.isAllSelected() ? null : this.isOpenFilter.isNoSelected();
    searchCriteria.isSurveyCompleted = this.surveyCompletedFilter.isYesSelected() ? true : this.surveyCompletedFilter.isNoSelected() ? false : null;
    searchCriteria.searchScope = this.activeFilter;
    return searchCriteria;
  }

  private subscribeToRefresh(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.serviceRequestService.refreshServiceRequests$,
      this.onSearch.bind(this));
  }

  public trackById(index: number, serviceRequest: ServiceRequest): string {
    return serviceRequest.id;
  }

  public onServiceRequestClicked($event, serviceRequestId: string): void {
    $event.preventDefault();
    this.serviceRequestService.findById(serviceRequestId).pipe(
      takeUntil(this.destroy$)
    ).subscribe(serviceRequest => {
      this.serviceRequestService.currentServiceRequest = serviceRequest;
      this.navigationService.navigateToState(RouteConstants.SERVICE_REQUEST_DETAILS);
    });
  }

  public toggleSearchOptionsPanel(): void {
    this.searchOptionsCollapsed = !this.searchOptionsCollapsed;
  }

  public onCreateServiceRequest(): void {
    this.navigationService.navigateToState(RouteConstants.SERVICE_REQUEST_NEW);
  }

  public onFilterClick(filter: ServiceRequestSearchScope): void {
    this.activeFilter = filter;
    this.onSearch();
  }

  private mapExtraFieldsForExport(serviceRequests: ServiceRequest[]) {
    return serviceRequests.map(serviceRequest => {
      return {
        ...serviceRequest,
        requestDateDisplay: this.utilService.isNullOrEmpty(serviceRequest.requestDate) ? '' : this.datePipe.transform(serviceRequest.requestDate),
        statusDisplay: (serviceRequest.isRequestCancelPending ? 'Cancel Requested' : serviceRequest.workflowState && serviceRequest.workflowState.currentStep.name),
        isSurveyCompletedDisplay: serviceRequest.isSurveyCompleted ? 'Yes' : 'No'
      };
    });

  }
}
