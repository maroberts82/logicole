import {Injectable} from '@angular/core';
import {LoggerService} from 'app/services/logger/logger.service';
import {RoomHazardUpdate} from '../space/models/room-hazard-update.model';
import {TextValue} from '../../../models/text-value.model';
import {SpaceApiService} from './space-api.service';
import {RoomAttributeUpdate} from '../space/models/room-attribute-update.model';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {UtilService} from '../../../services/util.service';
import {Floor} from '../space/models/floor.model';
import {SpaceService} from './space.service';
import {RoomOccupancyUpdate} from '../space/models/room-occupancy-update.model';
import {FacilityApiService} from './facility-api.service';
import {Facility} from '../models/facility.model';
import {Room} from '../space/models/space.model';
import {CategoryCode} from '../models/category-code.model';
import {CleaningRequirementRef} from '../space/models/cleaning-requirement-ref.model';
import {MultiRoomBulkUpdate} from '../space/models/multi-room-bulk-update.model';
import {BulkDataFieldUpdate} from '../space/models/bulk-data-field-update.model';
import {BulkFieldUpdateValue} from '../space/models/bulk-field-update-value.model';
import {NotificationService} from '@lc-services/*';
import {Occupant} from '../space/models/occupant.model';
import {StringArrayCaseInsensitiveSortPipe} from '../../../pipes/string-array-case-insensitive-sort.pipe';
import {RoomZoneUpdate} from '../space/models/room-zone-update.model';
import {RoomCodeDropdown} from '../space/models/room-code-dropdown.model';
import {SpaceType} from '../space/models/space-type.model';
import {BulkUpdateResults} from '../models/bulk-update-results';
import {DmisIdRef} from '../models/dmis-id-ref.model';
import {Tag} from '../../utilities/tag-management/models/tag.model';
import {RoomTagUpdate} from '../space/models/room-tag-update.model';

@Injectable({
  providedIn: 'root'
})
export class SpaceBulkUpdateService {

  public ATTRIBUTES: string = 'Attributes';
  public AUDIT_DATA: string = 'Audit Data';
  public CATEGORY_CODE: string = 'Category Code';
  public CLEANING_REQUIREMENT: string = 'Cleaning Requirement';
  public CURRENT_ROOM_TYPE_AND_CODE: string = 'Current Room Type and Code';
  public DESIGN_ROOM_TYPE_AND_CODE: string = 'Design Room Type and Code';
  public DMIS: string = 'Defense Medical Information System (DMIS)';
  public FLOOR: string = 'Floor';
  public HAZARDS: string = 'Hazards';
  public NAME: string = 'Name';
  public PRIMARY_OCCUPANT: string = 'Primary Occupant';
  public RECORD_STATUS: string = 'Record Status';
  public SHARED_OCCUPANCY: string = 'Shared Occupancy';
  public SIGNAGE_NAME: string = 'Signage Name';
  public TAG: string = 'Tag';
  public VACANT: string = 'Vacant';
  public ZONES: string = 'Zones';

  public attributeGroupLabel: string = 'Group';
  public attributeNameLabel: string = 'Name';
  public attributeValueLabel: string = 'Value';
  public auditDateLabel: string = 'Last Audit Date';
  public auditByLabel: string = 'Last Audit By';
  public categoryCodeLabel: string = 'Category Code';
  public categoryCodeFacLabel: string = 'Facility Analysis Category (FAC)';
  public cleaningRequirementLabel: string = 'Cleaning Requirement';
  public currentCodeLabel: string = 'Current Code - Description';
  public currentTypeLabel: string = 'Current Type';
  public designCodeLabel: string = 'Design Code - Description';
  public designTypeLabel: string = 'Design Type';
  public dmisLabel: string = 'Defense Medical Information System ID - Name';
  public floorLabel: string = 'Floor Number';
  public hazardLabel: string = 'Hazard';
  public hazardCommentsLabel: string = 'Comments';
  public nameLabel: string = 'Name';
  public occupancyServiceLabel: string = 'Service ID - Service Name';
  public occupancySharedSpaceLabel: string = '% Shared Space';
  public recordStatusLabel: string = 'Record Status';
  public signageNameLabel: string = 'Signage Name';
  public tagLabel: string = 'Tag';
  public vacantLabel: string = 'Vacant';
  public zoneLabel: string = 'Zone Type - Zone Name';

  public isAttributesSelected: boolean = false;
  public isAuditDataSelected: boolean = false;
  public isCategoryCodeSelected: boolean = false;
  public isCleaningRequirementSelected: boolean = false;
  public isCurrentRoomTypeSelected: boolean = false;
  public isDesignRoomTypeSelected: boolean = false;
  public isDmisSelected: boolean = false;
  public isFloorSelected: boolean = false;
  public isHazardsSelected: boolean = false;
  public isNameSelected: boolean = false;
  public isPrimaryOccupantSelected: boolean = false;
  public isRecordStatusActiveSelected: boolean = false;
  public isRecordStatusInactiveSelected: boolean = false;
  public isSharedOccupancySelected: boolean = false;
  public isSignageNameSelected: boolean = false;
  public isTagSelected: boolean = false;
  public isVacantSelected: boolean = false;
  public isZonesSelected: boolean = false;

  public selectedRooms: Room[] = [];
  public areRoomsInSameSite: boolean = false;
  public areOccupantsLoading: boolean = false;
  public retrievedOccupants: Occupant[] = [];
  public displayedOccupants: RoomOccupancyUpdate[] = [];
  public selectedRoomFacilities: Facility[] = [];
  public selectedRoomSiteIds: string[] = [];
  public spaceBulkUpdateConfirmHeaderText: string = '';
  public spaceBulkUpdateResults: BulkUpdateResults = new BulkUpdateResults();

  public roomBulkUpdates: BulkDataFieldUpdate[] = [];
  public roomAttributeUpdates: RoomAttributeUpdate[] = [];
  public roomCleaningRequirementUpdate: CleaningRequirementRef = new CleaningRequirementRef();
  public roomCurrentRoomTypeUpdate: SpaceType = new SpaceType();
  public roomCurrentCodeUpdate: RoomCodeDropdown = new RoomCodeDropdown();
  public roomDesignRoomTypeUpdate: SpaceType = new SpaceType();
  public roomDesignCodeUpdate: RoomCodeDropdown = new RoomCodeDropdown();
  public selectedServiceAgencyCode: string = '';
  public roomCategoryCodeUpdate: CategoryCode = new CategoryCode();
  public selectedDmisId: string = '';
  public roomDmisUpdate: DmisIdRef = new DmisIdRef();
  public roomFloorUpdate: Floor = new Floor();
  public roomHazardUpdates: RoomHazardUpdate[] = [];
  public roomLastAuditDateUpdate: Date = null;
  public roomLastAuditByUpdate: string = '';
  public roomNameUpdate: string = '';
  public selectedPrimaryOccupant: string = '';
  public roomPrimaryOccupantUpdate: RoomOccupancyUpdate = new RoomOccupancyUpdate();
  public roomSharedOccupancyUpdates: RoomOccupancyUpdate[] = [];
  public roomSignageNameUpdate: string = '';
  public roomVacantUpdate: boolean = false;
  public roomZoneUpdates: RoomZoneUpdate[] = [];
  public roomTagUpdates: RoomTagUpdate[] = [];

  public updateActionList: TextValue[] = [
    {'text': 'Add', 'value': 'ADD'},
    {'text': 'Remove', 'value': 'REMOVE'},
    {'text': 'Update', 'value': 'UPDATE'}
  ];

  public updateActionListMinusUpdate: TextValue[] = [
    {'text': 'Add', 'value': 'ADD'},
    {'text': 'Remove', 'value': 'REMOVE'}
  ];

  public minSharedSpaceValue = 1;
  public maxSharedSpaceValue = 99;

  constructor(private logger: LoggerService,
              private stringArrayCaseInsensitiveSortPipe: StringArrayCaseInsensitiveSortPipe,
              public utilService: UtilService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private facilityApiService: FacilityApiService,
              private spaceService: SpaceService,
              private spaceApiService: SpaceApiService) {

    this.logger.debug(`starting SpaceBulkUpdateService`);
  }

  public areAllValuesInArrayIdentical(array) {
    for (let i = 0; i < array.length - 1; i++) {
      if (array[i] !== array[i + 1]) {
        return false;
      }
    }
    return true;
  }

  public areRoomsInSameFacility(): boolean {
    for (let i = 0; i < this.spaceService.selectedRoomSummaries.length - 1; i++) {
      if (this.spaceService.selectedRoomSummaries[i].facilityNumber !== this.spaceService.selectedRoomSummaries[i + 1].facilityNumber) {
        return false;
      }
    }
    return true;
  }

  public buildRoomsSiteIds() {
    this.areOccupantsLoading = false;
    this.selectedRoomFacilities = [];
    this.selectedRooms = [];
    this.selectedRoomSiteIds = [];
    for (let i = 0; i < this.spaceService.selectedRoomSummaries.length; i++) {
      this.spaceApiService.getRoomById(this.spaceService.selectedRoomSummaries[i].id).subscribe(room => {
        if (i === 0) {  // only call this one time
          this.spaceService.loadFacilityFunctionCategoryCodes(room.facilityRef.id);
        }
        this.spaceApiService.getOccupantsByRoomId(this.spaceService.selectedRoomSummaries[i].id).subscribe(occupants => {
          room.retrievedOccupants = occupants;
          this.selectedRooms.push(room);
          this.facilityApiService.getFacilityById(room.facilityRef.id).subscribe(facility => {
            this.selectedRoomFacilities.push(facility);
            this.selectedRoomSiteIds.push(facility.siteRef.id);
            this.determineAreRoomsInSameSite();
          });
        });
      });
    }
  }

  public reorderSelectedRooms() {
    const tempRooms: Room[] = [];
    for (let i = 0; i < this.spaceService.selectedRoomSummaries.length; i++) {
      for (let j = 0; j < this.selectedRooms.length; j++) {
        if (this.spaceService.selectedRoomSummaries[i].id === this.selectedRooms[j].id) {
          // this.logger.debug(`reorderSelectedRooms localName: ${JSON.stringify(this.selectedRooms[j].localName)}`);
          tempRooms.push(this.selectedRooms[j]);
        }
      }
    }
    this.selectedRooms = tempRooms;
    // this.logger.debug(`reorderSelectedRooms selectedRooms: ${JSON.stringify(this.selectedRooms)}`);
  }

  public determineAreRoomsInSameSite() {
    this.areRoomsInSameSite = this.areAllValuesInArrayIdentical(this.selectedRoomSiteIds);
    if (this.areRoomsInSameSite) {
      if (!this.areOccupantsLoading) {
        this.loadOccupants(this.selectedRoomSiteIds[0]);
      }
    }
  }

  public loadOccupants(siteId: string) {
    this.areOccupantsLoading = true;
    this.retrievedOccupants = [];
    this.displayedOccupants = [];
    this.spaceService.getActiveOccupantsBySite(siteId).subscribe(occupants => {
      for (let i = 0; i < occupants.length; i++) {
        this.retrievedOccupants[i] = new Occupant(occupants[i]);
        this.retrievedOccupants[i].isActiveFormatted = this.utilService.getActiveFormatted(occupants[i].isActive);
      }
      this.retrievedOccupants = this.stringArrayCaseInsensitiveSortPipe.transform(this.retrievedOccupants, 'customerId');
      // this.logger.debug(`loadOccupants retrievedOccupants: ${JSON.stringify(this.retrievedOccupants)}`);
      for (let i = 0; i < this.retrievedOccupants.length; i++) {
        const displayedOccupant: RoomOccupancyUpdate = new RoomOccupancyUpdate();
        displayedOccupant.id = this.retrievedOccupants[i].id;
        displayedOccupant.customerIdDashName = this.retrievedOccupants[i].customerId + ' - ' + this.retrievedOccupants[i].customerName;
        this.displayedOccupants.push(displayedOccupant);
      }
      // this.logger.debug(`loadOccupants displayedOccupants: ${JSON.stringify(this.displayedOccupants)}`);
    });
  }

  public clearBulkUpdates() {
    this.initializeSelected();
    this.roomAttributeUpdates = [];
    this.roomCategoryCodeUpdate = new CategoryCode();
    this.roomCleaningRequirementUpdate = new CleaningRequirementRef();
    this.roomCurrentRoomTypeUpdate = new SpaceType();
    this.roomCurrentCodeUpdate = new RoomCodeDropdown();
    this.roomDesignRoomTypeUpdate = new SpaceType();
    this.roomDesignCodeUpdate = new RoomCodeDropdown();
    this.roomDmisUpdate = new DmisIdRef();
    this.roomFloorUpdate = new Floor();
    this.roomHazardUpdates = [];
    this.roomLastAuditDateUpdate = null;
    this.roomLastAuditByUpdate = '';
    this.roomNameUpdate = '';
    this.roomSharedOccupancyUpdates = [];
    this.roomSignageNameUpdate = '';
    this.roomVacantUpdate = false;
    this.roomZoneUpdates = [];
    this.roomTagUpdates = [];
  }

  public mapToObj(strMap: Map<string, string>) {
    const obj = Object.create(null);
    for (const [k, v] of strMap) {
      obj[k] = v; // look out! Key must be a string!
    }
    return obj;
  }

  public confirmBulkUpdates() {
    const roomIds: string[] = [];
    for (let i = 0; i < this.spaceService.selectedRoomSummaries.length; i++) {
      roomIds.push(this.spaceService.selectedRoomSummaries[i].id);
    }
    // this.logger.debug(`confirmBulkUpdates() roomIds: ${JSON.stringify(roomIds)}`);

    this.roomBulkUpdates = [];

    if (this.isAttributesSelected) {
      const bulkDataFieldUpdate = new BulkDataFieldUpdate();
      bulkDataFieldUpdate.dataName = this.ATTRIBUTES;
      for (let i = 0; i < this.roomAttributeUpdates.length; i++) {
        const fieldMapping = new Map<string, string>();
        fieldMapping.set('id', this.roomAttributeUpdates[i].id);
        fieldMapping.set('name', this.roomAttributeUpdates[i].name);
        fieldMapping.set('value', this.roomAttributeUpdates[i].value);
        const bulkFieldUpdateValue = new BulkFieldUpdateValue();
        bulkFieldUpdateValue.updateAction = this.roomAttributeUpdates[i].updateAction;
        bulkFieldUpdateValue.updateValues = this.mapToObj(fieldMapping);
        bulkDataFieldUpdate.dataValues.push(bulkFieldUpdateValue);
      }
      this.roomBulkUpdates.push(bulkDataFieldUpdate);
    }

    if (this.isAuditDataSelected) {
      const fieldMapping = new Map<string, string>();
      fieldMapping.set('lastAuditDate', this.roomLastAuditDateUpdate.toISOString());
      fieldMapping.set('lastAuditBy', this.roomLastAuditByUpdate);
      const bulkFieldUpdateValue = new BulkFieldUpdateValue();
      bulkFieldUpdateValue.updateAction = 'UPDATE';
      bulkFieldUpdateValue.updateValues = this.mapToObj(fieldMapping);
      const bulkDataFieldUpdate = new BulkDataFieldUpdate();
      bulkDataFieldUpdate.dataName = this.AUDIT_DATA;
      bulkDataFieldUpdate.dataValues.push(bulkFieldUpdateValue);
      this.roomBulkUpdates.push(bulkDataFieldUpdate);
    }

    if (this.isCategoryCodeSelected) {
      const fieldMapping = new Map<string, string>();
      fieldMapping.set('dataValue', this.roomCategoryCodeUpdate.id);
      const bulkFieldUpdateValue = new BulkFieldUpdateValue();
      bulkFieldUpdateValue.updateAction = 'UPDATE';
      bulkFieldUpdateValue.updateValues = this.mapToObj(fieldMapping);
      const bulkDataFieldUpdate = new BulkDataFieldUpdate();
      bulkDataFieldUpdate.dataName = this.CATEGORY_CODE;
      bulkDataFieldUpdate.dataValues.push(bulkFieldUpdateValue);
      this.roomBulkUpdates.push(bulkDataFieldUpdate);
    }

    if (this.isCleaningRequirementSelected) {
      const fieldMapping = new Map<string, string>();
      fieldMapping.set('dataValue', this.roomCleaningRequirementUpdate.id);
      const bulkFieldUpdateValue = new BulkFieldUpdateValue();
      bulkFieldUpdateValue.updateAction = 'UPDATE';
      bulkFieldUpdateValue.updateValues = this.mapToObj(fieldMapping);
      const bulkDataFieldUpdate = new BulkDataFieldUpdate();
      bulkDataFieldUpdate.dataName = this.CLEANING_REQUIREMENT;
      bulkDataFieldUpdate.dataValues.push(bulkFieldUpdateValue);
      this.roomBulkUpdates.push(bulkDataFieldUpdate);
    }

    if (this.isCurrentRoomTypeSelected) {
      const fieldMapping = new Map<string, string>();
      fieldMapping.set('roomTypeId', this.roomCurrentRoomTypeUpdate.id);
      fieldMapping.set('roomCode', this.roomCurrentCodeUpdate.code);
      const bulkFieldUpdateValue = new BulkFieldUpdateValue();
      bulkFieldUpdateValue.updateAction = 'UPDATE';
      bulkFieldUpdateValue.updateValues = this.mapToObj(fieldMapping);
      const bulkDataFieldUpdate = new BulkDataFieldUpdate();
      bulkDataFieldUpdate.dataName = this.CURRENT_ROOM_TYPE_AND_CODE;
      bulkDataFieldUpdate.dataValues.push(bulkFieldUpdateValue);
      this.roomBulkUpdates.push(bulkDataFieldUpdate);
    }

    if (this.isDesignRoomTypeSelected) {
      const fieldMapping = new Map<string, string>();
      fieldMapping.set('roomTypeId', this.roomDesignRoomTypeUpdate.id);
      fieldMapping.set('roomCode', this.roomDesignCodeUpdate.code);
      const bulkFieldUpdateValue = new BulkFieldUpdateValue();
      bulkFieldUpdateValue.updateAction = 'UPDATE';
      bulkFieldUpdateValue.updateValues = this.mapToObj(fieldMapping);
      const bulkDataFieldUpdate = new BulkDataFieldUpdate();
      bulkDataFieldUpdate.dataName = this.DESIGN_ROOM_TYPE_AND_CODE;
      bulkDataFieldUpdate.dataValues.push(bulkFieldUpdateValue);
      this.roomBulkUpdates.push(bulkDataFieldUpdate);
    }

    if (this.isDmisSelected) {
      const fieldMapping = new Map<string, string>();
      fieldMapping.set('id', this.roomDmisUpdate.id);
      fieldMapping.set('dmisId', this.roomDmisUpdate.dmisId);
      fieldMapping.set('facilityName', this.roomDmisUpdate.facilityName);
      const bulkFieldUpdateValue = new BulkFieldUpdateValue();
      bulkFieldUpdateValue.updateAction = 'UPDATE';
      bulkFieldUpdateValue.updateValues = this.mapToObj(fieldMapping);
      const bulkDataFieldUpdate = new BulkDataFieldUpdate();
      bulkDataFieldUpdate.dataName = this.DMIS;
      bulkDataFieldUpdate.dataValues.push(bulkFieldUpdateValue);
      this.roomBulkUpdates.push(bulkDataFieldUpdate);
    }

    if (this.isFloorSelected) {
      const fieldMapping = new Map<string, string>();
      fieldMapping.set('dataValue', this.roomFloorUpdate.id);
      const bulkFieldUpdateValue = new BulkFieldUpdateValue();
      bulkFieldUpdateValue.updateAction = 'UPDATE';
      bulkFieldUpdateValue.updateValues = this.mapToObj(fieldMapping);
      const bulkDataFieldUpdate = new BulkDataFieldUpdate();
      bulkDataFieldUpdate.dataName = this.FLOOR;
      bulkDataFieldUpdate.dataValues.push(bulkFieldUpdateValue);
      this.roomBulkUpdates.push(bulkDataFieldUpdate);
    }

    if (this.isHazardsSelected) {
      const bulkDataFieldUpdate = new BulkDataFieldUpdate();
      bulkDataFieldUpdate.dataName = this.HAZARDS;
      for (let i = 0; i < this.roomHazardUpdates.length; i++) {
        const fieldMapping = new Map<string, string>();
        fieldMapping.set('id', this.roomHazardUpdates[i].id);
        fieldMapping.set('name', this.roomHazardUpdates[i].name);
        fieldMapping.set('comments', this.roomHazardUpdates[i].comments);
        const bulkFieldUpdateValue = new BulkFieldUpdateValue();
        bulkFieldUpdateValue.updateAction = this.roomHazardUpdates[i].updateAction;
        bulkFieldUpdateValue.updateValues = this.mapToObj(fieldMapping);
        bulkDataFieldUpdate.dataValues.push(bulkFieldUpdateValue);
      }
      this.roomBulkUpdates.push(bulkDataFieldUpdate);
    }

    if (this.isNameSelected) {
      const fieldMapping = new Map<string, string>();
      fieldMapping.set('dataValue', this.roomNameUpdate);
      const bulkFieldUpdateValue = new BulkFieldUpdateValue();
      bulkFieldUpdateValue.updateAction = 'UPDATE';
      bulkFieldUpdateValue.updateValues = this.mapToObj(fieldMapping);
      const bulkDataFieldUpdate = new BulkDataFieldUpdate();
      bulkDataFieldUpdate.dataName = this.NAME;
      bulkDataFieldUpdate.dataValues.push(bulkFieldUpdateValue);
      this.roomBulkUpdates.push(bulkDataFieldUpdate);
    }

    if (this.isPrimaryOccupantSelected) {
      const fieldMapping = new Map<string, string>();
      fieldMapping.set('dataValue', this.roomPrimaryOccupantUpdate.id);
      const bulkFieldUpdateValue = new BulkFieldUpdateValue();
      bulkFieldUpdateValue.updateAction = 'UPDATE';
      bulkFieldUpdateValue.updateValues = this.mapToObj(fieldMapping);
      const bulkDataFieldUpdate = new BulkDataFieldUpdate();
      bulkDataFieldUpdate.dataName = this.PRIMARY_OCCUPANT;
      bulkDataFieldUpdate.dataValues.push(bulkFieldUpdateValue);
      this.roomBulkUpdates.push(bulkDataFieldUpdate);
    }

    if (this.isSharedOccupancySelected) {
      const bulkDataFieldUpdate = new BulkDataFieldUpdate();
      bulkDataFieldUpdate.dataName = this.SHARED_OCCUPANCY;
      for (let i = 0; i < this.roomSharedOccupancyUpdates.length; i++) {
        const fieldMapping = new Map<string, string>();
        fieldMapping.set('id', this.roomSharedOccupancyUpdates[i].id);
        fieldMapping.set('customerIdDashName', this.roomSharedOccupancyUpdates[i].customerIdDashName);
        fieldMapping.set('sharedSpace', this.roomSharedOccupancyUpdates[i].sharedSpace.toString());
        const bulkFieldUpdateValue = new BulkFieldUpdateValue();
        bulkFieldUpdateValue.updateAction = this.roomSharedOccupancyUpdates[i].updateAction;
        bulkFieldUpdateValue.updateValues = this.mapToObj(fieldMapping);
        bulkDataFieldUpdate.dataValues.push(bulkFieldUpdateValue);
      }
      this.roomBulkUpdates.push(bulkDataFieldUpdate);
    }

    if (this.isSignageNameSelected) {
      const fieldMapping = new Map<string, string>();
      fieldMapping.set('dataValue', this.roomSignageNameUpdate);
      const bulkFieldUpdateValue = new BulkFieldUpdateValue();
      bulkFieldUpdateValue.updateAction = 'UPDATE';
      bulkFieldUpdateValue.updateValues = this.mapToObj(fieldMapping);
      const bulkDataFieldUpdate = new BulkDataFieldUpdate();
      bulkDataFieldUpdate.dataName = this.SIGNAGE_NAME;
      bulkDataFieldUpdate.dataValues.push(bulkFieldUpdateValue);
      this.roomBulkUpdates.push(bulkDataFieldUpdate);
    }

    if (this.isTagSelected) {
      const bulkDataFieldUpdate = new BulkDataFieldUpdate();
      bulkDataFieldUpdate.dataName = this.TAG;
      for (let i = 0; i < this.roomTagUpdates.length; i++) {
        const fieldMapping = new Map<string, string>();
        fieldMapping.set('id', this.roomTagUpdates[i].id);
        fieldMapping.set('name', this.roomTagUpdates[i].name);
        const bulkFieldUpdateValue = new BulkFieldUpdateValue();
        bulkFieldUpdateValue.updateAction = this.roomTagUpdates[i].updateAction;
        bulkFieldUpdateValue.updateValues = this.mapToObj(fieldMapping);
        bulkDataFieldUpdate.dataValues.push(bulkFieldUpdateValue);
      }
      this.roomBulkUpdates.push(bulkDataFieldUpdate);
    }

    if (this.isVacantSelected) {
      const fieldMapping = new Map<string, string>();
      fieldMapping.set('dataValue', this.roomVacantUpdate ? 'true' : 'false');
      const bulkFieldUpdateValue = new BulkFieldUpdateValue();
      bulkFieldUpdateValue.updateAction = 'UPDATE';
      bulkFieldUpdateValue.updateValues = this.mapToObj(fieldMapping);
      const bulkDataFieldUpdate = new BulkDataFieldUpdate();
      bulkDataFieldUpdate.dataName = this.VACANT;
      bulkDataFieldUpdate.dataValues.push(bulkFieldUpdateValue);
      this.roomBulkUpdates.push(bulkDataFieldUpdate);
    }

    if (this.isZonesSelected) {
      const bulkDataFieldUpdate = new BulkDataFieldUpdate();
      bulkDataFieldUpdate.dataName = this.ZONES;
      for (let i = 0; i < this.roomZoneUpdates.length; i++) {
        const fieldMapping = new Map<string, string>();
        fieldMapping.set('id', this.roomZoneUpdates[i].id);
        fieldMapping.set('name', this.roomZoneUpdates[i].name);
        const bulkFieldUpdateValue = new BulkFieldUpdateValue();
        bulkFieldUpdateValue.updateAction = this.roomZoneUpdates[i].updateAction;
        bulkFieldUpdateValue.updateValues = this.mapToObj(fieldMapping);
        bulkDataFieldUpdate.dataValues.push(bulkFieldUpdateValue);
      }
      this.roomBulkUpdates.push(bulkDataFieldUpdate);
    }

    if (this.isRecordStatusActiveSelected) {
      this.spaceApiService.bulkUpdateRoomActiveToRooms(roomIds).subscribe(result => {
        this.spaceBulkUpdateResults = new BulkUpdateResults(result);
        this.clearBulkUpdates();
        this.spaceService.refreshSpaceManagementDataRequired$.next(true);
        this.goToSpaceBulkUpdateResults();
      });
    } else if (this.isRecordStatusInactiveSelected) {
      this.spaceApiService.bulkUpdateRoomInactiveToRooms(roomIds).subscribe(result => {
        this.spaceBulkUpdateResults = new BulkUpdateResults(result);
        this.clearBulkUpdates();
        this.spaceService.refreshSpaceManagementDataRequired$.next(true);
        this.goToSpaceBulkUpdateResults();
      });
    } else {
      const multiRoomBulkUpdate = new MultiRoomBulkUpdate();
      multiRoomBulkUpdate.roomIds = roomIds;
      multiRoomBulkUpdate.dataFieldUpdateList = this.roomBulkUpdates;
      this.spaceApiService.bulkUpdateMultiRoomDataToRooms(multiRoomBulkUpdate).subscribe(result => {
        this.spaceBulkUpdateResults = new BulkUpdateResults(result);
        this.clearBulkUpdates();
        this.spaceService.refreshSpaceManagementDataRequired$.next(true);
        this.goToSpaceBulkUpdateResults();
      });
    }
  }

  public initializeSelected() {
    this.isAttributesSelected = false;
    this.isAuditDataSelected = false;
    this.isCategoryCodeSelected = false;
    this.isCleaningRequirementSelected = false;
    this.isCurrentRoomTypeSelected = false;
    this.isDesignRoomTypeSelected = false;
    this.isDmisSelected = false;
    this.isFloorSelected = false;
    this.isHazardsSelected = false;
    this.isNameSelected = false;
    this.isPrimaryOccupantSelected = false;
    this.isRecordStatusActiveSelected = false;
    this.isRecordStatusInactiveSelected = false;
    this.isSharedOccupancySelected = false;
    this.isSignageNameSelected = false;
    this.isTagSelected = false;
    this.isVacantSelected = false;
    this.isZonesSelected = false;
  }

  public isAnyBulkUpdateSelected(): boolean {
    return (this.isAttributesSelected ||
      this.isAuditDataSelected ||
      this.isCategoryCodeSelected ||
      this.isCleaningRequirementSelected ||
      this.isCurrentRoomTypeSelected ||
      this.isDesignRoomTypeSelected ||
      this.isDmisSelected ||
      this.isFloorSelected ||
      this.isHazardsSelected ||
      this.isNameSelected ||
      this.isPrimaryOccupantSelected ||
      this.isSharedOccupancySelected ||
      this.isSignageNameSelected ||
      this.isTagSelected ||
      this.isVacantSelected ||
      this.isZonesSelected);
  }

  public getUpdateActionTextByValue(value: string) {
    let returnValue: string = '';
    for (let i = 0; i < this.updateActionList.length; i++) {
      if (this.updateActionList[i].value === value) {
        returnValue = this.updateActionList[i].text;
        break;
      }
    }
    return returnValue;
  }

  public goToSpaceBulkUpdateConfirm() {
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SPACE_BULK_UPDATE_CONFIRM);
  }

  public goToSpaceBulkUpdateResults() {
    this.navigationService.navigateTo(RouteConstants.REAL_PROPERTY_SPACE_BULK_UPDATE_RESULTS);
  }

  public initializeAndAddAttributeUpdate(): void {
    this.roomAttributeUpdates = [];
    const roomAttributeUpdate: RoomAttributeUpdate = new RoomAttributeUpdate();
    roomAttributeUpdate.updateAction = 'ADD';
    this.roomAttributeUpdates.push(roomAttributeUpdate);
  }

  public initializeAndAddHazardUpdate(): void {
    this.roomHazardUpdates = [];
    const roomHazardUpdate: RoomHazardUpdate = new RoomHazardUpdate();
    roomHazardUpdate.updateAction = 'ADD';
    this.roomHazardUpdates.push(roomHazardUpdate);
  }

  public initializeAndAddSharedOccupancyUpdate(): void {
    this.roomSharedOccupancyUpdates = [];
    const roomOccupancyUpdate: RoomOccupancyUpdate = new RoomOccupancyUpdate();
    roomOccupancyUpdate.updateAction = 'ADD';
    this.roomSharedOccupancyUpdates.push(roomOccupancyUpdate);
  }

  public initializeAndAddZoneUpdate(): void {
    this.roomZoneUpdates = [];
    const roomZoneUpdate: RoomZoneUpdate = new RoomZoneUpdate();
    roomZoneUpdate.updateAction = 'ADD';
    this.roomZoneUpdates.push(roomZoneUpdate);
  }

  public initializeAttributes() {
    if (this.isAttributesSelected) {
      this.initializeAndAddAttributeUpdate();
    } else {
      this.roomAttributeUpdates = [];
    }
  }

  public initializeAuditData() {
    this.roomLastAuditDateUpdate = null;
    this.roomLastAuditByUpdate = '';
  }

  public initializeCategoryCode() {
    this.selectedServiceAgencyCode = '';
    this.roomCategoryCodeUpdate = new CategoryCode();
  }

  public initializeCleaningRequirement() {
    this.roomCleaningRequirementUpdate = new CleaningRequirementRef();
  }

  public initializeCurrentRoomType() {
    this.roomCurrentRoomTypeUpdate = new SpaceType();
    this.roomCurrentCodeUpdate = new RoomCodeDropdown();
  }

  public initializeDesignRoomType() {
    this.roomDesignRoomTypeUpdate = new SpaceType();
    this.roomDesignCodeUpdate = new RoomCodeDropdown();
  }

  public initializeDmis() {
    this.selectedDmisId = '';
    this.roomDmisUpdate = new DmisIdRef();
  }

  public initializeFloor() {
    this.roomFloorUpdate = new Floor();
  }

  public initializeHazards() {
    if (this.isHazardsSelected) {
      this.initializeAndAddHazardUpdate();
    } else {
      this.roomHazardUpdates = [];
    }
  }

  public initializeName() {
    this.roomNameUpdate = '';
  }

  public initializePrimaryOccupant() {
    this.selectedPrimaryOccupant = '';
    this.roomPrimaryOccupantUpdate = new RoomOccupancyUpdate();
  }

  public initializeSharedOccupancy() {
    if (this.isSharedOccupancySelected) {
      this.initializeAndAddSharedOccupancyUpdate();
    } else {
      this.roomSharedOccupancyUpdates = [];
    }
  }

  public initializeSignageName() {
    this.roomSignageNameUpdate = '';
  }

  public initializeVacant() {
    this.roomVacantUpdate = false;
  }

  public initializeZones() {
    if (this.isZonesSelected) {
      this.initializeAndAddZoneUpdate();
    } else {
      this.roomZoneUpdates = [];
    }
  }

  public setSpaceBulkUpdateConfirmHeaderText() {
    this.spaceBulkUpdateConfirmHeaderText = 'Bulk Update - Confirm';
  }

  public verifyBulkUpdatesAreValid(): boolean {
    let isValid: boolean = true;

    if (this.isAnyBulkUpdateSelected() === false) {
      isValid = false;
      return isValid;
    }

    if (this.isAttributesSelected) {
      for (let i = 0; i < this.roomAttributeUpdates.length; i++) {
        if (this.utilService.isNullOrEmpty(this.roomAttributeUpdates[i].updateAction)) {
          this.notificationService.errorMsg('Attribute Update Action must be specified.');
          isValid = false;
        }
        if (this.utilService.isNullOrEmpty(this.roomAttributeUpdates[i].id)) {
          this.notificationService.errorMsg('Attribute must be specified.');
          isValid = false;
        }
        if (this.utilService.isNullOrEmpty(this.roomAttributeUpdates[i].type)) {
          this.notificationService.errorMsg('Attribute Group must be specified.');
          isValid = false;
        }
        if (this.utilService.isNullOrEmpty(this.roomAttributeUpdates[i].name)) {
          this.notificationService.errorMsg('Attribute Name must be specified.');
          isValid = false;
        }
      }
      if (this.roomHasDuplicateAttributes()) {
        this.notificationService.errorMsg('An Attribute and Value combination can only be used once for bulk update.');
        isValid = false;
      }
    }

    if (this.isAuditDataSelected) {
      if (this.utilService.isNullOrEmpty(this.roomLastAuditDateUpdate)) {
        this.notificationService.errorMsg(this.auditDateLabel + ' must be specified.');
        isValid = false;
      }
      if (this.utilService.isNullOrEmpty(this.roomLastAuditByUpdate)) {
        this.notificationService.errorMsg(this.auditByLabel + ' must be specified.');
        isValid = false;
      }
    }

    if (this.isCategoryCodeSelected) {
      if (this.utilService.isNullOrEmpty(this.roomCategoryCodeUpdate.id)) {
        this.notificationService.errorMsg(this.categoryCodeLabel + ' must be specified.');
        isValid = false;
      }
    }

    if (this.isCleaningRequirementSelected) {
      if (this.utilService.isNullOrEmpty(this.roomCleaningRequirementUpdate.id)) {
        this.notificationService.errorMsg(this.cleaningRequirementLabel + ' must be specified.');
        isValid = false;
      }
    }

    if (this.isCurrentRoomTypeSelected) {
      if (this.utilService.isNullOrEmpty(this.roomCurrentRoomTypeUpdate.id)) {
        this.notificationService.errorMsg(this.currentTypeLabel + ' must be specified.');
        isValid = false;
      }
      if (this.roomCurrentRoomTypeUpdate.subtypes.length > 0 && this.utilService.isNullOrEmpty(this.roomCurrentCodeUpdate.code)) {
        this.notificationService.errorMsg(this.currentCodeLabel + ' must be specified.');
        isValid = false;
      }
    }

    if (this.isDesignRoomTypeSelected) {
      if (this.utilService.isNullOrEmpty(this.roomDesignRoomTypeUpdate.id)) {
        this.notificationService.errorMsg(this.designTypeLabel + ' must be specified.');
        isValid = false;
      }
      if (this.roomDesignRoomTypeUpdate.subtypes.length > 0 && this.utilService.isNullOrEmpty(this.roomDesignCodeUpdate.code)) {
        this.notificationService.errorMsg(this.designCodeLabel + ' must be specified.');
        isValid = false;
      }
    }

    if (this.isDmisSelected) {
      if (this.utilService.isNullOrEmpty(this.roomDmisUpdate.id)) {
        this.notificationService.errorMsg(this.dmisLabel + ' must be specified.');
        isValid = false;
      }
    }

    if (this.isFloorSelected) {
      if (this.utilService.isNullOrEmpty(this.roomFloorUpdate.id)) {
        this.notificationService.errorMsg(this.floorLabel + ' must be specified.');
        isValid = false;
      }
    }

    if (this.isHazardsSelected) {
      for (let i = 0; i < this.roomHazardUpdates.length; i++) {
        if (this.utilService.isNullOrEmpty(this.roomHazardUpdates[i].updateAction)) {
          this.notificationService.errorMsg('Hazard Update Action must be specified.');
          isValid = false;
        }
        if (this.utilService.isNullOrEmpty(this.roomHazardUpdates[i].id)) {
          this.notificationService.errorMsg('Hazard must be specified.');
          isValid = false;
        }
        if (this.utilService.isNullOrEmpty(this.roomHazardUpdates[i].name)) {
          this.notificationService.errorMsg('Hazard Name must be specified.');
          isValid = false;
        }
      }
      if (this.roomHasDuplicates(this.roomHazardUpdates)) {
        this.notificationService.errorMsg('A Hazard can only be used once for bulk update.');
        isValid = false;
      }
    }

    if (this.isNameSelected) {
      if (this.utilService.isNullOrEmpty(this.roomNameUpdate)) {
        this.notificationService.errorMsg(this.nameLabel + ' must be specified.');
        isValid = false;
      }
    }

    if (this.isPrimaryOccupantSelected) {
      if (this.utilService.isNullOrEmpty(this.roomPrimaryOccupantUpdate.id)) {
        this.notificationService.errorMsg('Primary Occupant ' + this.occupancyServiceLabel + ' must be specified.');
        isValid = false;
      }
    }

    if (this.isSharedOccupancySelected) {
      for (let i = 0; i < this.roomSharedOccupancyUpdates.length; i++) {
        if (this.utilService.isNullOrEmpty(this.roomSharedOccupancyUpdates[i].updateAction)) {
          this.notificationService.errorMsg('Shared Occupancy Update Action must be specified.');
          isValid = false;
        }
        if (this.utilService.isNullOrEmpty(this.roomSharedOccupancyUpdates[i].id)) {
          this.notificationService.errorMsg('Shared Occupancy must be specified.');
          isValid = false;
        }
        if (this.utilService.isNullOrEmpty(this.roomSharedOccupancyUpdates[i].customerIdDashName)) {
          this.notificationService.errorMsg('Shared Occupancy - Service ID - Service Name must be specified.');
          isValid = false;
        }
        if (this.roomSharedOccupancyUpdates[i].updateAction === 'ADD' || this.roomSharedOccupancyUpdates[i].updateAction === 'UPDATE') {
          if (!(this.roomSharedOccupancyUpdates[i].sharedSpace >= this.minSharedSpaceValue && this.roomSharedOccupancyUpdates[i].sharedSpace <= this.maxSharedSpaceValue)) {
            this.notificationService.errorMsg('Shared Occupancy Space must be between ' + this.minSharedSpaceValue + ' and ' + this.maxSharedSpaceValue);
            isValid = false;
          }
        }
      }
      if (this.roomHasDuplicates(this.roomSharedOccupancyUpdates)) {
        this.notificationService.errorMsg('A Shared Occupant can only be used once for bulk update.');
        isValid = false;
      }
    }

    if (this.isSignageNameSelected) {
      if (this.utilService.isNullOrEmpty(this.roomSignageNameUpdate)) {
        this.notificationService.errorMsg(this.signageNameLabel + ' must be specified.');
        isValid = false;
      }
    }

    if (this.isTagSelected) {
      isValid = false;
      for (let i = 0; i < this.roomTagUpdates.length; i++) {
        if (!this.utilService.isNullOrEmpty(this.roomTagUpdates[i].name)) {
          isValid = true;
          break;
        }
      }
      if (!isValid) {
        this.notificationService.errorMsg('Tag Name must be specified.');
      }
    }

    if (this.isVacantSelected) {
      // no validation required
    }

    if (this.isZonesSelected) {
      for (let i = 0; i < this.roomZoneUpdates.length; i++) {
        if (this.utilService.isNullOrEmpty(this.roomZoneUpdates[i].updateAction)) {
          this.notificationService.errorMsg('Zone Update Action must be specified.');
          isValid = false;
        }
        if (this.utilService.isNullOrEmpty(this.roomZoneUpdates[i].id)) {
          this.notificationService.errorMsg('Zone must be specified.');
          isValid = false;
        }
        if (this.utilService.isNullOrEmpty(this.roomZoneUpdates[i].name)) {
          this.notificationService.errorMsg('Zone Name must be specified.');
          isValid = false;
        }
      }
      if (this.roomHasDuplicates(this.roomZoneUpdates)) {
        this.notificationService.errorMsg('A Zone can only be used once for bulk update.');
        isValid = false;
      }
    }

    return isValid;
  }

  private roomHasDuplicateAttributes(): boolean {
    let isDuplicate: boolean = false;
    if (!this.utilService.isNullOrEmpty(this.roomAttributeUpdates)) {
      for (let i = 0; i < this.roomAttributeUpdates.length; i++) {
        isDuplicate = this.checkDuplicateAttributes(i, this.roomAttributeUpdates[i].id, this.roomAttributeUpdates[i].value);
        if (isDuplicate) {
          break;
        }
      }
    }
    return isDuplicate;
  }

  private checkDuplicateAttributes(index: number, id: string = null, value: string): boolean {
    let isDuplicate: boolean = false;
    if (!this.utilService.isNullOrEmpty(id)) {
      for (let i = 0; i < this.roomAttributeUpdates.length; i++) {
        if (i !== index && this.roomAttributeUpdates[i].id === id && this.roomAttributeUpdates[i].value === value) {
          isDuplicate = true;
          break;
        }
      }
    }
    return isDuplicate;
  }

  private roomHasDuplicates(array: RoomHazardUpdate[] | RoomZoneUpdate[] | RoomOccupancyUpdate[]): boolean {
    let isDuplicate: boolean = false;
    if (!this.utilService.isNullOrEmpty(array)) {
      for (let i = 0; i < array.length; i++) {
        isDuplicate = this.checkDuplicates(i, array, array[i].id);
        if (isDuplicate) {
          break;
        }
      }
    }
    return isDuplicate;
  }

  private checkDuplicates(index: number, array: RoomHazardUpdate[] | RoomZoneUpdate[] | RoomOccupancyUpdate[], id: string = null): boolean {
    let isDuplicate: boolean = false;
    if (!this.utilService.isNullOrEmpty(id)) {
      for (let i = 0; i < array.length; i++) {
        if (i !== index && array[i].id === id) {
          isDuplicate = true;
          break;
        }
      }
    }
    return isDuplicate;
  }

  public setRecordStatus(state: string) {
    this.buildRoomsSiteIds();
    this.clearBulkUpdates();
    if (state === 'ACTIVE') {
      this.isRecordStatusActiveSelected = true;
    } else {
      this.isRecordStatusInactiveSelected = true;
    }
    this.goToSpaceBulkUpdateConfirm();
  }
}
