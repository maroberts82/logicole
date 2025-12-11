import {Injectable, ViewChild} from '@angular/core';
import {BehaviorSubject, Observable} from 'rxjs';

import {ArraySortPipePipe} from '../../../pipes/array-sort-pipe.pipe';
import {LcDataWrapperComponent} from '@lc-common-components';
import {StringArrayCaseInsensitiveSortPipe} from '../../../pipes/string-array-case-insensitive-sort.pipe';

import {FacilityApiService} from './facility-api.service';
import {LoggerService} from 'app/services/logger/logger.service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {OrganizationApiService} from '../../organization/services/organization-api.service';
import {RealPropertyLookupService} from './real-property-lookup.service';
import {SpaceApiService} from './space-api.service';
import {SpaceLookupService} from './space-lookup.service';
import {UtilService} from '../../../services/util.service';
import {WorkOrdersApiService} from '../../work-orders/services/work-orders-api.service';

import {Attachment, Note} from '@lc-app-models';
import {AttributeTypeRef} from '../space/models/attribute-type-ref.model';
import {CategoryCode} from '../models/category-code.model';
import {CleaningRequirementRef} from '../space/models/cleaning-requirement-ref.model';
import {Facility} from '../models/facility.model';
import {HazardTypeRef} from '../space/models/hazard-type-ref.model';
import {Occupant} from '../space/models/occupant.model';
import {OccupantSummary} from '../space/models/occupant-summary.model';
import {Room} from '../space/models/space.model';
import {RoomAdditional} from '../space/models/room-additional.model';
import {RoomAttribute} from '../space/models/room-attribute.model';
import {RoomClassification} from '../space/models/room-classification.model';
import {RoomCleaningRequirement} from '../space/models/room-cleaning-requirement.model';
import {SpaceCode} from '../space/models/space-code.model';
import {RoomCommunication} from '../space/models/room-communication.model';
import {RoomDataDrop} from '../space/models/room-data-drop.model';
import {RoomHazard} from '../space/models/room-hazard.model';
import {RoomHeader} from '../space/models/room-header.model';
import {RoomMeasurement} from '../space/models/room-measurement.model';
import {RoomRecordAudit} from '../space/models/room-record-audit.model';
import {RoomSummary} from '../space/models/room-summary.model';
import {SpaceType} from '../space/models/space-type.model';
import {SpaceTypeRef} from '../space/models/space-type-ref.model';
import {SearchCriterion} from '../../../models/search-criterion.model';
import {SearchInput} from '../../../models/search-input.model';
import {Floor} from '../space/models/floor.model';
import {Zone} from '../space/models/zone.model';
import {RouteConstants, RouteInfo} from '@lc-constants/*';
import {AssetSummary} from '../../asset/asset-management/models/asset-summary.model';
import {WorkOrder} from '../../work-orders/models/work-order.model';
import {map} from 'rxjs/operators';
import {DmisIdRef} from '../models/dmis-id-ref.model';
import {FacilityAllocation} from '../models/facility-allocation.model';
import {DatePipe} from '@angular/common';
import {AuditSearch} from '../space/models/audit-search.model';
import {TagRef} from '../../../models/tag-ref.model';
import {BulkUpdateResults} from '../models/bulk-update-results';
import {RoomHazardRecord} from '../space/models/room-hazard-record.model';
import {FacCode} from '../models/fac-code.model';

@Injectable({
  providedIn: 'root'
})
export class SpaceService {

  public readonly FEET_PER_METER: number = 3.28084;
  public readonly SQUARE_FEET_UNIT: string = 'SF - Square Feet';
  public readonly FEET_UNIT: string = 'FT - Feet';

  public areOccupantsLoading: boolean = false;
  public arePhoneClassLoading: boolean = false;
  public areRoomsLoading: boolean = false;

  public occupantsRoomRecordWrapperComponent: LcDataWrapperComponent;
  public roomsWrapperComponent: LcDataWrapperComponent;

  public ACTIVE: string = 'ACTIVE';
  public INACTIVE: string = 'INACTIVE';
  public ALL: string = 'ALL';

  public dashboardSelection: string = '';

  public occupantsStatus: string = this.ACTIVE;
  public roomSummariesStatus: string = this.ACTIVE;

  public allRoomSummaries: RoomSummary[] = [];
  public displayedRoomSummaries: RoomSummary[] = [];
  public selectedRoomSummaries: RoomSummary[] = [];
  public currentRoomPosition: number = 0;

  public selectedRoom: Room = new Room();
  public editHazards: Array<RoomHazardRecord> = [];
  public hazards: Array<RoomHazardRecord> = [];
  public selectedFacilityOnRoomManagementView: Facility = null;

  public addingNewSpaceLikeSelectedSpace: boolean = false;

  public allCurrentOccupants: OccupantSummary[] = [];
  public displayedCurrentOccupants: OccupantSummary[] = [];
  public currentActiveOccupants: Occupant[] = [];
  public currentOccupantRoomRecords: Room[] = [];
  public currentOccupantPosition: number = 0;

  public selectedOccupant: Occupant = new Occupant();
  public selectedOccupants: OccupantSummary[] = [];

  public attributeTypes: AttributeTypeRef[] = [];
  public categoryCodes: CategoryCode[] = [];
  public facilityFunctionCategoryCodes: CategoryCode[] = [];
  public cleaningRequirements: CleaningRequirementRef[] = [];
  public dmisIdList: Array<any>;
  public hazardTypes: HazardTypeRef[] = [];
  public existingHazards: Array<RoomHazardRecord> = [];
  public phoneClass: string[] = [];
  public spaceTypes: SpaceType[] = [];
  public spaceMeasurementUnits: string[] = [];

  public loadingAttributeTypes: boolean;
  public loadingCategoryCodes: boolean = false;
  public loadingFacilityFunctionCategoryCodes: boolean = false;
  public loadingCleaningRequirements: boolean;
  public loadingHazardTypes: boolean;
  public loadingOccupantAddress: boolean = false;
  public loadingSpaceTypes: boolean;
  public loadingSpaceMeasurementUnits: boolean = false;
  public loadingAssetsList: boolean = false;

  public editingAnyRoomComponent: boolean = false;
  public editingAnyOccupantComponent: boolean = false;

  public primarySharedOccupant: string = '';
  public primarySharedSpace: number = 0;

  public refreshSpaceManagementDataRequired$ = new BehaviorSubject<boolean>(false);
  public refreshDiscrepanciesRequired$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshSpaceDetailsDataRequired$ = new BehaviorSubject<boolean>(false);
  public refreshAssetsList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshWorkOrdersList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshProjectsList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshRequirementsList$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public refreshSpaceOccupants$: BehaviorSubject<boolean> = new BehaviorSubject<boolean>(false);
  public facCodes: FacCode[];

  constructor(private logger: LoggerService,
              private utilService: UtilService,
              private datePipe: DatePipe,
              private arraySortPipe: ArraySortPipePipe,
              private stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              private facilityApiService: FacilityApiService,
              public realPropertyLookupService: RealPropertyLookupService,
              private organizationApiService: OrganizationApiService,
              private spaceApiService: SpaceApiService,
              private spaceLookupService: SpaceLookupService,
              public workOrdersApiService: WorkOrdersApiService,
              public notificationService: NotificationService,
              private navigationService: StateNavigationService) {
    this.logger.debug(`starting RoomService`);
    this.loadAttributeTypes();
    this.loadCategoryCodes();
    this.loadFacCodes();
    this.loadCleaningRequirements();
    this.loadHazardTypes();
    this.loadRoomTypes();
    this.loadSpaceMeasurementUnits();
  }

  // Load Methods - Initial length checks are used to load data one time only
  public loadAttributeTypes() {
    if (this.attributeTypes.length === 0) {
      this.loadingAttributeTypes = true;
      this.spaceLookupService.getAttributeTypeRefs().subscribe(refs => {
        this.attributeTypes = refs;
        this.loadingAttributeTypes = false;
      });
    }
  }

  public loadCategoryCodes(): void {
    if (this.categoryCodes.length === 0) {
      this.loadingCategoryCodes = true;
      this.facilityApiService.getCategoryCodes().subscribe((codes) => {
        this.categoryCodes = codes;
        // this.logger.debug(`loadCategoryCodes() this.categoryCodes: ${JSON.stringify(this.categoryCodes)}`);
        this.loadingCategoryCodes = false;
      });
    }
  }

  public loadFacCodes(): void {
    this.facilityApiService.getFacCodes().subscribe((codes) => {
      this.facCodes = codes;
    });
  }

  public loadFacilityFunctionCategoryCodes(facilityId: string): void {
    this.facilityFunctionCategoryCodes = [];
    this.loadingFacilityFunctionCategoryCodes = true;
    this.facilityApiService.getFacilityFunctionByFacilityId(facilityId).subscribe((facilityFunctions) => {
      this.realPropertyLookupService.getCategoryCodesByIds(facilityFunctions.map(facilityFunction => facilityFunction.categoryCodeId)).subscribe(categoryCodes => {
        categoryCodes.forEach(categoryCode => {
          this.facilityFunctionCategoryCodes.push(new CategoryCode(categoryCode));
        });
      });
      this.loadingFacilityFunctionCategoryCodes = false;
    });
  }

  public getFacilityAllocationsById(facilityId: string): Observable<FacilityAllocation[]> {
    return this.facilityApiService.getFacilityAllocationByFacilityId(facilityId);
  }

  public getFacilityAllocations(): Observable<FacilityAllocation[]> {
    return this.facilityApiService.getFacilityAllocationByFacilityId(this.selectedRoom.facilityRef.id);
  }

  public getInitialFacilityAllocations(facilityId: string): Observable<FacilityAllocation[]> {
    this.selectedRoom.facilityRef.id = facilityId;
    return this.facilityApiService.getFacilityAllocationByFacilityId(this.selectedRoom.facilityRef.id);
  }
  public removeDuplicateDmisIds(dmisIds: DmisIdRef[]): DmisIdRef[] {
    const returnedDmisIds: DmisIdRef[] = [];
    const existingDmisIds: Array<string> = [];
    for (let i = 0; i < dmisIds.length; i++) {
      const indexedDmisId: string = dmisIds[i].dmisId;
      if (existingDmisIds.indexOf(indexedDmisId) === -1 && indexedDmisId !== null) {
        existingDmisIds.push(indexedDmisId);
        returnedDmisIds.push(dmisIds[i]);
      }
    }
    return returnedDmisIds;
  }

  public removeDuplicateCategoryCodes(categoryCodes: CategoryCode[]): CategoryCode[] {
    const returnedCategoryCodes: CategoryCode[] = [];
    const existingCategoryCodeNames: Array<string> = [];
    for (let i = 0; i < categoryCodes.length; i++) {
      const indexedCategoryCodeName: string = categoryCodes[i].name;
      if (existingCategoryCodeNames.indexOf(indexedCategoryCodeName) === -1) {
        existingCategoryCodeNames.push(indexedCategoryCodeName);
        returnedCategoryCodes.push(categoryCodes[i]);
      }
    }
    return returnedCategoryCodes;
  }

  public loadCleaningRequirements(): void {
    if (this.cleaningRequirements.length === 0) {
      this.loadingCleaningRequirements = true;
      this.spaceLookupService.getCleaningRequirementRefs().subscribe(refs => {
        this.cleaningRequirements = refs;
        for (let i = 0; i < this.cleaningRequirements.length; i++) {
          this.cleaningRequirements[i].codeDashDescription = this.cleaningRequirements[i].code + ' - ' + this.cleaningRequirements[i].description;
        }
        this.utilService.sortByName(this.cleaningRequirements, 'codeDashDescription');
        this.loadingCleaningRequirements = false;
      });
    }
  }

  public loadHazardTypes() {
    if (this.hazardTypes.length === 0) {
      this.loadingHazardTypes = true;
      this.spaceLookupService.getHazardTypeRefs().subscribe(refs => {
        this.hazardTypes = refs;
        this.loadingHazardTypes = false;
      });
    }
  }

  public determineExistingHazards() {
    this.existingHazards = [];
    for (const hazard of this.hazards) {
      if (hazard.exists) {
        this.existingHazards.push(hazard);
      }
    }
  }

  public loadPhoneClass() {
    this.arePhoneClassLoading = true;
    this.phoneClass = [];
    this.spaceLookupService.getAllPhoneClass().subscribe(phoneClasses => {
      this.phoneClass = phoneClasses;
      this.arePhoneClassLoading = false;
    }, error => {
      this.arePhoneClassLoading = false;
    });
    this.arePhoneClassLoading = false;
  }

  public loadRoomTypes() {
    if (this.spaceTypes.length === 0) {
      this.loadingSpaceTypes = true;
      this.spaceLookupService.getRoomTypes().subscribe(refs => {
        this.spaceTypes = refs;
        this.spaceTypes.sort((spaceType1, spaceType2) => {
          return spaceType1.name.localeCompare(spaceType2.name);
        });

        this.loadingSpaceTypes = false;
      });
    }
  }

  public loadSpaceMeasurementUnits() {
    if (this.spaceMeasurementUnits.length === 0) {
      this.loadingSpaceMeasurementUnits = true;
      this.spaceLookupService.getSpaceMeasurementUnits().subscribe(units => {
        this.spaceMeasurementUnits = units;
        this.loadingSpaceMeasurementUnits = false;
      });
    }
  }

  public loadActiveOccupants(siteId: string) {
    this.currentActiveOccupants = [];
    this.spaceApiService.getActiveOccupantsBySite(siteId).subscribe(occupants => {
      for (let i = 0; i < occupants.length; i++) {
        this.currentActiveOccupants[i] = new Occupant(occupants[i]);
        this.currentActiveOccupants[i].isActiveFormatted = this.utilService.getActiveFormatted(occupants[i].isActive);
      }
      this.currentActiveOccupants = this.stringArrayCaseInsensitiveSortPipe.transform(this.currentActiveOccupants, 'customerId');
    });
  }

  public loadOccupantsRoomRecords(selectedStatus: string) {
    this.areRoomsLoading = true;
    this.currentOccupantRoomRecords = [];
    this.spaceApiService.getRoomsByOccupantIdAndStatus(this.selectedOccupant.id, selectedStatus).subscribe(rooms => {
      for (let i = 0; i < rooms.length; i++) {
        this.currentOccupantRoomRecords[i] = new Room(rooms[i]);
        this.currentOccupantRoomRecords[i].isRoomActiveFormatted = this.utilService.getActiveFormatted(this.currentOccupantRoomRecords[i].isRecordActive);
      }
      this.currentOccupantRoomRecords = this.stringArrayCaseInsensitiveSortPipe.transform(this.currentOccupantRoomRecords, 'identifier');
      this.occupantsRoomRecordWrapperComponent.populateDataList(this.currentOccupantRoomRecords);
      this.areRoomsLoading = false;
    }, error => {
      this.areRoomsLoading = false;
    });
    this.areRoomsLoading = false;
  }

  public getOccupantsSearchResultsAndAggregations(searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.spaceApiService.getOccupantsSearchResultsAndAggregations(searchInput);
  }

  public loadRoomSummaries(facilityId: string, selectedStatus: string): Observable<RoomSummary[]> {
    return this.spaceApiService.getRoomSummariesByFacilityId(facilityId, selectedStatus);
  }

  public searchRoomSummaries(searchInput: String) {
    this.areRoomsLoading = true;
    this.allRoomSummaries = [];
    this.spaceApiService.searchRoomSummaries(searchInput).subscribe(roomSummaries => {
      for (let i = 0; i < roomSummaries.length; i++) {
        this.allRoomSummaries[i] = new RoomSummary(roomSummaries[i]);
        this.allRoomSummaries[i].isRoomActiveFormatted = this.utilService.getActiveFormatted(this.allRoomSummaries[i].isRoomActive);
      }
      this.allRoomSummaries = this.stringArrayCaseInsensitiveSortPipe.transform(this.allRoomSummaries, 'roomName');
      this.roomsWrapperComponent.populateDataList(this.allRoomSummaries);
      this.areRoomsLoading = false;
    }, error => {
      this.areRoomsLoading = false;
    });
    this.areRoomsLoading = false;
  }

  public getRoomSearchResultsAndAggregations(searchText: string, searchCriteria: SearchCriterion[]) {
    const searchInput = new SearchInput();
    searchInput.searchText = searchText;
    searchInput.searchCriteria = searchCriteria;
    return this.spaceApiService.getRoomSearchResultsAndAggregations(searchInput);
  }

  public getRoomSummariesByAuditDateRange(startDate: Date, endDate: Date): Observable<RoomSummary[]> {
    const auditSearch: AuditSearch = new AuditSearch();

    if (!this.utilService.isNullOrEmpty(startDate)) {
      auditSearch.startDate = startDate;
    }
    if (!this.utilService.isNullOrEmpty(endDate)) {
      auditSearch.endDate = endDate;
    }
    return this.spaceApiService.getRoomSummariesByAuditDateRange(auditSearch);
  }

  public setSelectedOccupant(occupant) {
    this.selectedOccupant = new Occupant(occupant);
    this.logger.debug(`this.selectedOccupant: ${JSON.stringify(this.selectedOccupant)}`);
  }

  public retrieveRoom(roomSummary: RoomSummary, goToDetails: boolean, navigateToRoute?: RouteInfo): void {
    this.editingAnyRoomComponent = false;
    this.addingNewSpaceLikeSelectedSpace = false;
    // use id to retrieve the complete Room record
    this.getRoomById(roomSummary.id).subscribe(room => {
      this.setSelectedRoom(room);
      // retrieve info associated with the room that isn't currently in the Room record passed from BT to PT
      this.retrieveRoomOccupants();
      this.determineRetrievedCategoryCode(this.selectedRoom.categoryCodeRef.id);
      this.determineRetrievedCurrentAndDesignRoomTypeAndCode(this.selectedRoom.currentSpaceTypeRef);
      if (goToDetails) {
        if (this.utilService.isNullOrEmpty(navigateToRoute)) {
          this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SPACE_VIEW); // Room Details page
        } else {
          this.navigationService.navigateTo(navigateToRoute); // Custom destination page.
        }
      } else {
        this.refreshSpaceDetailsDataRequired$.next(true);
      }
    });
  }

  public setRoomHazards(room: Room): void {
  this.selectedRoom = new Room(room);
  this.createCompleteArrayOfRoomHazards();
  this.mapHazardTypeRefsToRoomHazardRecords();
  this.determineExistingHazards();
  this.displayCategoryValues(room);
}

    public buildEditHazards(): void {
      this.editHazards = [];
      for (const hazard of this.hazards) {
        const newEditHazard = new RoomHazardRecord(hazard);
        this.editHazards.push(newEditHazard);
      }
    }

  public createCompleteArrayOfRoomHazards() {
    this.hazards = [];
    for (const hazardType of this.hazardTypes) {
      const roomHazardRecord: RoomHazardRecord = new RoomHazardRecord();
      roomHazardRecord.id = hazardType.id;
      roomHazardRecord.name = hazardType.name;
      this.hazards.push(roomHazardRecord);
    }
  }

  public mapHazardTypeRefsToRoomHazardRecords() {
    for (const hazard of this.hazards) {
      hazard.exists = false;
      for (const roomHazard of this.selectedRoom.hazards) {
        const hazardName = roomHazard.hazardTypeRef.name;
        if (hazard.name === hazardName) {
          hazard.exists = true;
          hazard.comments = roomHazard.comments;
        }
      }
    }
  }

  public displaySingleRoom(roomSummary: RoomSummary): void {
    this.selectedRoomSummaries = [];
    this.retrieveRoom(roomSummary, true);
  }

  public setSelectedRoom(room) {
    this.selectedRoom = new Room(room);
    // this.logger.debug(`setSelectedRoom() this.selectedRoom: ${JSON.stringify(this.selectedRoom)}`);
  }

  public setOccupantActive(id): Observable<Occupant> {
    return this.spaceApiService.setOccupantActive(id);
  }

  public setOccupantInactive(id): Observable<Occupant> {
    return this.spaceApiService.setOccupantInactive(id);
  }

  public setRoomActive(id): Observable<BulkUpdateResults> {
    return this.spaceApiService.setRoomActive(id);
  }

  public setRoomInactive(id): Observable<BulkUpdateResults> {
    return this.spaceApiService.setRoomInactive(id);
  }

  public retrieveRoomOccupants() {
    this.spaceApiService.getOccupantsByRoomId(this.selectedRoom.id).subscribe(occupants => {
      this.selectedRoom.retrievedOccupants = occupants;
      this.setShowWarning();
    });
  }

  private setShowWarning() {
    this.selectedRoom.showPrimaryOccupantWarning = false;
    this.findPrimaryOccupantDetails(this.selectedRoom);
    for (let i = 0; i < this.selectedRoom.retrievedOccupants.length; i++) {
      if (!this.selectedRoom.retrievedOccupants[i].isPrimary && (this.selectedRoom.retrievedOccupants[i].sharedSpace >= this.primarySharedSpace)) {
        this.selectedRoom.showPrimaryOccupantWarning = true;
      }
    }
  }

  private findPrimaryOccupantDetails(selectedRoom) {
    for (let i = 0; i < this.selectedRoom.retrievedOccupants.length; i++) {
      if (this.selectedRoom.retrievedOccupants[i].isPrimary) {
        this.primarySharedSpace = this.selectedRoom.retrievedOccupants[i].sharedSpace;
        this.primarySharedOccupant = this.selectedRoom.retrievedOccupants[i].customerName;
        this.selectedRoom.primaryOccupant = this.primarySharedOccupant + ' (' + this.primarySharedSpace + '%)';
        break;
      }
    }
  }

  public determineRetrievedCategoryCode(categoryCodeId: string) {
    if (this.utilService.isNullOrEmpty(categoryCodeId)) {
      this.selectedRoom.retrievedCategoryCode = new CategoryCode();
    } else {
      this.realPropertyLookupService.getCategoryCodeById(categoryCodeId).subscribe(result => {
        this.selectedRoom.retrievedCategoryCode = result;
      });
    }
  }

  public determineRetrievedCurrentAndDesignRoomTypeAndCode(spaceTypeRef: SpaceTypeRef) {
    if (this.utilService.isNullOrEmpty(spaceTypeRef.id)) {
      this.selectedRoom.retrievedCurrentRoomType = new SpaceType();
      this.selectedRoom.retrievedCurrentRoomType.id = this.selectedRoom.currentSpaceTypeRef.id;
      this.selectedRoom.retrievedCurrentRoomType.name = this.selectedRoom.currentSpaceTypeRef.name;

      this.selectedRoom.retrievedCurrentRoomType.subtypes = [];
      this.selectedRoom.retrievedCurrentCode = new SpaceCode();
    } else {
      this.spaceLookupService.getRoomTypeById(spaceTypeRef.id).subscribe(result => {
        this.selectedRoom.retrievedCurrentRoomType = result;
        this.determineRetrievedCurrentCode();
        this.determineRetrievedDesignRoomType(this.selectedRoom.designSpaceTypeRef);
      });
    }
  }

  public determineRetrievedDesignRoomType(spaceTypeRef: SpaceTypeRef) {
    if (this.utilService.isNullOrEmpty(spaceTypeRef.id)) {
      this.selectedRoom.retrievedDesignRoomType = new SpaceType();
      this.selectedRoom.retrievedDesignRoomType.id = this.selectedRoom.designSpaceTypeRef.id;
      this.selectedRoom.retrievedDesignRoomType.name = this.selectedRoom.designSpaceTypeRef.name;
      this.selectedRoom.retrievedDesignRoomType.subtypes = [];
      this.selectedRoom.retrievedDesignCode = new SpaceCode();
    } else if (spaceTypeRef.id === this.selectedRoom.currentSpaceTypeRef.id) {
      // no need to call BT
      this.selectedRoom.retrievedDesignRoomType = new SpaceType(this.selectedRoom.retrievedCurrentRoomType);
      this.determineRetrievedDesignCode();
      this.logger.debug(`determineRetrievedDesignRoomType() no BT call this.selectedRoom: ${JSON.stringify(this.selectedRoom)}`);
    } else {
      this.spaceLookupService.getRoomTypeById(spaceTypeRef.id).subscribe(result => {
        this.selectedRoom.retrievedDesignRoomType = result;
        this.determineRetrievedDesignCode();
        this.logger.debug(`determineRetrievedDesignRoomType() this.selectedRoom: ${JSON.stringify(this.selectedRoom)}`);
      });
    }
  }

  public determineRetrievedCurrentCode() {
    this.selectedRoom.retrievedCurrentCode = new SpaceCode();
    if (this.selectedRoom.retrievedCurrentRoomType !== null && this.selectedRoom.retrievedCurrentRoomType.subtypes !== null) {
      // the selectedRoom.currentCode should be one of the retrievedCurrentRoomType.subtypes
      for (let i: number = 0; i < this.selectedRoom.retrievedCurrentRoomType.subtypes.length; i++) {
        if (this.selectedRoom.retrievedCurrentRoomType.subtypes[i].code === this.selectedRoom.currentCode) {
          this.selectedRoom.retrievedCurrentCode = this.selectedRoom.retrievedCurrentRoomType.subtypes[i];
          // this.logger.debug(`determineRetrievedCurrentCode() this.selectedRoom.retrievedCurrentCode: ${JSON.stringify(this.selectedRoom.retrievedCurrentCode)}`);
        }
      }
    }
  }

  public determineRetrievedDesignCode() {
    this.selectedRoom.retrievedDesignCode = new SpaceCode();
    if (this.selectedRoom.retrievedDesignRoomType !== null && this.selectedRoom.retrievedDesignRoomType.subtypes !== null) {
      // the selectedRoom.designCode should be one of the retrievedDesignRoomType.subtypes
      for (let i: number = 0; i < this.selectedRoom.retrievedDesignRoomType.subtypes.length; i++) {
        if (this.selectedRoom.retrievedDesignRoomType.subtypes[i].code === this.selectedRoom.designCode) {
          this.selectedRoom.retrievedDesignCode = this.selectedRoom.retrievedDesignRoomType.subtypes[i];
          // this.logger.debug(`determineRetrievedDesignCode() this.selectedRoom.retrievedDesignCode: ${JSON.stringify(this.selectedRoom.retrievedDesignCode)}`);
        }
      }
    }
  }

  public isRoomNumberUnique(facilityId: string, roomId: string, roomNum: string): Observable<boolean> {
    return this.spaceApiService.isRoomNumberUnique(facilityId, roomId, roomNum);
  }

  public createRoom(room: Room): Observable<Room> {
    return this.spaceApiService.createRoom(room);
  }

  public createOccupant(occupant: Occupant): Observable<Occupant> {
    return this.spaceApiService.createOccupant(occupant);
  }

  public updateOccupant(occupant: Occupant): Observable<Occupant> {
    return this.spaceApiService.updateOccupant(occupant);
  }

  public updateRoomAdditional(roomAdditional: RoomAdditional): Observable<Room> {
    return this.spaceApiService.updateRoomAdditional(roomAdditional);
  }

  public updateRoomAttributes(roomId: string, attributes: RoomAttribute[]): Observable<Room> {
    return this.spaceApiService.updateRoomAttributes(roomId, attributes);
  }

  public updateRoomClassification(roomClassification: RoomClassification): Observable<Room> {
    return this.spaceApiService.updateRoomClassification(roomClassification);
  }

  public updateRoomCleaningRequirement(roomCleaningRequirement: RoomCleaningRequirement): Observable<Room> {
    return this.spaceApiService.updateRoomCleaningRequirement(this.selectedRoom.id, roomCleaningRequirement);
  }

  public updateRoomCommunication(roomCommunication: RoomCommunication): Observable<Room> {
    return this.spaceApiService.updateRoomCommunication(roomCommunication);
  }

  public updateRoomDataDrops(roomId: string, roomDataDrops: RoomDataDrop[]): Observable<Room> {
    return this.spaceApiService.updateRoomDataDrops(roomId, roomDataDrops);
  }

  public updateRoomHazards(roomId: String, roomHazards: RoomHazard[]): Observable<Room> {
    return this.spaceApiService.updateRoomHazards(roomId, roomHazards);
  }

  public updateRoomHeader(roomHeader: RoomHeader): Observable<Room> {
    return this.spaceApiService.updateRoomHeader(roomHeader);
  }

  public updateRoomMeasurement(roomMeasurement: RoomMeasurement): Observable<Room> {
    return this.spaceApiService.updateRoomMeasurement(this.selectedRoom.id, roomMeasurement);
  }

  public updateRoomOccupancy(roomId: string, occupants: OccupantSummary[]): Observable<Room> {
    return this.spaceApiService.updateRoomOccupancy(roomId, occupants);
  }

  public updateRoomRecordAudit(roomRecordAudit: RoomRecordAudit): Observable<Room> {
    return this.spaceApiService.updateRoomRecordAudit(roomRecordAudit);
  }

  public saveRoomNote(roomId: String, noteToSave: Note) {
    return this.spaceApiService.saveRoomNote(roomId, noteToSave);
  }

  public deleteRoomNote(roomId: String, noteId: String) {
    return this.spaceApiService.deleteRoomNote(roomId, noteId);
  }

  public saveAttachment(attachment: Attachment): Observable<Attachment> {
    return this.spaceApiService.saveAttachment(this.selectedRoom.id, attachment);
  }

  public removeAttachment(fileId: String): Observable<boolean> {
    return this.spaceApiService.removeAttachment(this.selectedRoom.id, fileId);
  }

  public getMaxUploadSize() {
    return this.spaceApiService.getMaxUploadSize();
  }

  public displayCategoryValues(room: Room) {
    this.retrieveRoomOccupants();
    if (room.categoryCodeRef != null) {
       this.determineRetrievedCategoryCode(room.categoryCodeRef.id);
    }
    if (room.currentSpaceTypeRef != null) {
      this.determineRetrievedCurrentAndDesignRoomTypeAndCode(room.currentSpaceTypeRef);
    }
  }

  public getRoomById(id): Observable<Room> {
    return this.spaceApiService.getRoomById(id);
  }

  public getFloorsByFacilityId(facilityId: string): Observable<Array<Floor>> {
    return this.spaceApiService.getFloorsByFacilityId(facilityId);
  }

  public getZonesByFacilityId(facilityId: string): Observable<Array<Zone>> {
    return this.spaceApiService.getZonesByFacilityId(facilityId);
  }

  public getRoomNames(): Observable<Array<string>> {
    return this.spaceApiService.getRoomNames();
  }

  public getSpaceTags(): Observable<TagRef[]> {
    return this.spaceApiService.getSpaceTags();
  }

  public getActiveOccupantsBySite(siteId: string): Observable<Occupant[]> {
    return this.spaceApiService.getActiveOccupantsBySite(siteId);
  }

  public currentRoomChanged(selectedPos: number) {
    this.currentRoomPosition = selectedPos;
  }

  public currentOccupantChanged(selectedPos: number) {
    this.currentOccupantPosition = selectedPos;
  }

  public getMaxRoomAttachmentSize() {
    return this.spaceApiService.getMaxRoomAttachmentSize();
  }

  public getRpieAssetsForSpace(facilityId: string, roomId: string): Observable<AssetSummary[]> {
    return this.spaceApiService.getRpieAssetsForSpace(facilityId, roomId);
  }

  public getRoomSummariesByIds(roomIds: string[]): Observable<RoomSummary[]> {
    return this.spaceApiService.getRoomSummariesByIds(roomIds);
  }

  public getZonesByIds(zoneIds: string[]): Observable<Zone[]> {
    return this.spaceApiService.getZonesByIds(zoneIds);
  }

  public getRoomSummariesByFacilityIds(facilityIds: string[]): Observable<RoomSummary[]> {
    return this.spaceApiService.getRoomSummariesByFacilityIds(facilityIds);
  }

  public getZonesByFacilityIds(facilityIds: string[]): Observable<Zone[]> {
    return this.spaceApiService.getZonesByFacilityIds(facilityIds);
  }

  public getFloorById(floorId: string): Observable<Floor> {
    if (!this.utilService.isNullOrUndefined(floorId)) {
      return this.spaceApiService.getFloorById(floorId);
    }
  }

  public getWorkOrdersByRoomId(roomId: string): Observable<WorkOrder[]> {
    return this.spaceApiService.getWorkOrdersByRoomId(roomId)
      .pipe(map(workOrders => this.workOrdersApiService.mapWorkOrdersToBeWorkItems(workOrders)));
  }

  public getDocumentTypes(): Observable<string[]> {
    return this.spaceApiService.getDocumentTypes();
  }
}
