import {Component, Input, OnInit, ViewChild} from '@angular/core';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {RouteConstants} from '@lc-constants/*';
import {ArraySortPipePipe} from '../../../../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {SpaceService} from '../../../../services/space.service';
import {SpaceApiService} from '../../../../services/space-api.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {UtilService} from '../../../../../../services/util.service';
import {Room} from '../../../models/space.model';

@Component({
  selector: 'lc-space-occupants-room-record',
  templateUrl: './space-occupants-room-record.component.html',
  styles: []
})
export class SpaceOccupantsRoomRecordComponent implements OnInit {

  @Input() public newOccupant: boolean = false;
  public collapsed: boolean = false;

  @ViewChild('occupantsRoomRecordWrapper', {static: true})
  public occupantsRoomRecordWrapperComponent: LcDataWrapperComponent;
  public occupantsRoomRecordWrapperSettings: LcDataWrapperSettings = {
    id: 'occupantsRoomRecordWrapper',
    title: 'Rooms',
    dataFields: [
      {label: 'Facility Name', name: 'facilityRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Facility Number', name: 'facilityRef.facilityNumber', sortable: true, filterable: true, exportable: true},
      {label: 'Floor Number', name: 'floorRef.identifier', sortable: true, filterable: true, exportable: true},
      {label: 'Room Number', name: 'identifier', sortable: true, filterable: true, exportable: true},
      {label: 'Room Name', name: 'localName', sortable: true, filterable: true, exportable: true},
      {label: 'Room Type', name: 'currentSpaceTypeRef.name', sortable: true, filterable: true, exportable: true},
      {label: 'Local Room Number', name: 'localNumber', sortable: true, filterable: true, exportable: true},
      {label: 'Record Status', name: 'isRoomActiveFormatted', sortable: true, filterable: true, exportable: true}
    ],
    sortSettings: {
      sortFields: [
        {name: 'facilityRef.name', label: 'Facility Name'},
        {name: 'facilityRef.facilityNumber', label: 'Facility Number'},
        {name: 'floorRef.identifier', label: 'Floor Number'},
        {name: 'identifier', label: 'Room Number'},
        {name: 'localName', label: 'Room Name'},
        {name: 'currentSpaceTypeRef.name', label: 'Room Type'},
        {name: 'localNumber', label: 'Local Room Number'},
        {name: 'isRoomActiveFormatted', label: 'Record Status'},
      ],
      sortDirection: '',
      defaultSortField: 'identifier'
    },
    exportSettings: {
      columns: [
        {header: 'Facility Name', fieldName: 'facilityRef.name'},
        {header: 'Facility Number', fieldName: 'facilityRef.facilityNumber'},
        {header: 'Floor Number', fieldName: 'floorRef.identifier'},
        {header: 'Room Number', fieldName: 'identifier'},
        {header: 'Room Name', fieldName: 'localName'},
        {header: 'Room Type', fieldName: 'currentSpaceTypeRef.name'},
        {header: 'Local Room Number', fieldName: 'localNumber'},
        {header: 'Record Status', fieldName: 'isRoomActiveFormatted'},
      ],
      generateHeaders: true,
      fileName: 'rooms',
      exportAsExcelCsv: false,
    },
    paginationSettings: {itemsPerPage: 200},
    showRefresh: true
  };


  public occupantsRoomRecordPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  constructor(public spaceService: SpaceService,
              public spaceApiService: SpaceApiService,
              public utilService: UtilService,
              private arraySortPipe: ArraySortPipePipe,
              private stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              private logger: LoggerService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.spaceService.roomSummariesStatus = this.spaceService.ACTIVE;
    this.spaceService.occupantsRoomRecordWrapperComponent = this.occupantsRoomRecordWrapperComponent;
    this.spaceService.loadOccupantsRoomRecords(this.spaceService.roomSummariesStatus);
    this.scrollToTop();
  }

  public scrollToTop() {
    window.scrollTo(0, 0);
  }

  public roomsDataDisplayUpdated(data: any): void {
    this.spaceService.currentOccupantRoomRecords = data.length ? data : [];
  }

  public trackActiveRoom(index: number, room: Room) {
    return room.id;
  }

  public setStatus(newStatus: string) {
    this.spaceService.roomSummariesStatus = newStatus;
    this.spaceService.loadOccupantsRoomRecords(this.spaceService.roomSummariesStatus);
  }

  public activeRoomSelected(roomSelected: Room): void {
    this.spaceApiService.getRoomById(roomSelected.id).subscribe(room => {
      this.spaceService.setSelectedRoom(room);
      this.spaceService.retrieveRoomOccupants();
      this.spaceService.determineRetrievedCategoryCode(this.spaceService.selectedRoom.categoryCodeRef.id);
      this.spaceService.determineRetrievedCurrentAndDesignRoomTypeAndCode(this.spaceService.selectedRoom.currentSpaceTypeRef);
      this.logger.debug(`activeRoomSelected() this.spaceService.selectedRoom: ${JSON.stringify(this.spaceService.selectedRoom)}`);
      this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SPACE_VIEW); // Details page
    });
  }
}
