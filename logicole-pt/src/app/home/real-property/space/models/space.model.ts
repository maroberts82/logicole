import {Attachment, Note} from '@lc-app-models';
import {CategoryCode} from '../../models/category-code.model';
import {FacilityRef} from '../../models/facility-ref.model';
import {FloorRef} from './floor-ref.model';
import {OccupantSummary} from './occupant-summary.model';
import {RoomAttribute} from './room-attribute.model';
import {RoomCleaningRequirement} from './room-cleaning-requirement.model';
import {SpaceCode} from './space-code.model';
import {RoomDataDrop} from './room-data-drop.model';
import {RoomHazard} from './room-hazard.model';
import {RoomMeasurement} from './room-measurement.model';
import {RoomOccupancy} from './room-occupancy.model';
import {RoomPhone} from './room-phone.model';
import {SpaceType} from './space-type.model';
import {SpaceTypeRef} from './space-type-ref.model';
import {ZoneRef} from './zone-ref.model';
import {CategoryCodeRef} from '../../models/category-code-ref.model';
import {SiteRef} from '../../models/site-ref.model';
import {Occupant} from './occupant.model';
import {TagRef} from '../../../../models/tag-ref.model';
import {DmisIdRef} from '../../models/dmis-id-ref.model';
import {CustomFieldValue} from '../../../../models/custom-field-value.model';

export class Room {
  public id: string = '';
  public localName: string = '';

  public identifier: string = '';
  public currentSpaceTypeRef: SpaceTypeRef;
  public currentCode: string = '';
  public designSpaceTypeRef: SpaceTypeRef;

  public designCode: string = '';
  public floorRef: FloorRef;
  public facilityRef: FacilityRef;
  public siteRef: SiteRef;
  public categoryCodeRef: CategoryCodeRef;
  public dmisIdRef: DmisIdRef;
  public zoneRefs: ZoneRef[] = [];
  public localNumber: string = '';
  public isVacant: boolean = false;
  public signageName: string = '';
  public tagRefList: Array<TagRef> = [];
  public isRecordActive: boolean = false;
  public lastAuditDate: Date;
  public lastAuditBy: string;
  public phones: RoomPhone[] = [];
  public dataDrops: RoomDataDrop[] = [];
  public cleaningReq: RoomCleaningRequirement;
  public measurement: RoomMeasurement;
  public attributes: RoomAttribute[] = [];
  public hazards: RoomHazard[] = [];
  public occupants: RoomOccupancy[] = [];
  public customFieldValues: CustomFieldValue[] = [];
  public attachments: Attachment[] = [];
  public notes: Note[] = [];
  public siteDodaac: string = '';
  public dmlssRoomSerial: number;

  // PT only
  public retrievedCategoryCode: CategoryCode;
  public retrievedCurrentRoomType: SpaceType;
  public retrievedCurrentCode: SpaceCode;
  public retrievedDesignRoomType: SpaceType;
  public retrievedDesignCode: SpaceCode;
  public retrievedOccupants: OccupantSummary[] = [];
  public showPrimaryOccupantWarning: boolean = false;
  public isRoomActiveFormatted: string = '';
  public selectedCurrentSpaceType: SpaceType;
  public selectedDesignSpaceType: SpaceType;
  public selectedDmisIdRef: DmisIdRef;
  public selectedServiceAgency: string;
  public selectedCategoryCodeRef: CategoryCodeRef;
  public selectedOccupant: Occupant;
  public defer: boolean = false;
  public primaryOccupant: string = '';
  public selected: boolean = false;

  constructor(obj?: Room) {
    this.id = obj && obj.id || '';
    this.localName = obj && obj.localName || '';

    this.identifier = obj && obj.identifier || '';
    this.currentSpaceTypeRef = obj && obj.currentSpaceTypeRef || new SpaceTypeRef();
    this.currentCode = obj && obj.currentCode || '';
    this.designSpaceTypeRef = obj && obj.designSpaceTypeRef || new SpaceTypeRef();

    this.designCode = obj && obj.designCode || '';
    this.floorRef = obj && obj.floorRef || new FloorRef();
    this.facilityRef = obj && obj.facilityRef || new FacilityRef();
    this.siteRef = obj && obj.siteRef || new SiteRef();
    this.categoryCodeRef = obj && obj.categoryCodeRef || new CategoryCodeRef();
    this.floorRef = obj && obj.floorRef || new FloorRef();
    this.dmisIdRef = obj && obj.dmisIdRef || new DmisIdRef();
    this.selectedServiceAgency = obj && obj.selectedServiceAgency || '';
    this.selectedCategoryCodeRef = obj && obj.selectedCategoryCodeRef || null;
    this.selectedOccupant = obj && obj.selectedOccupant || null;

    this.localNumber = obj && obj.localNumber || '';
    this.isVacant = obj && obj.isVacant || false;
    this.signageName = obj && obj.signageName || '';
    this.tagRefList = obj && obj.tagRefList || [];
    this.isRecordActive = obj && obj.isRecordActive || false;
    this.lastAuditDate = obj && obj.lastAuditDate || null;
    this.lastAuditBy = obj && obj.lastAuditBy || '';

    if (obj && obj.zoneRefs) {
      this.zoneRefs = [];
      for (let i = 0; i < obj.zoneRefs.length; i++) {
        this.zoneRefs.push(new ZoneRef(obj.zoneRefs[i]));
      }
    } else {
      this.zoneRefs = [];
    }

    if (obj && obj.phones) {
      this.phones = [];
      for (let i = 0; i < obj.phones.length; i++) {
        this.phones.push(new RoomPhone(obj.phones[i]));
      }
    } else {
      this.phones = [];
    }

    if (obj && obj.dataDrops) {
      this.dataDrops = [];
      for (let i = 0; i < obj.dataDrops.length; i++) {
        this.dataDrops.push(obj.dataDrops[i]);
      }
    } else {
      this.dataDrops = [];
    }

    this.cleaningReq = obj && obj.cleaningReq || new RoomCleaningRequirement();
    this.measurement = obj && obj.measurement || new RoomMeasurement();

    if (obj && obj.attributes) {
      this.attributes = [];
      for (let i = 0; i < obj.attributes.length; i++) {
        this.attributes.push(obj.attributes[i]);
      }
    } else {
      this.attributes = [];
    }

    if (obj && obj.hazards) {
      this.hazards = [];
      for (let i = 0; i < obj.hazards.length; i++) {
        this.hazards.push(obj.hazards[i]);
      }
    } else {
      this.hazards = [];
    }

    if (obj && obj.occupants) {
      this.occupants = [];
      for (let i = 0; i < obj.occupants.length; i++) {
        this.occupants.push(obj.occupants[i]);
      }
    } else {
      this.occupants = [];
    }

    if (obj && obj.attachments) {
      this.attachments = [];
      for (let i = 0; i < obj.attachments.length; i++) {
        this.attachments.push(obj.attachments[i]);
      }
    } else {
      this.attachments = [];
    }

    if (obj && obj.notes) {
      this.notes = [];
      for (let i = 0; i < obj.notes.length; i++) {
        this.notes.push(obj.notes[i]);
      }
    } else {
      this.notes = [];
    }

    this.siteDodaac = obj && obj.siteDodaac || '';
    this.dmlssRoomSerial = obj && obj.dmlssRoomSerial || 0;

    this.customFieldValues = obj && obj.customFieldValues || [];
    this.retrievedCategoryCode = obj && obj.retrievedCategoryCode || new CategoryCode();
    this.retrievedCurrentRoomType = obj && obj.retrievedCurrentRoomType || new SpaceType();
    this.retrievedCurrentCode = obj && obj.retrievedCurrentCode || new SpaceCode();
    this.retrievedDesignRoomType = obj && obj.retrievedDesignRoomType || new SpaceType();
    this.retrievedDesignCode = obj && obj.retrievedDesignCode || new SpaceCode();
    if (obj && obj.retrievedOccupants) {
      this.retrievedOccupants = [];
      for (let i = 0; i < obj.retrievedOccupants.length; i++) {
        this.retrievedOccupants.push(obj.retrievedOccupants[i]);
      }
    } else {
      this.retrievedOccupants = [];
    }
    this.showPrimaryOccupantWarning = obj && obj.showPrimaryOccupantWarning || false;
    this.isRoomActiveFormatted = obj && obj.isRoomActiveFormatted || '';
    this.selectedCurrentSpaceType = obj && obj.selectedCurrentSpaceType || null;
    this.selectedDesignSpaceType = obj && obj.selectedDesignSpaceType || null;
    this.selectedDmisIdRef = obj && obj.selectedDmisIdRef || null;
    this.defer = obj && obj.defer || false;
    this.primaryOccupant = obj && obj.primaryOccupant || '';
    this.selected = obj && obj.selected || false;

  }
}

