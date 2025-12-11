import {TextValue} from '../../../models/text-value.model';
import {RoomHazardUpdate} from '../space/models/room-hazard-update.model';
import {RoomAttributeUpdate} from '../space/models/room-attribute-update.model';
import {Floor} from '../space/models/floor.model';
import {RoomOccupancyUpdate} from '../space/models/room-occupancy-update.model';
import {Zone} from '../space/models/zone.model';
import {SpaceType} from '../space/models/space-type.model';
import {Room} from '../space/models/space.model';
import {Facility} from '../models/facility.model';
import {SpaceCode} from '../space/models/space-code.model';
import {CleaningRequirementRef} from '../space/models/cleaning-requirement-ref.model';
import {CategoryCode} from '../models/category-code.model';
import {BulkDataFieldUpdate} from '../space/models/bulk-data-field-update.model';
import {Occupant} from '../space/models/occupant.model';
import {BulkUpdateResults} from '../models/bulk-update-results';
import {DmisIdRef} from '../models/dmis-id-ref.model';
import {TagRef} from '../../../models/tag-ref.model';

export class SpaceBulkUpdateServiceMock {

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
  public OCCUPANCIES: string = 'Occupancies';
  public RECORD_STATUS_ACTIVE: string = 'Record Status - Active';
  public RECORD_STATUS_INACTIVE: string = 'Record Status - Inactive';
  public SIGNAGE_NAME: string = 'Signage Name';
  public TAG: string = 'Tag';
  public VACANT: string = 'Vacant';
  public ZONE: string = 'Zone';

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
  public isOccupanciesSelected: boolean = false;
  public isRecordStatusActiveSelected: boolean = false;
  public isRecordStatusInactiveSelected: boolean = false;
  public isSignageNameSelected: boolean = false;
  public isTagSelected: boolean = false;
  public isVacantSelected: boolean = false;
  public isZoneSelected: boolean = false;

  public selectedRooms: Room[] = [];
  public areRoomsInSameSite: boolean = false;
  public retrievedOccupants: Occupant[] = [];
  public areOccupantsLoading: boolean = false;
  public displayedOccupants: RoomOccupancyUpdate[] = [];
  public selectedRoomFacilities: Facility[] = [];
  public selectedRoomSiteIds: string[] = [];
  public spaceBulkUpdateConfirmHeaderText: string = '';
  public spaceBulkUpdateResults: BulkUpdateResults = new BulkUpdateResults();

  public roomBulkUpdates: BulkDataFieldUpdate[] = [];
  public roomAttributeUpdates: RoomAttributeUpdate[] = [];
  public roomCleaningRequirementUpdate: CleaningRequirementRef = new CleaningRequirementRef();
  public roomCurrentSpaceTypeUpdate: SpaceType = new SpaceType();
  public roomCurrentCodeUpdate: SpaceCode = new SpaceCode();
  public roomDesignSpaceTypeUpdate: SpaceType = new SpaceType();
  public roomDesignCodeUpdate: SpaceCode = new SpaceCode();
  public selectedServiceAgencyCode: string = '';
  public roomCategoryCodeUpdate: CategoryCode = new CategoryCode();
  public selectedDmisId: string = '';
  public roomDmisUpdate: DmisIdRef = new DmisIdRef();
  public roomFloorUpdate: Floor = new Floor();
  public roomHazardUpdates: RoomHazardUpdate[] = [];
  public roomLastAuditDateUpdate: Date = null;
  public roomLastAuditByUpdate: string = '';
  public roomNameUpdate: string = '';
  public roomOccupancyUpdates: RoomOccupancyUpdate[] = [];
  public roomRecordStatusActiveUpdate: boolean = false;
  public roomRecordStatusInactiveUpdate: boolean = false;
  public roomSignageNameUpdate: string = '';
  public roomTagUpdate: TagRef = new TagRef;
  public roomVacantUpdate: boolean = false;
  public roomZoneUpdate: Zone = new Zone();

  public updateActionList: TextValue[] = [
    {'text': 'Add', 'value': 'ADD'},
    {'text': 'Remove', 'value': 'REMOVE'},
    {'text': 'Update', 'value': 'UPDATE'}
  ];

  public updateActionListMinusUpdate: TextValue[] = [
    {'text': 'Add', 'value': 'ADD'},
    {'text': 'Remove', 'value': 'REMOVE'}
  ];

  public bulkUpdateFields: string[] = [
    this.ATTRIBUTES,
    this.AUDIT_DATA,
    this.CATEGORY_CODE,
    this.CLEANING_REQUIREMENT,
    this.CURRENT_ROOM_TYPE_AND_CODE,
    this.DESIGN_ROOM_TYPE_AND_CODE,
    this.DMIS,
    this.FLOOR,
    this.HAZARDS,
    this.NAME,
    this.OCCUPANCIES,
    this.RECORD_STATUS_ACTIVE,
    this.RECORD_STATUS_INACTIVE,
    this.SIGNAGE_NAME,
    this.TAG,
    this.VACANT,
    this.ZONE,
  ];


  constructor() {
  }

  public areAllValuesInArrayIdentical(array) {
  }

  public areRoomsInSameFacility() {
  }

  public doRoomsHaveCommonCurrentType() {
  }

  public buildRoomsSiteIds() {
  }

  public reorderSelectedRooms() {
  }

  public bulkUpdateRoomAttributesToRooms(roomIds: string[], roomAttributeUpdates: RoomAttributeUpdate[]) {
  }

  public bulkUpdateRoomHazardsToRooms(roomIds: string[], roomHazardUpdates: RoomHazardUpdate[]) {
  }

  public clearBulkUpdates() {
  }

  public confirmBulkUpdates() {
  }

  public getUpdateActionTextByValue(value: string) {
  }

  public goToSpaceManagement() {
  }

  public goToSpaceBulkUpdateResults() {
  }

  public initializeAndAddAttributeUpdate(): void {
  }

  public initializeAndAddHazardUpdate(): void {
  }

  public initializeBulkUpdateComponent() {
  }

  public loadRoomTypes() {
  }

  public setSpaceBulkUpdateConfirmHeaderText() {
  }

  public verifyBulkUpdatesAreValid() {
  }
}
