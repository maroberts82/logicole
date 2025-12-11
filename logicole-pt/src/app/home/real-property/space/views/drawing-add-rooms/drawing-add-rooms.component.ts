import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {DrawingService} from '../../../services/drawing.service';
import {takeUntil, tap} from 'rxjs/operators';
import {SpaceApiService} from '../../../services/space-api.service';
import {SpaceLookupApiService} from '../../../services/space-lookup-api.service';
import {SpaceService} from '../../../services/space.service';
import {FacilityApiService} from '../../../services/facility-api.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {LoggerService, NotificationService} from '@lc-services/*';
import {Room} from '../../models/space.model';
import {NgForm} from '@angular/forms';
import {LcDataWrapperComponent, LcDataWrapperSettings, LcHeaderButton} from '@lc-common-components';
import {RouteConstants} from '@lc-constants/*';
import {Facility} from '../../../models/facility.model';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {FacilityService} from '../../../services/facility.service';
import {SpaceType} from '../../models/space-type.model';
import {SpaceTypeRef} from '../../models/space-type-ref.model';
import {CategoryCode} from '../../../models/category-code.model';
import {RealPropertyLookupApiService} from '../../../services/real-property-lookup-api.service';
import {CategoryCodeRef} from '../../../models/category-code-ref.model';
import {RoomOccupancy} from '../../models/room-occupancy.model';
import {Occupant} from '../../models/occupant.model';
import {DmisIdRef} from '../../../models/dmis-id-ref.model';

@Component({
  selector: 'lc-drawing-add-rooms',
  templateUrl: './drawing-add-rooms.component.html'
})
export class DrawingAddRoomsComponent implements OnInit, OnDestroy {

  @ViewChild('addRoomsForm')
  public addRoomsForm: NgForm;

  @ViewChild('addRoomsWrapper', {static: true})
  public addRoomsWrapperComponent: LcDataWrapperComponent;

  public addRoomsPagingSelections: Array<number> = [10, 25, 50, 75, 100];
  public addRoomsWrapperSettings: LcDataWrapperSettings = {
    id: 'addRoomsWrapper',
    headerButtons: [],
    title: 'Selected Rooms to Add',
    paginationSettings: {
      itemsPerPage: 10
    },
    showRefresh: false,
    isInnerObject: true
  };

  public loadingDmisIds: boolean = false;
  public dmisIdList: Array<any> = [];
  public spaceTypeList: Array<SpaceType> = [];
  public categoryCodeList: Array<any> = [];
  public occupantList: Array<Occupant> = [];

  public isAdvancedOptionsEnabled: boolean = false;
  public isAllSelected: boolean = false;
  public displayedDiscrepancyRooms: Array<Room> = [];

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

  private copyHeaderButton: LcHeaderButton = {
    text: 'Copy Selected Row',
    actionId: 'copy',
    icon: 'fas fa-copy'
  };

  private pasteHeaderButton: LcHeaderButton = {
    text: 'Paste to Selected Rows',
    actionId: 'paste',
    icon: 'fas fa-paste'
  };

  private copiedRow: Room;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public drawingService: DrawingService,
              private facilityApiService: FacilityApiService,
              private facilityService: FacilityService,
              private installationSiteService: InstallationSiteService,
              private installationSiteApiService: InstallationSiteApiService,
              private logger: LoggerService,
              private notificationService: NotificationService,
              private realPropertyLookupApiService: RealPropertyLookupApiService,
              private spaceApiService: SpaceApiService,
              private spaceLookupApiService: SpaceLookupApiService,
              private spaceService: SpaceService,
              private stateNavigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.initDmisIds();
    this.initRoomTypes();
    this.initCategoryCodeList();
    this.initOccupantList();

    this.displayedDiscrepancyRooms = this.drawingService.selectedDiscrepancyRooms;
    this.addRoomsWrapperSettings.headerButtons.push(this.showAdvancedOptionsHeaderButton);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getRecordCount(dataWrapper: LcDataWrapperComponent): number {
    let recordCount: number = 0;
    if (dataWrapper) {
      recordCount = dataWrapper.recordCount;
    }
    return recordCount;
  }

  public initDmisIds(): void {
    this.loadingDmisIds = true;
    this.realPropertyLookupApiService.getDmisIdRefs()
      .pipe(
        tap(() => {
          this.loadingDmisIds = false;
        }),
        takeUntil(this.destroy$))
      .subscribe(dmisIdRefs => {
        this.dmisIdList = [];

        for (let i: number = 0; i < dmisIdRefs.length; i++) {
          this.dmisIdList.push({
            dmisId: dmisIdRefs[i].dmisId,
            facilityName: dmisIdRefs[i].facilityName,
            id: dmisIdRefs[i].id,
            optionValue: dmisIdRefs[i].dmisId + ' - ' + dmisIdRefs[i].facilityName
          });
        }
      });
  }

  public initRoomTypes(): void {
    this.spaceLookupApiService.getRoomTypes()
      .pipe(takeUntil(this.destroy$))
      .subscribe(spaceTypes => {
        this.spaceTypeList = [];
        for (let i: number = 0; i < spaceTypes.length; i++) {
          this.spaceTypeList.push({
            id: spaceTypes[i].id,
            name: spaceTypes[i].name,
            subtypes: spaceTypes[i].subtypes
          });
        }
      });
  }

  public initCategoryCodeList(): void {
    this.categoryCodeList = [];
    if (this.drawingService.selectedDrawingSummary) {
      this.facilityApiService.getFacilityFunctionByFacilityId(this.drawingService.selectedDrawingSummary.facilityRef.id)
        .pipe(takeUntil(this.destroy$))
        .subscribe((facilityFunctions) => {
          for (let i = 0; i < facilityFunctions.length; i++) {
            this.realPropertyLookupApiService.getCategoryCodeById(facilityFunctions[i].categoryCodeId)
              .pipe(takeUntil(this.destroy$))
              .subscribe(categoryCode => {
                this.categoryCodeList.push(new CategoryCode(categoryCode));
              });
          }
        });
    }
  }

  public initOccupantList(): void {
    if (this.drawingService.selectedDrawingSummary) {
      this.spaceService.loadActiveOccupants(this.drawingService.selectedDrawingSummary.siteRef.id);
      this.occupantList = this.spaceService.currentActiveOccupants;
    }
  }

  public currentRoomTypeChanged(room: Room): void {
    room.currentSpaceTypeRef = new SpaceTypeRef();
    room.currentSpaceTypeRef.id = room.selectedCurrentSpaceType.id;
    room.currentSpaceTypeRef.name = room.selectedCurrentSpaceType.name;

    // Default design room type to match
    room.selectedDesignSpaceType = room.selectedCurrentSpaceType;
    room.designSpaceTypeRef = room.currentSpaceTypeRef;
  }

  public currentCodeChanged(room: Room): void {
    room.designCode = room.currentCode;
  }

  public designRoomTypeChanged(room: Room): void {
    room.designSpaceTypeRef = new SpaceTypeRef();
    room.designSpaceTypeRef.id = room.selectedDesignSpaceType.id;
    room.designSpaceTypeRef.name = room.selectedDesignSpaceType.name;
  }


  public dmisIdChanged(room: Room): void {
    room.dmisIdRef = new DmisIdRef();
    if (room.selectedDmisIdRef) {
      room.dmisIdRef.dmisId = room.selectedDmisIdRef.dmisId;
      room.dmisIdRef.facilityName = room.selectedDmisIdRef.facilityName;
      room.dmisIdRef.id = room.selectedDmisIdRef.id;
    }
  }

  public categoryCodeChanged(room: Room): void {
    room.categoryCodeRef = new CategoryCodeRef();
    room.categoryCodeRef.id = room.selectedCategoryCodeRef.id;
    room.categoryCodeRef.code = room.selectedCategoryCodeRef.code;
    room.categoryCodeRef.name = room.selectedCategoryCodeRef.name;
  }

  public customerNameChanged(room: Room): void {
    room.occupants = [];
    if (room.selectedOccupant) {
      const roomOccupancy = new RoomOccupancy();
      roomOccupancy.occupantRef.id = room.selectedOccupant.id;
      roomOccupancy.occupantRef.customerId = room.selectedOccupant.customerId;
      roomOccupancy.occupantRef.customerName = room.selectedOccupant.customerName;
      roomOccupancy.occupantRef.meprsCode = room.selectedOccupant.meprsCode;
      roomOccupancy.occupantRef.siteDodaac = room.selectedOccupant.siteDodaac;
      roomOccupancy.isPrimary = true;
      roomOccupancy.sharedSpace = 100;

      room.occupants.push(roomOccupancy);
    }
  }

  public goBack(): void {
    this.stateNavigationService.back();
  }

  public addRooms(): void {
    if (this.addRoomsForm.valid) {
      this.drawingService.selectedRoomsToAdd = [];

      for (let i: number = 0; i < this.drawingService.selectedDiscrepancyRooms.length; i++) {
        if (!this.drawingService.selectedDiscrepancyRooms[i].defer) {
          const room: Room = this.drawingService.selectedDiscrepancyRooms[i];
          this.drawingService.selectedRoomsToAdd.push(room);
        }
      }

      if (this.drawingService.selectedRoomsToAdd.length > 0) {
        this.spaceApiService.createRooms(this.drawingService.selectedRoomsToAdd)
          .pipe(takeUntil(this.destroy$))
          .subscribe((result) => {
            this.drawingService.roomBulkUpdateResults = result;

            this.removeAddedRooms();

            this.spaceService.refreshDiscrepanciesRequired$.next(true);
            this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_DRAWING_ADD_ROOMS_RESULTS);
          });
      } else {
        this.notificationService.errorMsg('No rooms to add. To add a room, uncheck the "Defer" checkbox and fill in the required information.');
      }
    } else {
      this.notificationService.errorMsg('All required fields must be completed.');
    }
  }

  public goToInstallationDetails(): void {
    this.installationSiteApiService.getInstallationById(this.drawingService.selectedDrawingSummary.installationId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(installation => {
        this.installationSiteService.currentInstallation = installation;
        this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_INSTALLATION_MANAGEMENT);
      });
  }

  public goToSiteDetails(): void {
    this.installationSiteApiService.getSiteById(this.drawingService.selectedDrawingSummary.siteRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(site => {
        this.installationSiteService.currentSite = site;
        this.facilityService.defaultSelectedSiteOnFacilityManagementView = site;
        this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_SITE_MANAGEMENT);
      });
  }

  public goToFacilityDetails(): void {
    this.installationSiteApiService.getSiteById(this.drawingService.selectedDrawingSummary.siteRef.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(site => {
        this.facilityService.selectedSiteOnFacilityManagementView = site;

        this.facilityApiService.getFacilityById(this.drawingService.selectedDrawingSummary.facilityRef.id)
          .pipe(takeUntil(this.destroy$))
          .subscribe(facility => {
            this.facilityService.setSelectedFacility(facility);
            this.facilityService.determineRetrievedCategoryCode(this.facilityService.selectedFacility.categoryCodeId);
            this.facilityService.determineRetrievedRpaDesignCategoryCode(this.facilityService.selectedFacility.rpaDesignCategoryId);
            this.facilityService.selectActiveFacility(new Facility(facility));
            this.stateNavigationService.navigateTo(RouteConstants.REAL_PROPERTY_FACILITY_VIEW); // Facility Details page
          });
      });
  }

  public toggleAllCheckboxes(selected: boolean): void {
    this.isAllSelected = selected;
    for (let i = 0; i < this.drawingService.selectedDiscrepancyRooms.length; i++) {
      this.drawingService.selectedDiscrepancyRooms[i].selected = selected;
    }

    // This is necessary to select the checkboxes on the other pages
    this.addRoomsWrapperComponent.populateDataList(this.drawingService.selectedDiscrepancyRooms);
  }

  public addRoomsAllDisplayUpdated(data: any): void {
    this.drawingService.selectedDiscrepancyRooms = data.length ? data : [];
  }

  public addRoomsDataDisplayUpdated(data: any): void {
    this.displayedDiscrepancyRooms = data.length ? data : [];
  }

  public headerButtonClicked(actionId: string): void {
    switch (actionId) {
      case 'showAdvancedOptions':
        this.showAdvancedOptions();
        break;
      case 'hideAdvancedOptions':
        this.hideAdvancedOptions();
        break;
      case 'copy':
        this.copySelectedRow();
        break;
      case 'paste':
        this.pasteToSelectedRows();
        break;
      default:
        this.logger.error(`No action defined for '${actionId}'`);
    }
  }

  private showAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.addHeaderButton(this.copyHeaderButton);
    this.addHeaderButton(this.pasteHeaderButton);
    this.addHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.removeHeaderButton(this.showAdvancedOptionsHeaderButton);
  }

  private hideAdvancedOptions(): void {
    this.isAdvancedOptionsEnabled = !this.isAdvancedOptionsEnabled;
    this.removeHeaderButton(this.copyHeaderButton);
    this.removeHeaderButton(this.pasteHeaderButton);
    this.removeHeaderButton(this.hideAdvancedOptionsHeaderButton);
    this.addHeaderButton(this.showAdvancedOptionsHeaderButton);
    this.toggleAllCheckboxes(false);
  }

  private addHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.addRoomsWrapperSettings.headerButtons;
    headerButtons.push(lcHeaderButton);
  }

  private removeHeaderButton(lcHeaderButton: LcHeaderButton): void {
    const headerButtons = this.addRoomsWrapperSettings.headerButtons;
    const index: number = headerButtons.indexOf(lcHeaderButton);
    if (index !== -1) {
      headerButtons.splice(index, 1);
    }
  }

  private removeAddedRooms(): void {
    if (this.drawingService.roomBulkUpdateResults.succeedItems) {
      this.drawingService.selectedDiscrepancyRooms = this.drawingService.selectedDiscrepancyRooms.filter((room: Room) => {
        for (let i: number = 0; i < this.drawingService.roomBulkUpdateResults.succeedItems.length; i++) {
          const roomNumber: string = this.drawingService.roomBulkUpdateResults.succeedItems[i];

          if (room.identifier === roomNumber) {
            return false;
          }
        }

        return true;
      });
    }
  }

  private copySelectedRow(): void {
    const selectedRows: Array<Room> = this.getSelectedRows();

    if (selectedRows.length > 1){
      this.notificationService.errorMsg('Only one row can be copied at a time.');
    } else if (selectedRows.length < 1){
      this.notificationService.errorMsg('Please select a row to copy the data from.');
    } else {
      this.copiedRow = selectedRows[0];
      this.notificationService.successMsg('Row copied. Select the desired rows and then "Paste to Selected Rows".');
    }
  }

  private pasteToSelectedRows(): void {
    const selectedRows: Array<Room> = this.getSelectedRows();

    if (selectedRows.length < 1){
      this.notificationService.errorMsg('Please select a row to paste the data to.');
    } else {
      for (let i: number = 0; i < selectedRows.length; i++){
        const selectedRow: Room = selectedRows[i];

        selectedRow.selectedCurrentSpaceType = this.copiedRow.selectedCurrentSpaceType;
        selectedRow.selectedDesignSpaceType = this.copiedRow.selectedDesignSpaceType;
        selectedRow.selectedDmisIdRef = this.copiedRow.selectedDmisIdRef;
        selectedRow.selectedCategoryCodeRef = this.copiedRow.selectedCategoryCodeRef;
        selectedRow.selectedOccupant = this.copiedRow.selectedOccupant;

        selectedRow.currentSpaceTypeRef = this.copiedRow.currentSpaceTypeRef;
        selectedRow.currentCode = this.copiedRow.currentCode;
        selectedRow.designSpaceTypeRef = this.copiedRow.designSpaceTypeRef;
        selectedRow.designCode = this.copiedRow.designCode;
        selectedRow.dmisIdRef = this.copiedRow.dmisIdRef;
        selectedRow.categoryCodeRef = this.copiedRow.categoryCodeRef;
        selectedRow.occupants = this.copiedRow.occupants;
      }
    }
  }

  private getSelectedRows(): Array<Room> {
    const selectedRows: Array<Room> = [];

    for (let i: number = 0; i < this.drawingService.selectedDiscrepancyRooms.length; i++) {
      const room: Room = this.drawingService.selectedDiscrepancyRooms[i];
      if (room.selected) {
        selectedRows.push(room);
      }
    }

    return selectedRows;
  }
}
