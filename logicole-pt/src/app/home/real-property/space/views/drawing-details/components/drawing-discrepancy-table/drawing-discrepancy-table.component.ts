import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {FloorPlanDiscrepancy} from '../../../../models/floor-plan-discrepancy.model';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../../../services/state-navigation.service';
import {LoggerService} from '@lc-logger-service';
import {RoomDiscrepancy} from '../../../../models/room-discrepancy.model';
import {FloorPlanApiService} from '../../../../../../../services/floor-plan-api.service';
import {DrawingService} from '../../../../../services/drawing.service';
import {FloorService} from '../../../../../services/floor.service';
import {SpaceApiService} from '../../../../../services/space-api.service';
import {SpaceService} from '../../../../../services/space.service';

@Component({
  selector: 'lc-drawing-discrepancy-table',
  templateUrl: './drawing-discrepancy-table.component.html'
})
export class DrawingDiscrepancyTableComponent implements OnInit, OnDestroy {

  @Input() public discrepancyType: string;
  @Input() public headerButtons: Array<LcHeaderButton>;
  @Input() public wrapperId: string;

  @Output() public headerButtonClicked = new EventEmitter<any>();

  @ViewChild('discrepanciesWrapper')
  public discrepanciesWrapperComponent: LcDataWrapperComponent;

  public floorPlanDiscrepancy: FloorPlanDiscrepancy = new FloorPlanDiscrepancy();
  public currentPageDiscrepancies: Array<RoomDiscrepancy> = [];

  public readonly NO_DATABASE_DISCREPANCY_DESCRIPTION: string = 'Not found in database';

  public discrepanciesPagingSelections: Array<number> = [25, 50, 100, 200, 500];

  public isAdvancedOptionsEnabled: boolean = false;
  public isAllSelected: boolean = false;
  public collapsed: boolean = false;
  public isLoading: boolean = false;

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

  public discrepanciesWrapperSettings: LcDataWrapperSettings = {
    id: 'discrepanciesWrapper',
    title: 'Discrepancies',
    dataFields: [
      {name: 'roomNumber', label: 'Room Number', sortable: true, filterable: true, exportable: true},
      {name: 'discrepancyType', label: 'Discrepancy Type', sortable: true, filterable: true, exportable: true},
      {name: 'databaseArea', label: 'Database Area', sortable: true, filterable: true, exportable: true},
      {name: 'floorPlanArea', label: 'Floor Plan Area', sortable: true, filterable: true, exportable: true},
      {name: 'areaDifference', label: 'Area Difference', sortable: true, filterable: true, exportable: true},
      {name: 'databasePerimeter', label: 'Database Perimeter', sortable: true, filterable: true, exportable: true},
      {name: 'floorPlanPerimeter', label: 'Floor Plan Perimeter', sortable: true, filterable: true, exportable: true},
      {name: 'perimeterDifference', label: 'Perimeter Difference', sortable: true, filterable: true, exportable: true}
    ],
    filterSettings: {
      placeholder: 'Search Discrepancies',
      ariaLabel: 'Search Discrepancies'
    },
    sortSettings: {
      sortDirection: '',
      defaultSortField: 'roomNumber'
    },
    headerButtons: [],
    exportSettings: {
      generateHeaders: true,
      fileName: 'discrepancies',
      exportAsExcelCsv: false,
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private drawingService: DrawingService,
              private floorPlanApiService: FloorPlanApiService,
              private floorService: FloorService,
              private logger: LoggerService,
              private spaceApiService: SpaceApiService,
              private spaceService: SpaceService,
              private stateNavigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.discrepanciesWrapperSettings.id = this.wrapperId;
    this.updateHeaderButtonPermissions();
    this.loadDiscrepancies();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadDiscrepancies(): void {
    this.isLoading = true;
    this.floorPlanApiService.getDiscrepanciesForFloor(this.floorService.selectedFloor.id, this.discrepancyType)
      .pipe(takeUntil(this.destroy$))
      .subscribe(floorPlanDiscrepancy => {
        if (floorPlanDiscrepancy) {
          this.floorPlanDiscrepancy = floorPlanDiscrepancy;
          this.isAllSelected = false;

          if (this.floorPlanDiscrepancy.roomDiscrepancies && this.discrepanciesWrapperComponent) {
            this.discrepanciesWrapperComponent.populateDataList(this.floorPlanDiscrepancy.roomDiscrepancies);
          }

          this.isLoading = false;
        }
      }, () => {
        this.isLoading = false;
      });
  }

  public discrepanciesAllDisplayUpdated(data: any): void {
    this.floorPlanDiscrepancy.roomDiscrepancies = data.length ? data : [];
  }

  public discrepanciesDataDisplayUpdated(data: any): void {
    this.currentPageDiscrepancies = data.length ? data : [];
  }

  public getRecordCount(dataWrapper: LcDataWrapperComponent): number {
    let recordCount: number = 0;
    if (dataWrapper) {
      recordCount = dataWrapper.recordCount;
    }
    return recordCount;
  }

  public goToSpaceDetails(roomNumber: string): void {
    this.spaceApiService.getRoomByRoomNumber(this.floorService.selectedFloor.facilityRef.id, roomNumber).pipe(takeUntil(this.destroy$)).subscribe(room => {
      this.spaceService.setSelectedRoom(room);
      // retrieve info associated with the room that isn't currently in the Room record passed from BT to PT
      this.spaceService.retrieveRoomOccupants();
      this.spaceService.determineRetrievedCategoryCode(this.spaceService.selectedRoom.categoryCodeRef.id);
      this.spaceService.determineRetrievedCurrentAndDesignRoomTypeAndCode(this.spaceService.selectedRoom.currentSpaceTypeRef);
      this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_SPACE_VIEW); // Room Details page
    });
  }

  public toggleAllCheckboxes(selected: boolean): void {
    for (let i: number = 0; i < this.floorPlanDiscrepancy.roomDiscrepancies.length; i++) {
      this.floorPlanDiscrepancy.roomDiscrepancies[i].selected = selected;
    }
    this.discrepanciesWrapperComponent.populateDataList(this.floorPlanDiscrepancy.roomDiscrepancies);
  }

  private updateHeaderButtonPermissions(): void {
    if (this.headerButtons && this.headerButtons.length > 0) {
      this.discrepanciesWrapperSettings.headerButtons = [];
      this.discrepanciesWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
    }
  }

  public onHeaderButtonClicked(actionId: string): void {
    if (actionId === 'showAdvancedOptions') {
      this.showAdvancedOptions();
    } else if (actionId === 'hideAdvancedOptions') {
      this.hideAdvancedOptions();
    } else {
      const roomDiscrepancies: Array<RoomDiscrepancy> = [];
      for (let i: number = 0; i < this.floorPlanDiscrepancy.roomDiscrepancies.length; i++) {
        const roomDiscrepancy: RoomDiscrepancy = this.floorPlanDiscrepancy.roomDiscrepancies[i];
        if (roomDiscrepancy.selected) {
          roomDiscrepancies.push(roomDiscrepancy);
        }
      }

      this.headerButtonClicked.emit({
        'actionId': actionId,
        'roomDiscrepancies': roomDiscrepancies
      });
    }
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = true;
    for (let i: number = 0; i < this.headerButtons.length; i++) {
      this.addHeaderButton(this.headerButtons[i]);

    }
    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = false;
    for (let i: number = 0; i < this.headerButtons.length; i++) {
      this.removeHeaderButton(this.headerButtons[i]);

    }
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);

    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.discrepanciesWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.discrepanciesWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

}
