import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {RouteConstants} from '@lc-constants/*';
import {ManufacturerRequest} from '../../models/manufacturer-request.model';
import {ClassificationRequestService} from '../../services/classification-request.service';
import {UtilService} from '../../../../../services/util.service';
import {finalize, map, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {ClassificationRequestApiService} from '../../services/classification-request-api.service';
import {DatePipe} from '@angular/common';
import {ClassificationRequestStatus} from '../../models/classification-request-status.enum';
import {NomenclatureRequest} from '../../models/nomenclature-request.model';

@Component({
  selector: 'lc-classification-requests',
  templateUrl: './classification-requests.component.html'
})
export class ClassificationRequestsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isLoadingActiveNomenclatures: boolean = false;
  public isLoadingHistoricalNomenclatures: boolean = false;
  public isLoadingActiveManufacturers: boolean = false;
  public isLoadingHistoricalManufacturers: boolean = false;

  public activeFilter: string;

  public ALL_REQUESTS: string = 'allRequests';
  public MY_REQUESTS: string = 'myRequests';
  public REQUESTS_ACTION: string = 'myActionRequired';
  public MY_ORG_REQUESTS: string = 'myOrgRequests';

  public activeNomenclatureRequests: Array<NomenclatureRequest> = [];
  public displayActiveNomenclatureRequests: Array<NomenclatureRequest> = [];
  public historicalNomenclatureRequests: Array<NomenclatureRequest> = [];
  public displayHistoricalNomenclatureRequests: Array<NomenclatureRequest> = [];

  public activeManufacturerRequests: Array<ManufacturerRequest> = [];
  public displayActiveManufacturerRequests: Array<ManufacturerRequest> = [];
  public historicalManufacturerRequests: Array<ManufacturerRequest> = [];
  public displayHistoricalManufacturerRequests: Array<ManufacturerRequest> = [];

  @ViewChild('activeNomenclatureRequestsWrapper')
  public activeNomenclatureRequestsWrapperComponent: LcDataWrapperComponent;
  public activeNomenclatureRequestWrapperSettings: LcDataWrapperSettings = {
    id: 'activeNomenclatureRequestsWrapper',
    title: 'Active Nomenclature Requests',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 10},
    headerButtons: [],
    dataFields: [
      {name: 'nomenclatureCode', label: 'Nomenclature Code', sortable: true, filterable: true, exportable: true},
      {name: 'nomenclatureText', label: 'Equipment Nomenclature', sortable: true, filterable: true, exportable: true},
      {name: 'nomenclatureClassNameFormatted', label: 'Nomenclature Class', sortable: true, filterable: true, exportable: true},
      {name: 'isMaintenanceRequiredDisplay', label: 'Maintenance Required', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true},
      {name: 'enteredBy.fullName', label: 'Requested By', sortable: true, filterable: true, exportable: true},
      {name: 'enteredDateTime', label: 'Requested Date', sortable: true, filterable: true, exportable: true},
      {name: 'status', label: 'Status', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      defaultSortField: 'enteredDateTime',
      sortDirection: '-'
    },
    exportSettings: {
      columns: [
        {header: 'Nomenclature Code', fieldName: 'nomenclatureCode'},
        {header: 'Equipment Nomenclature', fieldName: 'nomenclatureText'},
        {header: 'Nomenclature Class', fieldName: 'nomenclatureClassNameFormatted'},
        {header: 'Maintenance Required', fieldName: 'isMaintenanceRequiredDisplay'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'},
        {header: 'Requested By', fieldName: 'enteredBy.fullName'},
        {header: 'Requested Date', fieldName: 'enteredDateTimeFormatForCsv'},
        {header: 'Status', fieldName: 'status'}
      ],
      fileName: 'activeNomenclatureRequests',
      generateHeaders: true,
      exportAsExcelCsv: false,
    }
  };

  @ViewChild('historicalNomenclatureRequestsWrapper')
  public historicalNomenclatureRequestsWrapperComponent: LcDataWrapperComponent;
  public historicalNomenclatureRequestWrapperSettings: LcDataWrapperSettings = {
    id: 'historicalNomenclatureRequestsWrapper',
    title: 'Historical Nomenclature Requests',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 10},
    dataFields: [
      {name: 'nomenclatureCode', label: 'Nomenclature Code', sortable: true, filterable: true, exportable: true},
      {name: 'nomenclatureText', label: 'Equipment Nomenclature', sortable: true, filterable: true, exportable: true},
      {name: 'nomenclatureClassNameFormatted', label: 'Nomenclature Class', sortable: true, filterable: true, exportable: true},
      {name: 'isMaintenanceRequiredDisplay', label: 'Maintenance Required', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true},
      {name: 'enteredBy.fullName', label: 'Requested By', sortable: true, filterable: true, exportable: true},
      {name: 'reviewedBy.fullName', label: 'Reviewed By', sortable: true, filterable: true, exportable: true},
      {name: 'reviewedDateTime', label: 'Reviewed Date', sortable: true, filterable: true, exportable: true},
      {name: 'status', label: 'Status', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Nomenclature Code', fieldName: 'nomenclatureCode'},
        {header: 'Equipment Nomenclature', fieldName: 'nomenclatureText'},
        {header: 'Nomenclature Class', fieldName: 'nomenclatureClassNameFormatted'},
        {header: 'Maintenance Required', fieldName: 'isMaintenanceRequiredDisplay'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'},
        {header: 'Requested By', fieldName: 'enteredBy.fullName'},
        {header: 'Reviewed By', fieldName: 'reviewedBy.fullName'},
        {header: 'Reviewed Date', fieldName: 'reviewedDateTimeFormatForCsv'},
        {header: 'Status', fieldName: 'status'}
      ],
      fileName: 'historicalNomenclatureRequests',
      generateHeaders: true,
      exportAsExcelCsv: false,
    }
  };

  @ViewChild('activeManufacturerRequestsWrapper')
  public activeManufacturerRequestsWrapperComponent: LcDataWrapperComponent;
  public activeManufacturerRequestWrapperSettings: LcDataWrapperSettings = {
    id: 'activeManufacturerRequestsWrapper',
    title: 'Active Manufacturer Requests',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 10},
    dataFields: [
      {name: 'manufacturerName', label: 'Manufacturer Name', sortable: true, filterable: true, exportable: true},
      {name: 'manufacturerCode', label: 'Manufacturer Code', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true},
      {name: 'enteredBy.fullName', label: 'Requested By', sortable: true, filterable: true, exportable: true},
      {name: 'enteredDateTime', label: 'Requested Date', sortable: true, filterable: true, exportable: true},
      {name: 'status', label: 'Status', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      defaultSortField: 'enteredDateTime',
      sortDirection: '-'
    },
    exportSettings: {
      columns: [
        {header: 'Manufacturer Name', fieldName: 'manufacturerName'},
        {header: 'Manufacturer Code', fieldName: 'manufacturerCode'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'},
        {header: 'Requested By', fieldName: 'enteredBy.fullName'},
        {header: 'Requested Date', fieldName: 'enteredDateTimeFormatForCsv'},
        {header: 'Status', fieldName: 'status'}
      ],
      fileName: 'activeManufacturerRequests',
      generateHeaders: true,
      exportAsExcelCsv: false,
    }
  };

  @ViewChild('historicalManufacturerRequestsWrapper')
  public historicalManufacturerRequestsWrapperComponent: LcDataWrapperComponent;
  public historicalManufacturerRequestWrapperSettings: LcDataWrapperSettings = {
    id: 'historicalManufacturerRequestsWrapper',
    title: 'Historical Manufacturer Requests',
    showRefresh: true,
    paginationSettings: {itemsPerPage: 10},
    dataFields: [
      {name: 'manufacturerName', label: 'Manufacturer Name', sortable: true, filterable: true, exportable: true},
      {name: 'manufacturerCode', label: 'Manufacturer Code', sortable: true, filterable: true, exportable: true},
      {name: 'managedByNodeRef.name', label: 'Managed By', sortable: true, filterable: true, exportable: true},
      {name: 'enteredBy.fullName', label: 'Requested By', sortable: true, filterable: true, exportable: true},
      {name: 'reviewedBy.fullName', label: 'Reviewed By', sortable: true, filterable: true, exportable: true},
      {name: 'reviewedDateTime', label: 'Reviewed Date', sortable: true, filterable: true, exportable: true},
      {name: 'status', label: 'Status', sortable: true, filterable: true, exportable: true}
    ],
    exportSettings: {
      columns: [
        {header: 'Manufacturer Name', fieldName: 'manufacturerName'},
        {header: 'Manufacturer Code', fieldName: 'manufacturerCode'},
        {header: 'Managed By', fieldName: 'managedByNodeRef.name'},
        {header: 'Requested By', fieldName: 'enteredBy.fullName'},
        {header: 'Reviewed By', fieldName: 'reviewedBy.fullName'},
        {header: 'Reviewed Date', fieldName: 'reviewedDateTimeFormatForCsv'},
        {header: 'Status', fieldName: 'status'}
      ],
      fileName: 'historicalManufacturerRequests',
      generateHeaders: true,
      exportAsExcelCsv: false,
    }
  };

  constructor(private navigationService: StateNavigationService,
              private utilService: UtilService,
              private datePipe: DatePipe,
              private classificationRequestApiService: ClassificationRequestApiService,
              public classificationRequestService: ClassificationRequestService) { }

  public ngOnInit() {
    this.classificationRequestService.checkClassificationRequestCreatePermissions();
    this.classificationRequestService.checkClassificationRequestReviewPermissions();
    this.initFilter();
    this.loadRequests();
    this.subscribeToRefresh();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private subscribeToRefresh(): void {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.classificationRequestService.refreshActiveNomenclatureReviewsSearch$,
      this.loadActiveNomenclatureRequests.bind(this)
    );

    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.classificationRequestService.refreshHistoricalNomenclatureReviewsSearch$,
      this.loadHistoricalNomenclatureRequests.bind(this)
    );

    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.classificationRequestService.refreshActiveManufacturerReviewsSearch$,
      this.loadActiveManufacturerRequests.bind(this)
    );

    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.classificationRequestService.refreshHistoricalManufacturerReviewsSearch$,
      this.loadHistoricalManufacturerRequests.bind(this)
    );
  }

  public loadRequests(): void {
    this.loadManufacturerRequests();
    this.loadNomenclatureRequests();
  }

  public loadManufacturerRequests(): void {
    this.loadActiveManufacturerRequests();
    this.loadHistoricalManufacturerRequests();
  }

  public loadNomenclatureRequests(): void {
    this.loadActiveNomenclatureRequests();
    this.loadHistoricalNomenclatureRequests();
  }

  public loadActiveManufacturerRequests(): void {
    let type: string = '';
    this.isLoadingActiveManufacturers = true;

    if (this.classificationRequestService.isRequestor) {
      type = 'Requestor';
    } else if (this.classificationRequestService.isReviewer) {
      type = 'Reviewer';
    }

    this.classificationRequestApiService.getAllOutstandingManufacturerRequests(this.activeFilter, type)
      .pipe(takeUntil(this.destroy$), finalize(() => this.isLoadingActiveManufacturers = false))
      .subscribe(manufacturers => {
        for (const manufacturer of manufacturers) {
          manufacturer.enteredDateTimFormatForCsv = !this.utilService.isNullOrEmpty(manufacturer.enteredDateTime)
            ? new Date(manufacturer.enteredDateTime).toString() : null;
        }
        this.activeManufacturerRequests = manufacturers;

        if (this.activeManufacturerRequestsWrapperComponent) {
          this.activeManufacturerRequestsWrapperComponent.populateDataList(this.activeManufacturerRequests);
        }
      });
  }

  public loadActiveNomenclatureRequests(): void {
    let type: string = '';
    this.isLoadingActiveNomenclatures = true;

    if (this.classificationRequestService.isRequestor) {
      type = 'Requestor';
    } else if (this.classificationRequestService.isReviewer) {
      type = 'Reviewer';
    }

    this.classificationRequestApiService.getAllOutstandingNomenclatureRequests(this.activeFilter, type)
      .pipe(takeUntil(this.destroy$), finalize(() => this.isLoadingActiveNomenclatures = false))
      .subscribe(nomenclatures => {
      for (const nomenclature of nomenclatures) {
        nomenclature.enteredDateTimeFormatForCsv = !this.utilService.isNullOrEmpty(nomenclature.enteredDateTime)
          ? new Date(nomenclature.enteredDateTime).toString() : null;

        nomenclature.isMaintenanceRequired ? nomenclature.isMaintenanceRequiredDisplay = 'Yes' : nomenclature.isMaintenanceRequiredDisplay = 'No';

        if (nomenclature.nomenclatureClassNameRef && nomenclature.nomenclatureClassNameRef.id) {
          nomenclature.nomenclatureClassNameFormatted = nomenclature.nomenclatureClassNameRef.code + ' - ' + nomenclature.nomenclatureClassNameRef.text;
        } else {
          nomenclature.nomenclatureClassNameFormatted = '';
        }
      }
      this.activeNomenclatureRequests = nomenclatures;

      if (this.activeNomenclatureRequestsWrapperComponent) {
        this.activeNomenclatureRequestsWrapperComponent.populateDataList(this.activeNomenclatureRequests);
      }
    });
  }

  public loadHistoricalManufacturerRequests(): void {
    this.isLoadingHistoricalManufacturers = true;
    this.classificationRequestApiService.getAllHistoricalManufacturerRequests(this.activeFilter)
      .pipe(takeUntil(this.destroy$), finalize(() => this.isLoadingHistoricalManufacturers = false))
      .subscribe(manufacturers => {
        for (const manufacturer of manufacturers) {
          manufacturer.reviewedDateTimeFormatForCsv = !this.utilService.isNullOrEmpty(manufacturer.reviewedDateTime)
            ? new Date(manufacturer.reviewedDateTime).toString() : null;

        }
        this.historicalManufacturerRequests = manufacturers;
        if (this.historicalManufacturerRequestsWrapperComponent) {
          this.historicalManufacturerRequestsWrapperComponent.populateDataList(this.historicalManufacturerRequests);
        }
      });
  }

  public loadHistoricalNomenclatureRequests(): void {
    this.isLoadingHistoricalNomenclatures = true;
    this.classificationRequestApiService.getAllHistoricalNomenclatureRequests(this.activeFilter)
      .pipe(takeUntil(this.destroy$), finalize(() => this.isLoadingHistoricalNomenclatures = false))
      .subscribe(nomenclatures => {
        for (const nomenclature of nomenclatures) {
          nomenclature.reviewedDateTimeFormatForCsv = !this.utilService.isNullOrEmpty(nomenclature.reviewedDateTime)
            ? new Date(nomenclature.reviewedDateTime).toString() : null;

          nomenclature.isMaintenanceRequired ? nomenclature.isMaintenanceRequiredDisplay = 'Yes' : nomenclature.isMaintenanceRequiredDisplay = 'No';

          if (nomenclature.nomenclatureClassNameRef && nomenclature.nomenclatureClassNameRef.id) {
            nomenclature.nomenclatureClassNameFormatted = nomenclature.nomenclatureClassNameRef.code + ' - ' + nomenclature.nomenclatureClassNameRef.text;
          } else {
            nomenclature.nomenclatureClassNameFormatted = '';
          }
        }
        this.historicalNomenclatureRequests = nomenclatures;
        if (this.historicalNomenclatureRequestsWrapperComponent) {
          this.historicalNomenclatureRequestsWrapperComponent.populateDataList(this.historicalNomenclatureRequests);
        }
      });
  }

  public createNewRequest(): void {
    this.navigationService.navigateTo(RouteConstants.EQUIPMENT_NEW_CLASSIFICATION_REQUEST);
  }

  public viewNomenclatureRequest(rowData: NomenclatureRequest): void {
    this.classificationRequestApiService.getNomenclatureRequestById(rowData.id)
      .pipe(
        takeUntil(this.destroy$),
        map((data: NomenclatureRequest) => new NomenclatureRequest(data))
      )
      .subscribe((data: NomenclatureRequest) => {
        this.classificationRequestService.setSelectedNomenclatureRequest(data);
        this.navigationService.navigateTo(RouteConstants.EQUIPMENT_NOMENCLATURE_REQUEST_MANAGEMENT);
      });
  }

  public viewManufacturerRequest(rowData: ManufacturerRequest): void {
    this.classificationRequestApiService.getManufacturerRequestById(rowData.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe((data) => {
        this.classificationRequestService.setSelectedManufacturerRequest(data);
        this.navigationService.navigateTo(RouteConstants.EQUIPMENT_MANUFACTURER_REQUEST_MANAGEMENT);
      });
  }

  public getStatusClass(status: string): string {
    let statusClass: string = '';

    if (!this.utilService.isNullOrUndefined(status)) {
      if (status === ClassificationRequestStatus.ACCEPTED) {
        statusClass = 'text-success';
      } else if (status === ClassificationRequestStatus.REJECTED || status === ClassificationRequestStatus.CANCELLED) {
        statusClass = 'text-danger';
      } else {
        statusClass = '';
      }
    }

    return statusClass;
  }

  public onFilterClick(filter: string): void {
    this.activeFilter = filter;
    this.loadRequests();
  }

  public trackByActiveNomenclatureId(index: number, record: NomenclatureRequest) {
    return record.id;
  }

  public trackByHistoricalNomenclatureId(index: number, record: NomenclatureRequest) {
    return record.id;
  }

  public trackByActiveManufacturerId(index: number, record: ManufacturerRequest) {
    return record.id;
  }

  public trackByHistoricalManufacturerId(index: number, record: ManufacturerRequest) {
    return record.id;
  }

  private initFilter(): void {
    this.activeFilter = '';

    if (this.classificationRequestService.isRequestor) {
      this.activeFilter = this.MY_REQUESTS;
    } else if (this.classificationRequestService.isReviewer) {
      this.activeFilter = '';
    }
  }
}
