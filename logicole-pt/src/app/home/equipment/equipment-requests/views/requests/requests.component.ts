import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {CurrentUserProfile} from '@lc-app-models';
import {EquipmentRequestSummary} from '../../models/equipment-request-summary.model';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {PermissionService} from '../../../../../services/permission.service';
import {RequestApiService} from '../../services/request-api.service';
import {RequestService} from '../../services/request.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-requests',
  templateUrl: './requests.component.html'
})
export class RequestsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  private currentUser: CurrentUserProfile = new CurrentUserProfile();

  public MY_REQUESTS: string = 'myRequests';
  public REQUESTS_ACTION: string = 'myActionRequired';
  public MY_ORGS_REQUESTS: string = 'myOrgRequests';
  public AGENCY_REQUESTS: string = 'agencyRequests';
  public REVIEW_BELOW: string = 'reviewBelow';
  public REVIEW_HERE: string = 'reviewHere';
  public REVIEW_ABOVE: string = 'reviewAbove';
  public REVIEW_ALL: string = 'reviewAll';
  public SITE_NODE_TYPE_ID: string = '58efd83044c0a5e103d6f53f';
  private AGENCY_NODE_TYPE_ID: string = '58efd61944c0a5e103d6f362';

  public activeRequestsData: EquipmentRequestSummary[] = [];
  public historicalRequestsData: EquipmentRequestSummary[] = [];

  @ViewChild('activeRequestsWrapper', { static: true })
  public activeRequestsWrapperComponent: LcDataWrapperComponent;
  public activeRequestWrapperSettings: LcDataWrapperSettings = {
    id: 'activeRequestsWrapper',
    title: 'Active Requests',
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 25
    },
    sortSettings: {
      sortFields: [
        {label: 'Title', name: 'title'},
        {label: 'Device Code', name: 'deviceCode'},
        {label: 'Nomenclature', name: 'nomenclature'},
        {label: 'Number', name: 'reqNumber'},
        {label: 'Quantity', name: 'quantity'},
        {label: 'Total', name: 'total'},
        {label: 'Status', name: 'status'},
        {label: 'Review Status', name: 'reviewStatus'},
        {label: 'Submission Date', name: 'submissionDate'},
        {label: 'Customer', name: 'customer'},
        {label: 'Organization', name: 'submittedByOrg'},
        {label: 'Reviewing Org', name: 'reviewerOrg'},
        {label: 'Updated Date', name: 'updatedDate'}
      ],
      defaultSortField: 'submissionDate',
      sortDirection: '-'
    },
    filterSettings: {
      fields: ['title', 'deviceCode', 'nomenclature', 'reqNumber', 'total', 'status', 'reviewStatus', 'submissionDate', 'customer', 'submittedByOrg', 'reviewerOrg', 'updatedDate'],
      placeholder: 'Filter...'
    },
    exportSettings: {
      columns: [
        {header: 'Title', fieldName: 'title'},
        {header: 'Device Code', fieldName: 'deviceCode'},
        {header: 'Nomenclature', fieldName: 'nomenclature'},
        {header: 'Number', fieldName: 'reqNumber'},
        {header: 'Quantity', fieldName: 'quantity'},
        {header: 'Total', fieldName: 'total'},
        {header: 'Status', fieldName: 'status'},
        {header: 'Review Status', fieldName: 'reviewStatus'},
        {header: 'Submission Date', fieldName: 'submissionDate'},
        {header: 'Customer', fieldName: 'customer'},
        {header: 'Organization', fieldName: 'submittedByOrg'},
        {header: 'Reviewing Org', fieldName: 'reviewerOrg'},
        {header: 'Updated Date', fieldName: 'updatedDate'}
      ],
      fileName: 'activeEquipmentRequests',
      generateHeaders: true,
      exportAsExcelCsv: false,
    }
  };

  @ViewChild('historicalRequestsWrapper', { static: true })
  public historicalRequestsWrapperComponent: LcDataWrapperComponent;
  public historicalRequestWrapperSettings: LcDataWrapperSettings = {
    id: 'historicalRequestsWrapper',
    title: 'Historical Requests',
    showRefresh: true,
    paginationSettings: {
      itemsPerPage: 25
    },
    sortSettings: {
      sortFields: [
        {label: 'Title', name: 'title'},
        {label: 'Device Code', name: 'deviceCode'},
        {label: 'Nomenclature', name: 'nomenclature'},
        {label: 'Number', name: 'reqNumber'},
        {label: 'Quantity', name: 'quantity'},
        {label: 'Total', name: 'total'},
        {label: 'Status', name: 'status'},
        {label: 'Review Status', name: 'reviewStatus'},
        {label: 'Submission Date', name: 'submissionDate'},
        {label: 'Customer', name: 'customer'},
        {label: 'Organization', name: 'submittedByOrg'},
        {label: 'Final Review By', name: 'reviewerOrg'},
        {label: 'Final Update', name: 'updatedDate'},
        {label: 'DMLSS Status', name: 'dmlssStatus'}
      ],
      defaultSortField: 'updatedDate',
      sortDirection: '-'
    },
    filterSettings: {
      fields: ['title', 'deviceCode', 'nomenclature', 'reqNumber', 'total', 'status', 'reviewStatus', 'submissionDate', 'customer', 'submittedByOrg', 'reviewerOrg', 'updatedDate', 'dmlssStatus'],
      placeholder: 'Filter...'
    },
    exportSettings: {
      columns: [
        {header: 'Title', fieldName: 'title'},
        {header: 'Device Code', fieldName: 'deviceCode'},
        {header: 'Nomenclature', fieldName: 'nomenclature'},
        {header: 'Number', fieldName: 'reqNumber'},
        {header: 'Quantity', fieldName: 'quantity'},
        {header: 'Total', fieldName: 'total'},
        {header: 'Status', fieldName: 'status'},
        {header: 'Review Status', fieldName: 'reviewStatus'},
        {header: 'Submission Date', fieldName: 'submissionDate'},
        {header: 'Customer', fieldName: 'customer'},
        {header: 'Organization', fieldName: 'submittedByOrg'},
        {header: 'Final Review By', fieldName: 'reviewerOrg'},
        {header: 'Final Update', fieldName: 'updatedDate'},
        {header: 'DMLSS Status', fieldName: 'dmlssStatus'}
      ],
      fileName: 'historicalEquipmentRequests',
      generateHeaders: true,
      exportAsExcelCsv: false,
    }
  };

  constructor(private logger: LoggerService,
              private loginService: LoginService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private requestApiService: RequestApiService,
              public requestService: RequestService,
              private utilService: UtilService) {
    this.currentUser = this.loginService.getCurrentUser();
  }

  public ngOnInit(): void {
    this.requestService.determineUserPermissions();
    this.initFilter();
    this.loadRequestData();
    this.subscribeToRequestDataRefresh();
  }

  public subscribeToRequestDataRefresh(): void {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.requestService.refreshRequestData$,
      this.loadRequestData.bind(this)
    );
  }

  private initFilter(): void {
    this.requestService.activeFilter = '';
    if (this.requestService.hasCreateEquipRequests) {
      this.requestService.activeFilter = this.MY_REQUESTS;
    } else if (this.requestService.hasReviewPermission ||
      (this.requestService.hasReadEquipRequests && this.SITE_NODE_TYPE_ID !== this.currentUser.profile.nodeTypeRef.id)) {
      this.requestService.activeFilter = this.REVIEW_HERE;
    } else if (this.requestService.hasReadEquipRequests) {
      this.requestService.activeFilter = this.MY_ORGS_REQUESTS;
    }
  }

  private loadRequestData(): void {
    this.loadActiveRequests();
    this.loadHistoricalRequests();
  }

  public loadActiveRequests(): void {
    this.requestApiService.getEquipmentRequests(this.requestService.activeFilter)
      .pipe(takeUntil(this.destroy$))
      .subscribe(requestTable => {
      this.activeRequestsData = requestTable;
      this.activeRequestsWrapperComponent.populateDataList(this.activeRequestsData);
    });
  }

  public loadHistoricalRequests(): void {
    this.requestApiService.getHistoricalEquipmentRequests(this.requestService.activeFilter)
      .pipe(takeUntil(this.destroy$))
      .subscribe(requestTables => {
      this.historicalRequestsData = requestTables;
      this.historicalRequestsWrapperComponent.populateDataList(this.historicalRequestsData);
    });
  }

  public createNewRequest(): void {
    this.requestService.clearWorkflow();
    this.requestService.startNewEquipmentRequest();
    this.navigationService.navigateTo(RouteConstants.EQUIPMENT_REQUEST);
  }

  public onFilterClick(filter: string): void {
    this.requestService.activeFilter = filter;
    this.loadRequestData();
  }

  public showCreateRequests(): boolean {
    return this.requestService.hasCreateEquipRequests;
  }

  public showMyActionRequired(): boolean {
    return (this.requestService.hasReviewPermission || this.requestService.hasCreateEquipRequests);
  }

  public showMyOrgsRequests(): boolean {
    return this.requestService.hasCreateEquipRequests ||
      (this.requestService.hasReadEquipRequests && this.SITE_NODE_TYPE_ID === this.currentUser.profile.nodeTypeRef.id);
  }

  public showReview(): boolean {
    return this.requestService.hasReviewPermission || this.requestService.hasReadEquipRequests;
  }

  public showAboveReview(): boolean {
    return this.AGENCY_NODE_TYPE_ID !== this.currentUser.profile.nodeTypeRef.id &&
      (this.requestService.hasReviewPermission || this.requestService.hasReadEquipRequests);
  }

  public showAllReview(): boolean {
    return this.requestService.hasReadEquipRequests || this.requestService.hasReviewPermission;
  }

  public showBelowReview(): boolean {
    return this.SITE_NODE_TYPE_ID !== this.currentUser.profile.nodeTypeRef.id &&
      (this.requestService.hasReadEquipRequests || this.requestService.hasReviewPermission);
  }

  public viewRequest(rowData: EquipmentRequestSummary): void {
    this.requestService.clearWorkflow();
    this.navigationService.navigateToState(RouteConstants.LOADING).then(() => {
      this.requestApiService.getEquipmentRequest(rowData.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe(equipmentRequest => {
        this.requestService.request = equipmentRequest;
        if (this.requestService.request.workflowProcessingRef.id) {
          this.requestService.loadWorkflowProcessing(this.requestService.request.workflowProcessingRef.id)
            .pipe(takeUntil(this.destroy$))
            .subscribe(() => {
            this.requestService.loadWorkflowDefinition(this.requestService.workflowProcessing.workflowDefinitionRef.id)
              .pipe(takeUntil(this.destroy$))
              .subscribe(() => {
              this.requestService.determineIfRequestIsAtUsersLevel();
              this.requestService.progressBarElementWidth = {'width': 100 / this.requestService.workflowDefinition.levelDefinitions.length + '%'};

              this.requestApiService.buildReviews(this.requestService.request.id)
                .pipe(takeUntil(this.destroy$))
                .subscribe(reviews => {
                const currentLevelId = this.requestService.workflowProcessing.currentLevelId;
                this.requestService.workflowProcessing.levels.find(level => level.levelId === currentLevelId).reviews = reviews;
                this.requestService.commentToBeAdded = '';
                if (!this.requestService.workflowProcessing.isCompleted) {
                  this.requestService.loadRequestCompletionOptions()
                    .pipe(takeUntil(this.destroy$))
                    .subscribe(() => {
                    this.goToRequest();
                  });
                } else {
                  this.goToRequest();
                }
              });
            });
            this.requestService.getWorkflowSmeReviewSummaryList(this.requestService.request.id);
          });
        } else {
          this.goToRequest();
        }
      });
    });
  }

  private goToRequest(): void {
    const params = { referer: RouteConstants.EQUIPMENT_REQUESTS };
    this.navigationService.navigateToStateWithDataParameters(RouteConstants.EQUIPMENT_REQUEST, params);
  }

  public activeDataUpdated(records: any): void {
    this.activeRequestsData = records.length ? records : [];
  }

  public historicalDataUpdated(records: any): void {
    this.historicalRequestsData = records.length ? records : [];
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

}
