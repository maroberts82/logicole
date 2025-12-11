import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';
import {UtilService} from '../../../../../services/util.service';
import {SpaceService} from '../../../services/space.service';
import {MessageBoxConfiguration} from '@lc-app-models';
import {LcMessageBoxComponent} from '@lc-common-components';
import {RoomHeader} from '../../models/room-header.model';
import {ElementConstants, RouteConstants, RouteInfo} from '@lc-constants/*';
import {FacilityService} from '../../../services/facility.service';
import {Facility} from '../../../models/facility.model';
import {FacilityApiService} from '../../../services/facility-api.service';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {Floor} from '../../models/floor.model';
import {SpaceApiService} from '../../../services/space-api.service';
import {FloorRef} from '../../models/floor-ref.model';
import {SpaceCoreComponent} from '../../components/space-core/space-core.component';
import {Subject} from 'rxjs';
import {finalize, map, takeUntil, tap} from 'rxjs/operators';
import {ZoneTypeRef} from '../../models/zone-type-ref.model';
import {ZoneRef} from '../../models/zone-ref.model';
import {Zone} from '../../models/zone.model';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';
import {Room} from '../../models/space.model';
import {Transition} from '@uirouter/core';
import {DmisIdRef} from '../../../models/dmis-id-ref.model';
import {FacilityContainer, LocationHierarchyContainer, SiteContainer} from '../../../models/location-hierarchy.container';
import {LocationHierarchyService} from '../../../services/location-hierarchy.service';
import {LcLocationHierachyComponent} from '../../../components/lc-location-hierachy/lc-location-hierachy.component';
import {SpaceRelatedRecordsTabPaneComponent} from '../../components/space-related-records-tab-pane/space-related-records-tab-pane.component';
import {SpaceAttachmentsComponent} from '../../components/space-attachments/space-attachments.component';
import {SpaceDrawingComponent} from '../../components/space-drawing/space-drawing.component';
import {SpaceHazardsComponent} from '../../components/space-hazards-tab-pane/space-hazards/space-hazards.component';
import {RoomSummary} from '../../models/room-summary.model';

export enum HeaderEditTypeEnum {
  Edit,
  Clone,
  New,
}

@Component({
  selector: 'lc-space-details',
  templateUrl: './space-details.component.html'
})

export class SpaceDetailsComponent implements OnInit, OnDestroy {
  @Input() public newRoom: boolean = false;
  @ViewChild('spaceCore') public spaceCore: SpaceCoreComponent;
  @ViewChild('locationHierarchyComponent') public locationHierarchyComponent: LcLocationHierachyComponent;
  @ViewChild('spaceRelatedRecordsTabPaneComponent') public spaceRelatedRecordsTabPaneComponent: SpaceRelatedRecordsTabPaneComponent;
  @ViewChild('spaceAttachmentsComponent') public spaceAttachmentsComponent: SpaceAttachmentsComponent;
  @ViewChild('spaceDrawingComponent') public spaceDrawingComponent: SpaceDrawingComponent;
  @ViewChild('spaceHazardsComponent') public spaceHazardsComponent: SpaceHazardsComponent;
  public roomHeaderEdit: RoomHeader;
  public editingDetail: boolean = false;
  public roomNameList: Array<string> = [];
  public zoneList: Array<any> = [];
  public selectedZoneList: Array<any> = [];
  public loadingZones: boolean;
  public selectedZone: Zone = null;
  public selectedZoneTypeName: string = '';
  public selectedZoneRefs: string = '';
  public areFloorsLoading: boolean = false;
  public canEditRecordStatus: boolean = false;
  public checkingRoomNumber: boolean = false;
  public currentFloors: Floor[] = [];
  public currentFloor: Floor;

  public roomNumCheckSuccess: string;
  public roomNumCheckFailure: string;

  public loadDrawingTab: boolean = false;
  public readonly deleteRoomPermission: string = ElementConstants.REAL_PROPERTY_SPACE_DELETE;
  public readonly updateHeaderElement: string = ElementConstants.REAL_PROPERTY_SPACE_RECORD_HEADER_UPDATE;
  public readonly createElement: string = ElementConstants.REAL_PROPERTY_SPACE_CREATE;

  public isLoading: boolean = false;
  public isLoadingLocationHierarchy: boolean = false;
  public isLoadingRoomNames: boolean = false;
  public currentPage: number = 1;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('confirmRoomIsActiveBox', {static: true}) public confirmRoomIsActiveBox: LcMessageBoxComponent;
  public confirmRoomIsActiveBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  @ViewChild('confirmRoomDeleteBox', {static: true}) public confirmRoomDeleteBox: LcMessageBoxComponent;
  public confirmRoomDeleteBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };

  private searchRoomId: string;

  private dmisIdRefs: DmisIdRef[] = [];
  private dmisIdList: Array<any> = [];
  public locationHierarchyContainer: LocationHierarchyContainer;
  private locationHierarchyContainerOrig: LocationHierarchyContainer;

  constructor(private facilityApiService: FacilityApiService,
              public facilityService: FacilityService,
              private logger: LoggerService,
              public installationSiteService: InstallationSiteService,
              private installationSiteApiService: InstallationSiteApiService,
              private navigationService: StateNavigationService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              private spaceApiService: SpaceApiService,
              public spaceService: SpaceService,
              public stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              private transition: Transition,
              private utilService: UtilService,
              private locationHierarchyService: LocationHierarchyService) {
  }

  //  Enum's used in Template
  public HeaderEditTypeEnum = HeaderEditTypeEnum;

  // Default to Edit
  public headerEditType: HeaderEditTypeEnum = HeaderEditTypeEnum.Edit;

  public ngOnInit() {
    if (this.transition.params()) {
      this.searchRoomId = this.transition.params().searchRoomId;

      if (this.searchRoomId) {
        this.loadCrossModuleData();
      } else {
        this.loadData();
      }
      this.searchRoomId = '';
    }
    this.subscribeToRefreshSpaceDetailsData();
  }

  private loadCrossModuleData(): void {
    this.isLoading = true;
    this.spaceApiService.getRoomById(this.searchRoomId)
      .pipe(takeUntil(this.destroy$))
      .subscribe(room => {
        if (room) {
          this.spaceService.setSelectedRoom(room);
          this.spaceService.retrieveRoomOccupants();
          this.spaceService.determineRetrievedCategoryCode(this.spaceService.selectedRoom.categoryCodeRef.id);
          this.spaceService.determineRetrievedCurrentAndDesignRoomTypeAndCode(this.spaceService.selectedRoom.currentSpaceTypeRef);

          this.loadData();
          this.isLoading = false;
        }
      });
  }

  private loadData() {
    const clone = this.spaceService.addingNewSpaceLikeSelectedSpace;
    if (this.newRoom) {
      this.roomHeaderEdit = new RoomHeader();
      // default active to true
      this.roomHeaderEdit.isRecordActive = true;
      this.headerEditType = HeaderEditTypeEnum.New;
      if (clone) {
        // if this component is being displayed on the New Space/Room view when doing a "clone"
        this.roomHeaderEdit = new RoomHeader(this.spaceService.selectedRoom);
        this.roomHeaderEdit.identifier = '';            // make the user assign a new room number to the clone
        this.headerEditType = HeaderEditTypeEnum.Clone;
        this.determineRoomHierarchy();
      }
    } else {
      // Edit existing Room
      this.roomHeaderEdit = new RoomHeader(this.spaceService.selectedRoom);
      this.canEditRecordStatus = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_RECORD_STATUS_EDIT);
      this.headerEditType = HeaderEditTypeEnum.Edit;
      this.determineRoomHierarchy();
    }
    this.initSelectedZoneRefs();
    this.initSelectedZones();
    this.initRoomNames();
    this.scrollToTop();
  }

  private determineRoomHierarchy() {
    const facilityId = this.spaceService.selectedRoom.facilityRef.id;

    this.spaceService.loadFacilityFunctionCategoryCodes(facilityId);
    this.setDmisIdList(facilityId);
    this.isLoadingLocationHierarchy = true;
    this.locationHierarchyService.loadLocationHierarchy(facilityId)
      .pipe(
        tap(locationHierarchy => {
          this.loadFloors(facilityId);
          this.loadZones(facilityId);
        }),
        finalize(() => {this.isLoadingLocationHierarchy = false; }),
        takeUntil(this.destroy$)
      )
      .subscribe(locationHierarchy => {
        const facility = locationHierarchy.facility;
        this.facilityService.determineRetrievedCategoryCode(facility.categoryCodeId);
        this.facilityService.determineRetrievedRpaDesignCategoryCode(facility.rpaDesignCategoryId);
        this.facilityService.selectActiveFacility(new Facility(facility));
        this.spaceService.loadActiveOccupants(facility.siteRef.id);

        this.locationHierarchyContainer = {
          installation: {
            name: `${locationHierarchy.installation.name}`,
            installation: locationHierarchy.installation
          },
          site: {
            name: `${locationHierarchy.site.rpsuid} - ${locationHierarchy.site.name}`,
            site: locationHierarchy.site
          },
          facility: {
            name: `${facility.facilityNumber} - ${facility.name}`,
            facilityRef: {
              id: facility.id,
              facilityNumber: facility.facilityNumber,
              name: facility.name,
              siteDodaac: facility.siteDodaac,
            }
          }
        } as LocationHierarchyContainer;

        if (this.roomHeaderEdit.zoneRefs.length > 0) {
          this.setSelectedZones(this.roomHeaderEdit.zoneRefs);
        }
      });
  }

  private initSelectedZoneRefs(): void {
    this.selectedZoneRefs = '';
    for (let i = 0; this.spaceService.selectedRoom.zoneRefs !== null && i < this.spaceService.selectedRoom.zoneRefs.length; i++) {
      this.selectedZoneRefs += this.spaceService.selectedRoom.zoneRefs[i].zoneTypeRef.name + ' - ' + this.spaceService.selectedRoom.zoneRefs[i].name;
      if (i + 1 !== this.spaceService.selectedRoom.zoneRefs.length) {
        this.selectedZoneRefs += ', ';
      }
    }
  }

  private initSelectedZones(): void {
    this.selectedZoneList = [];
    for (let i = 0; this.spaceService.selectedRoom.zoneRefs !== null && i < this.spaceService.selectedRoom.zoneRefs.length; i++) {
      this.selectedZoneList.push({
        text: this.spaceService.selectedRoom.zoneRefs[i].zoneTypeRef.name + ' - ' + this.spaceService.selectedRoom.zoneRefs[i].name,
        value: this.spaceService.selectedRoom.zoneRefs[i].id,
        sortBy: this.spaceService.selectedRoom.zoneRefs[i].zoneTypeRef.name
      });
    }
    this.selectedZoneList = this.stringArrayCaseInsensitiveSortPipe.transform(this.selectedZoneList, 'text');
  }

  public initRoomNames(): void {
    this.isLoadingRoomNames = true;
    this.spaceApiService.getRoomNames()
      .pipe(
        finalize(() => {this.isLoadingRoomNames = false; }),
        takeUntil(this.destroy$)
      )
      .subscribe(roomNames => {
        this.roomNameList = roomNames;
      });
  }

  public loadFloors(facilityId: string) {
    this.areFloorsLoading = true;
    this.currentFloors = [];
    this.spaceApiService.getFloorsByFacilityId(facilityId)
      .pipe(
        // Make sure the array is a copy, so the dropdown detects new changes
        map(floors => this.currentFloors = [...floors.map(floor => new Floor(floor))]),
        finalize(() => { this.areFloorsLoading = false ; }),
        takeUntil(this.destroy$)
      )
      .subscribe(floors => {
        this.currentFloors = this.utilService.sortByName(floors, 'identifier');
        if (this.roomHeaderEdit && this.roomHeaderEdit.floorRef) {
          this.determineCurrentFloor(this.roomHeaderEdit.floorRef.identifier);
        }
      });
  }

  private loadZones(facilityId: string) {
    this.loadingZones = true;
    this.spaceApiService.getZonesByFacilityId(facilityId).pipe(takeUntil(this.destroy$)).subscribe(zones => {
      this.zoneList = [];
      for (const zone of zones) {
        this.zoneList.push({
          text: zone.zoneTypeRef.name + ' - ' + zone.name,
          value: zone.id,
          sortBy: zone.zoneTypeRef.name
        });
      }
      this.zoneList = this.stringArrayCaseInsensitiveSortPipe.transform(this.zoneList, 'text');
      this.loadingZones = false;
    }, (error) => {
      this.loadingZones = false;
    });
    this.loadingZones = false;
  }

  public scrollToTop() {
    window.scrollTo(0, 0);
  }

  public onZoneValueChange(vals: any): void {
    this.roomHeaderEdit.zoneRefs = [];
    if (!this.utilService.isNullOrEmpty(vals)) {
      for (const val of vals) {
        for (const zone of this.zoneList) {
          if (val.text === zone.text) {
            const zoneRefTemp: ZoneRef = this.getZoneRef(zone.value);
            this.roomHeaderEdit.zoneRefs.push(zoneRefTemp);
          }
        }
      }
      this.selectedZoneList = vals;
    }
  }

  private setSelectedZones(zoneRefs: ZoneRef[]): void {
    this.roomHeaderEdit.zoneRefs = [];
    for (const zoneRef of zoneRefs) {
      const zoneRefTemp = this.getZoneRef(zoneRef.id);
      this.roomHeaderEdit.zoneRefs.push(zoneRefTemp);
    }
  }

  private getZoneRef(id: string): ZoneRef {
    const zoneRefTemp: ZoneRef = new ZoneRef();
    if (!this.utilService.isNullOrEmpty(id)) {
      this.spaceApiService.getZoneById(id).pipe(takeUntil(this.destroy$)).subscribe(zone => {
        this.selectedZone = new Zone();
        this.selectedZone.id = zone.id;
        this.selectedZone.description = zone.description;
        this.selectedZone.name = zone.name;
        this.selectedZone.zoneTypeRef = new ZoneTypeRef(zone.zoneTypeRef);
        zoneRefTemp.id = zone.id;
        zoneRefTemp.description = zone.description;
        zoneRefTemp.name = zone.name;
        zoneRefTemp.zoneTypeRef = new ZoneTypeRef(zone.zoneTypeRef);
        this.selectedZoneTypeName = zone.zoneTypeRef.name;
      });
    }
    return zoneRefTemp;
  }

  public confirmRoomInactive(action: string) {
    if (this.canEditRecordStatus && action === 'Yes') {
      if (this.spaceService.selectedRoom.isRecordActive) {
        this.spaceService.setRoomInactive(this.spaceService.selectedRoom.id).pipe(takeUntil(this.destroy$)).subscribe(bulkUpdateResult => {
          if (!bulkUpdateResult.failedItems) {
            this.roomHeaderEdit.isRecordActive = false;
            this.spaceService.selectedRoom.isRecordActive = false;
            this.notificationService.successMsg('Record has been set to Inactive');
          } else {
            this.roomHeaderEdit.isRecordActive = this.spaceService.selectedRoom.isRecordActive;
            this.notificationService.errorMsg(bulkUpdateResult.failedItems[0].errorMsg);
          }
        }, (errResponse: any) => {
          this.roomHeaderEdit.isRecordActive = this.spaceService.selectedRoom.isRecordActive;
          this.notificationService.errorMsg(errResponse);
        });
      } else {
        this.spaceService.setRoomActive(this.spaceService.selectedRoom.id).pipe(takeUntil(this.destroy$)).subscribe(bulkUpdateResult => {
          if (!bulkUpdateResult.failedItems) {
            this.roomHeaderEdit.isRecordActive = true;
            this.spaceService.selectedRoom.isRecordActive = true;
            this.notificationService.successMsg('Record has been set to Active');
          } else {
            this.roomHeaderEdit.isRecordActive = this.spaceService.selectedRoom.isRecordActive;
            this.notificationService.errorMsg(bulkUpdateResult.failedItems[0].errorMsg);
          }
        }, (errResponse: any) => {
          this.roomHeaderEdit.isRecordActive = this.spaceService.selectedRoom.isRecordActive;
          this.notificationService.errorMsg(errResponse);
        });
      }
    } else {
      this.roomHeaderEdit.isRecordActive = this.spaceService.selectedRoom.isRecordActive;
    }
  }

  public determineCurrentFloor(floorNumber: string) {
    for (let i = 0; i < this.currentFloors.length; i++) {
      if (this.currentFloors[i].identifier === floorNumber) {
        this.currentFloor = this.currentFloors[i];
        break;
      }
    }
  }

  public onFloorChanged(floor: Floor): void {
    (floor) ? this.buildFloorRef(floor) : this.currentFloor = new Floor();
  }

  public isValid(): boolean {
    let valid: boolean = true;

    if (this.locationHierarchyComponent?.getFormGroup().invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormGroupValidationError(this.locationHierarchyComponent.getFormGroup()));
      valid = false;
    }

    if (this.utilService.isNullOrEmpty(this.roomHeaderEdit.localName)) {
      this.notificationService.errorMsgWithHtml('Please enter a Room Name');
      valid = false;
    }

    if (this.utilService.isNullOrEmpty(this.roomHeaderEdit.identifier)) {
      this.notificationService.errorMsgWithHtml('Please enter a Room Number');
      valid = false;
    }

    return valid;
  }


  public buildFloorRef(floor: Floor): void {
    this.roomHeaderEdit.floorRef = new FloorRef();
    this.roomHeaderEdit.floorRef.id = floor.id;
    this.roomHeaderEdit.floorRef.name = floor.name;
    this.roomHeaderEdit.floorRef.identifier = floor.identifier;
  }

  public save(): void {
    if (this.isValid()) {
      // build floorRef
      if (!this.utilService.isNullOrEmpty(this.currentFloor)) {
        this.buildFloorRef(this.currentFloor);
      }

      // assign facilityRef to room
      this.roomHeaderEdit.facilityRef = this.locationHierarchyContainer.facility.facilityRef;

      this.logger.debug(`save() this.roomHeaderEdit: ${JSON.stringify(this.roomHeaderEdit)}`);

      this.spaceApiService.updateRoomHeader(this.roomHeaderEdit).pipe(takeUntil(this.destroy$)).subscribe(room => {
        this.spaceService.selectedRoom = new Room(room);
        this.initSelectedZoneRefs();
        // if save is successful, set selectedFacilityOnRoomManagementView to the facility selected in Header edit
        this.spaceService.selectedFacilityOnRoomManagementView = this.getSelectedFacilitySummary();
        if (this.spaceService.selectedRoom.facilityRef.id) {
          this.determineRoomHierarchy();
        }

        this.spaceService.displayCategoryValues(room);
        this.notificationService.successMsg('Room Header has been updated');
        this.setEditing(false);
        // refresh Room Summaries list
        this.spaceService.refreshSpaceManagementDataRequired$.next(true);
      });
    }
  }

  public showConfirmRoomActiveBox(): void {
    if (this.canEditRecordStatus) {
      this.confirmRoomIsActiveBox.showDialog();
    }
  }

  public checkRoomNumber(): void {
    this.checkingRoomNumber = true;
    this.roomNumCheckSuccess = null;
    this.roomNumCheckFailure = null;
    if (this.roomHeaderEdit.identifier === this.spaceService.selectedRoom.identifier) {
      this.checkingRoomNumber = false;
    } else {
      this.spaceService.isRoomNumberUnique(this.roomHeaderEdit.facilityRef.id, this.spaceService.selectedRoom.id, this.roomHeaderEdit.identifier).subscribe(valid => {
        if (valid) {
          this.roomNumCheckSuccess = 'The Room Number is unique';
        } else {
          this.roomNumCheckFailure = 'The Room Number is not unique';
        }
        this.checkingRoomNumber = false;
      }, error => {
        this.notificationService.errorMsg('The Room Number ' + this.roomHeaderEdit.identifier + ' could not be checked');
        this.checkingRoomNumber = false;
      });
    }
  }

  public confirmationDeleteRoom() {
    this.confirmRoomDeleteBox.showDialog();
  }

  public deleteRoom(action: string) {
    if (action === 'Yes') {
      this.spaceApiService.deleteRoom(this.spaceService.selectedRoom.id).subscribe(result => {
        if (result) {
          this.notificationService.successMsg('Room ' + this.spaceService.selectedRoom.identifier + ' has been deleted');
          this.spaceService.refreshSpaceManagementDataRequired$.next(true);
          this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SPACE_MANAGEMENT);
        } else {
          this.notificationService.successMsg('Room ' + this.spaceService.selectedRoom.identifier + ' could not be deleted');
        }
      });
    }
  }

  public currentRoomChanged(index: number): void {
    this.spaceService.currentRoomChanged(index);
    this.retrieveRoom(this.spaceService.selectedRoomSummaries[this.spaceService.currentRoomPosition], false);
  }

  public goToNewRoomView() {
    this.spaceService.editingAnyRoomComponent = false;
    this.spaceService.addingNewSpaceLikeSelectedSpace = false;
    this.spaceService.selectedRoom = new Room();
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_NEW_SPACE);
  }

  private setDmisIdList(facilityId: string) {
    this.dmisIdRefs = [];
    this.dmisIdList = [];

    this.spaceService.getFacilityAllocationsById(facilityId).pipe(takeUntil(this.destroy$)).subscribe(result => {
      for (let i = 0; i < result.length; i++) {
        this.dmisIdRefs.push(result[i].dmisIdRef);
      }

      this.dmisIdList.push({
        optionValue: '',
        dmisId: ''
      });

      for (let i: number = 0; i < this.dmisIdRefs.length; i++) {
        this.dmisIdList.push({
          optionValue: this.dmisIdRefs[i].dmisId + ' - ' + this.dmisIdRefs[i].facilityName,
          dmisId: this.dmisIdRefs[i].dmisId
        });
      }

      this.dmisIdList = this.spaceService.removeDuplicateDmisIds(this.dmisIdList);
      this.spaceService.dmisIdList = this.dmisIdList;
    });
  }

  public onSiteChanged({siteContainer}: {siteContainer: SiteContainer}) {
    const site = (siteContainer && siteContainer.site) ? siteContainer.site : undefined;
    if (site) {
      this.spaceCore.spaceOccupancy.loadDepartments(site.id);
    }
  }

  public onFacilityChanged({facilityContainer}: {facilityContainer: FacilityContainer}): void {
    const facilityRef = (facilityContainer && facilityContainer.facilityRef) ? facilityContainer.facilityRef : undefined;
    if (facilityRef) {
      this.roomHeaderEdit.facilityRef = facilityRef;
      this.selectedZoneList = [];
      this.loadFloors(facilityRef.id);
      this.loadZones(facilityRef.id);
      if (this.newRoom) {
        this.loadDmisIds(facilityRef.id);
      }
    }
  }

  private getSelectedFacilitySummary(): Facility {
    return this.locationHierarchyContainer.facility.facilitySummary;
  }

  public getRoomHeaderEdit() {
    return this.roomHeaderEdit;
  }

  public goBack() {
    this.navigationService.back();
  }

  public onFacilityLinkClicked(linkClicked: boolean) {
    if (linkClicked) {
      this.facilityService.navigatingToSpecificTab = true;
      this.facilityService.setFacilityActiveTab('relatedRecords');
    }
  }

  public goToNewSpaceLikeCurrentSpaceView() {
    this.spaceService.editingAnyRoomComponent = false;
    this.spaceService.addingNewSpaceLikeSelectedSpace = true;
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_NEW_SPACE);
  }

  private setEditing(value: boolean) {
    this.editingDetail = value;
    this.spaceService.editingAnyRoomComponent = value;
  }

  public goToRoomHeaderEdit(): void {
    this.roomHeaderEdit = new RoomHeader(this.spaceService.selectedRoom);
    this.locationHierarchyContainerOrig = {...this.locationHierarchyContainer};
    this.loadFloors(this.locationHierarchyContainer.facility.facilityRef.id);
    this.setEditing(true);
  }

  public cancelRoomHeaderEdit(): void {
    this.setEditing(false);
    this.locationHierarchyContainer = {...this.locationHierarchyContainerOrig};
  }

  private subscribeToRefreshSpaceDetailsData() {
    this.utilService.subscribeToRefresh(
      this.destroy$,
      this.spaceService.refreshSpaceDetailsDataRequired$,
      this.loadData.bind(this)
    );
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }


  public loadDmisIds(facilityId: string) {
      this.dmisIdRefs = [];
      this.dmisIdList = [];

      this.spaceService.getInitialFacilityAllocations(facilityId).pipe(takeUntil(this.destroy$)).subscribe(result => {
        for (let i = 0; i < result.length; i++) {
          this.dmisIdRefs.push(result[i].dmisIdRef);
        }

        for (let i: number = 0; i < this.dmisIdRefs.length; i++) {
          this.dmisIdList.push({
            optionValue: this.dmisIdRefs[i].dmisId + ' - ' + this.dmisIdRefs[i].facilityName,
            dmisId: this.dmisIdRefs[i].dmisId
          });
        }

        this.dmisIdList = this.spaceService.removeDuplicateDmisIds(this.dmisIdList);
        this.spaceService.dmisIdList = this.dmisIdList;
        this.spaceCore.spaceClassification.dmisIdList = this.dmisIdList;
        this.spaceCore.spaceClassification.dmisIdRefs = this.dmisIdRefs;
      });
    }

  public retrieveRoom(roomSummary: RoomSummary, goToDetails: boolean, navigateToRoute?: RouteInfo): void {
    this.spaceService.editingAnyRoomComponent = false;
    this.spaceService.addingNewSpaceLikeSelectedSpace = false;
    // use id to retrieve the complete Room record
    this.spaceService.getRoomById(roomSummary.id).subscribe(room => {
      this.spaceService.setSelectedRoom(room);
      // retrieve info associated with the room that isn't currently in the Room record passed from BT to PT
      this.spaceService.retrieveRoomOccupants();
      this.spaceService.determineRetrievedCategoryCode(this.spaceService.selectedRoom.categoryCodeRef.id);
      this.spaceService.determineRetrievedCurrentAndDesignRoomTypeAndCode(this.spaceService.selectedRoom.currentSpaceTypeRef);
      this.spaceService.setRoomHazards(this.spaceService.selectedRoom);
      this.spaceService.determineExistingHazards();

      if (goToDetails) {
        if (this.utilService.isNullOrEmpty(navigateToRoute)) {
          this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SPACE_VIEW); // Room Details page
        } else {
          this.navigationService.navigateTo(navigateToRoute); // Custom destination page.
        }
      } else {
        this.spaceService.refreshSpaceDetailsDataRequired$.next(true);
      }
      if (this.spaceRelatedRecordsTabPaneComponent) {
        this.spaceRelatedRecordsTabPaneComponent.refreshRelatedRecords();
      }
      if (this.spaceAttachmentsComponent) {
        this.spaceAttachmentsComponent.refreshAttachments();
      }
      if (this.spaceDrawingComponent) {
        this.spaceDrawingComponent.refreshDrawing();
      }
    });
  }
}
