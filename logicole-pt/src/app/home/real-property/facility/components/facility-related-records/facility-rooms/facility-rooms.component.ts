import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../../services/util.service';
import {SpaceBulkUpdateService} from '../../../../services/space-bulk-update.service';
import {FacilityService} from '../../../../services/facility.service';
import {SpaceService} from '../../../../services/space.service';
import {SpaceApiService} from '../../../../services/space-api.service';
import {RoomSummary} from '../../../../space/models/room-summary.model';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';
import {Facility} from '../../../../models/facility.model';
import {finalize, switchMap, takeUntil} from 'rxjs/operators';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../../pipes/string-array-case-insensitive-sort.pipe';

@Component({
  selector: 'lc-facility-rooms',
  templateUrl: './facility-rooms.component.html',
  styles: []
})
export class FacilityRoomsComponent implements OnInit, OnDestroy, OnChanges {

  @Input() public facility: Facility;

  @ViewChild('roomsWrapper', {static: true})
  public roomsWrapperComponent: LcDataWrapperComponent;
  public roomsWrapperSettings: LcDataWrapperSettings = {
    id: 'roomsWrapper',
    title: 'Rooms',
    isInnerObject: false,
    isCollapsible: true,
    dataFields: [
      {name: 'siteName', label: 'Site Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityName', label: 'Facility Name', sortable: true, filterable: true, exportable: true},
      {name: 'facilityNumber', label: 'Facility Number', sortable: true, filterable: true, exportable: true},
      {name: 'floorNumber', label: 'Floor Number', sortable: true, filterable: true, exportable: true},
      {name: 'roomNumber', label: 'Room Number', sortable: true, filterable: true, exportable: true},
      {name: 'roomName', label: 'Name', sortable: true, filterable: true, exportable: true},
      {name: 'roomType', label: 'Current Type', sortable: true, filterable: true, exportable: true},
      {name: 'localRoomNumber', label: 'Local Number', sortable: true, filterable: true, exportable: true},
      {name: 'primaryRoomSize', label: 'Size (Primary)', sortable: true, filterable: true, exportable: true},
      {name: 'primaryOrganizationName', label: 'Service (Primary)', sortable: true, filterable: true, exportable: true},
      {name: 'dmisName', label: 'DMIS Name', sortable: true, filterable: true, exportable: true},
      {name: 'isRoomActiveFormatted', label: 'Record Status', sortable: true, filterable: true, exportable: true}
    ],
    showRefresh: true,
    headerButtons: [],
    exportSettings: {
      columns: [
        {
          header: 'Site Name',
          fieldName: 'siteName'
        },
        {
          header: 'Facility Name',
          fieldName: 'facilityName'
        },
        {
          header: 'Facility Number',
          fieldName: 'facilityNumber'
        },
        {
          header: 'Floor Number',
          fieldName: 'floorNumber'
        },
        {
          header: 'Room Number',
          fieldName: 'roomNumber'
        },
        {
          header: 'Name',
          fieldName: 'roomName'
        },
        {
          header: 'Current Type',
          fieldName: 'roomType'
        },
        {
          header: 'Local Number',
          fieldName: 'localRoomNumber'
        },
        {
          header: 'Size (Primary)',
          fieldName: 'primaryRoomSize'
        },
        {
          header: 'Service (Primary)',
          fieldName: 'primaryOrganizationName'
        },
        {
          header: 'DMIS Name',
          fieldName: 'dmisName'
        },
        {
          header: 'Record Status',
          fieldName: 'isRoomActiveFormatted'
        },
      ],
      generateHeaders: true,
      fileName: 'rooms',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  public roomsPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  private facilityUpdated$: Subject<Facility> = new Subject<Facility>();
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public  permToView: boolean;

  constructor(private facilityService: FacilityService,
              private logger: LoggerService,
              private permissionService: PermissionService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private spaceApiService: SpaceApiService,
              private spaceBulkUpdateService: SpaceBulkUpdateService,
              public  spaceService: SpaceService,
              private stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              private utilService: UtilService
            ) {
  }

  public ngOnInit() {
    this.permToView = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_VIEW);

    this.loadData();
    this.subscribeToRefreshSpaceManagementData();

    this.facilityUpdated$.next(this.facility);
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.facility && !changes.facility.firstChange) {
      if (!this.utilService.compareObjectsById(changes.facility.currentValue, changes.facility.previousValue)) {
        this.facilityUpdated$.next(changes.facility.currentValue);
      }
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadData() {
    this.facilityUpdated$
      .pipe(
        switchMap(facility => {
          this.spaceService.areRoomsLoading = true;
          this.spaceService.roomSummariesStatus = this.spaceService.ALL;
          this.spaceService.roomsWrapperComponent = this.roomsWrapperComponent;

          this.spaceService.selectedFacilityOnRoomManagementView = facility;
          return this.spaceService.loadRoomSummaries(facility.id, this.spaceService.roomSummariesStatus).pipe(
            finalize(() => this.spaceService.areRoomsLoading = false)
          );
        }),
        takeUntil(this.destroy$)
      )
      .subscribe(roomSummaries => {
        this.spaceService.allRoomSummaries = [];
        for (let i = 0; i < roomSummaries.length; i++) {
          this.spaceService.allRoomSummaries[i] = new RoomSummary(roomSummaries[i]);
          this.spaceService.allRoomSummaries[i].isRoomActiveFormatted = this.utilService.getActiveFormatted(this.spaceService.allRoomSummaries[i].isRoomActive);
        }
        this.spaceService.allRoomSummaries = this.stringArrayCaseInsensitiveSortPipe.transform(this.spaceService.allRoomSummaries, 'roomName');
        this.roomsWrapperComponent.populateDataList(this.spaceService.allRoomSummaries);
      });
  }

  public roomsDataDisplayUpdated(data: any): void {
    this.spaceService.allRoomSummaries = data.length ? data : [];
  }

  public trackActiveRoomSummary(index: number, roomSummary: RoomSummary) {
    return roomSummary.id;
  }

  private subscribeToRefreshSpaceManagementData() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.spaceService.refreshSpaceManagementDataRequired$,
      this.loadData.bind(this)
    );
  }
}
