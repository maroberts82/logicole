import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {takeUntil} from 'rxjs/operators';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {SpaceService} from '../../../services/space.service';
import {RoomSummary} from '../../models/room-summary.model';
import {UtilService} from '../../../../../services/util.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-space-reports',
  templateUrl: './space-reports.component.html'
})
export class SpaceReportsComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public reportRoomSummaries: Array<RoomSummary> = [];
  public isLoading: boolean = false;
  public reportLabel: string = '';
  public expiringInDays: number = 90;

  @ViewChild('spaceReportsDataWrapper', {static: true}) public spaceReportsDataWrapper: LcDataWrapperComponent;
  public spaceReportsDataSettings: LcDataWrapperSettings = {
    id: 'spaceReportsDataWrapper',
    title: 'Space Information',
    dataFields: [
      {name: 'roomNumber', label: 'Room Number', sortable: true, filterable: true, exportable: true},
      {name: 'siteName', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityName', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityNumber', label: 'Facility Number', sortable: true, filterable: true, exportable: true},
      {name: 'floorNumber', label: 'Floor Number', sortable: true, filterable: true, exportable: true},
      {name: 'zoneRefName', label: 'Zone', sortable: true, filterable: true, exportable: true},
      {name: 'roomName', label: 'Name', sortable: true, filterable: true, exportable: true},
      {name: 'roomType', label: 'Current Type', sortable: true, filterable: true, exportable: true},
      {name: 'localRoomNumber', label: 'Local Number', sortable: true, filterable: true, exportable: true},
      {name: 'primaryRoomSize', label: 'Size (Primary)', sortable: true, filterable: true, exportable: true},
      {name: 'primaryOrganizationName', label: 'Service (Primary)', sortable: true, filterable: true, exportable: true},
      {name: 'dmisName', label: 'DMIS ID - Name', sortable: true, filterable: true, exportable: true},
      {name: 'lastAuditDate', label: 'Last Audited', sortable: true, filterable: true, exportable: true, dataType: 'date'},
      {name: 'lastAuditBy', label: 'Last Audit By', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: true,
    headerButtons: [],
    exportSettings: {
      generateHeaders: true,
      fileName: 'rooms',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 200
    },
    isInnerObject: true
  };

  public spaceReportsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  constructor(public spaceService: SpaceService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    if (this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_VIEW) && !this.utilService.isNullOrEmpty(this.spaceService.dashboardSelection)) {
      this.utilService.subscribeToRefresh(
        this.destroy$,
        this.spaceService.refreshSpaceManagementDataRequired$,
        this.loadReport.bind(this)
      );
      this.loadReport();
    } else {
      this.navigationService.navigateTo(RouteConstants.MY_DASHBOARD);
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadReport(): void {
    this.isLoading = true;
    this.reportRoomSummaries = [];
    let startDate: Date;
    let endDate: Date;
    const currentDate: Date = new Date();

    switch (this.spaceService.dashboardSelection) {
      case 'Audits Overdue':
        this.reportLabel = 'Overdue Audits';
        endDate = new Date(currentDate.setFullYear(currentDate.getFullYear() - 1));
        break;
      case 'Audits Expiring':
        this.reportLabel = `Audits Expiring in ${this.expiringInDays} Days`;
        startDate = new Date(currentDate.setFullYear(currentDate.getFullYear() - 1));
        endDate = new Date(startDate);
        endDate.setDate(endDate.getDate() + this.expiringInDays);
        break;
    }

    this.spaceService.getRoomSummariesByAuditDateRange(startDate, endDate)
      .pipe(takeUntil(this.destroy$))
      .subscribe(response => {
          this.reportRoomSummaries = response;
          this.populateDataWrapper();
          this.isLoading = false;
        }
      );
  }

  public trackActiveRoomSummary(index: number, roomSummary: RoomSummary) {
    return roomSummary.id;
  }

  public dataDisplayUpdated(data: RoomSummary[]): void {
    if (data && data.length > 0) {
      this.reportRoomSummaries = data || [];
    }
  }

  public populateDataWrapper() {
    this.spaceReportsDataWrapper.populateDataList(this.reportRoomSummaries);
  }

  public goBack(): void {
    this.navigationService.back();
  }

  public onRefresh() {
    this.loadReport();
  }

  public goToRoom(roomSummary: RoomSummary) {
    this.spaceService.retrieveRoom(roomSummary, true, RouteConstants.REAL_PROPERTY_SPACE_REPORTS_VIEW);
  }
}
