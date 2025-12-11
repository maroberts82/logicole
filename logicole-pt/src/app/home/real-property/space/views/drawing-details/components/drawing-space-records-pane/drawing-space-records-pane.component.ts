import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {SpaceService} from '../../../../../services/space.service';
import {RoomSummary} from '../../../../models/room-summary.model';
import {SpaceApiService} from '../../../../../services/space-api.service';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {UtilService} from '../../../../../../../services/util.service';
import {FloorService} from '../../../../../services/floor.service';

@Component({
  selector: 'lc-drawing-space-records-pane',
  templateUrl: './drawing-space-records-pane.component.html'
})
export class DrawingSpaceRecordsPaneComponent implements OnInit, OnDestroy {

  @ViewChild('spaceRecordsWrapper', {static: true})
  public spaceRecordsWrapperComponent: LcDataWrapperComponent;

  public spaceRecordsWrapperSettings: LcDataWrapperSettings = {
    id: 'spaceRecordsWrapper',
    title: 'Space Records',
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
      generateHeaders: true,
      fileName: 'spaceRecords',
      exportAsExcelCsv: false,
    },
    sortSettings: {
      sortDirection: '',
      defaultSortField: 'roomNumber'
    },
    filterSettings: {
      placeholder: 'Search Space Records',
      ariaLabel: 'Search Space Records'
    },
    paginationSettings: {
      itemsPerPage: 200
    }
  };

  public spaceRecordsPagingSelections: Array<number> = [25, 50, 100, 200, 500];
  public spaceRecordsStatus: string = 'ACTIVE';
  public allRoomSummaries: RoomSummary[] = [];
  public areSpaceRecordsLoading: boolean = false;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private floorService: FloorService,
              private spaceApiService: SpaceApiService,
              public spaceService: SpaceService,
              private stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.loadData();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadData() {
    this.areSpaceRecordsLoading = true;
    this.allRoomSummaries = [];
    this.spaceApiService.getRoomSummariesByFloorId(this.floorService.selectedFloor.id, this.spaceRecordsStatus).subscribe(roomSummaries => {
      for (let i = 0; i < roomSummaries.length; i++) {
        this.allRoomSummaries[i] = new RoomSummary(roomSummaries[i]);
        this.allRoomSummaries[i].isRoomActiveFormatted = this.utilService.getActiveFormatted(this.allRoomSummaries[i].isRoomActive);
      }
      this.allRoomSummaries = this.stringArrayCaseInsensitiveSortPipe.transform(this.allRoomSummaries, 'roomName');
      this.spaceRecordsWrapperComponent.populateDataList(this.allRoomSummaries);
      this.areSpaceRecordsLoading = false;
    }, error => {
      this.areSpaceRecordsLoading = false;
    });
  }

  public setStatus(newStatus: string) {
    this.spaceRecordsStatus = newStatus;
    this.loadData();
  }

  public spaceRecordsDataDisplayUpdated(data: any): void {
    this.allRoomSummaries = data.length ? data : [];
  }

  public trackRoomSummary(index: number, roomSummary: RoomSummary) {
    return roomSummary.id;
  }
}
