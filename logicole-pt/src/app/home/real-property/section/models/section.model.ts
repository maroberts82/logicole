import {Attachment, Note, OrganizationRef} from '@lc-app-models';
import {FacilityRef} from '../../models/facility-ref.model';
import {FloorRef} from '../../space/models/floor-ref.model';
import {FacilitySystemRef} from '../../../asset/maintenance-procedures/models/facility-system-ref.model';
import {FacilitySubsystemRef} from '../../../asset/maintenance-procedures/models/facility-subsystem-ref.model';
import {AssemblyCategoryRef} from '../../../asset/maintenance-procedures/models/assembly-category-ref.model';
import {AssetRef} from '../../../asset/asset-management/models/asset-ref.model';
import {PaintTypeRef} from '../../reference-data/sections-lookup/models/paint-type-ref.model';
import {SectionCondition} from './section-condition.model';
import {ComponentSubtypeRef} from '../../reference-data/sections-lookup/models/component-subtype-ref.model';
import {TagRef} from '../../../../models/tag-ref.model';
import {CustomFieldValue} from '../../../../models/custom-field-value.model';

export class Section {
  public id: string = ``;

  // Header..
  public sectionName: string = '';
  public facilityRef: FacilityRef;
  public floorRef: FloorRef;
  public sectionConditionIndex: number;
  public tagRefList: TagRef[] = [];
  public managedByNodeRef: OrganizationRef;

  // System Information...
  public systemRef: FacilitySystemRef;
  public systemConditionIndex: number;
  public systemReplacementCost: number;
  public externalSystemGuid: string = '';

  public subsystemRef: FacilitySubsystemRef;
  public subsystemConditionIndex: number;
  public subsystemReplacementCost: number;
  public externalSubsystemGuid: string = '';

  // Classification..
  public assemblyCategoryRef: AssemblyCategoryRef;
  public componentSubtypeRef: ComponentSubtypeRef;

  // Section Details..
  public quantity_1: number;
  public measurementUnit_1: string = '';
  public quantity_2: number;
  public measurementUnit_2: string = '';

  public sectionReplacementCost: number;

  public installYear: string = '';
  public installYearEstimatedInd: boolean = false;

  public renewalYear: string = '';
  public renewalYearEstimatedInd: boolean = false;
  public sectionAge: number;
  public remainingServiceLife: number;
  public externalSystemSectionGuid: string = null;

  public designLife: number;
  public designLifeRemaining: number;

  // Paint...
  public paintedInd: boolean = false;
  public paintedYear: string = '';
  public paintTypeRef: PaintTypeRef;
  public remainingPaintLife: number;

  // Comments
  public comments: string = '';

  // condition...
  public sectionConditionList: SectionCondition[] = [];

  // work items...
  // TBD

  // asset
  public assetRefList: AssetRef[] = [];

  // additional..
  public lastAuditDate: Date;
  public lastAuditBy: string = '';

  // miscellaneous
  public isRecordActive: boolean = false;

  // attachments
  public attachments: Attachment[] = [];

  public customFieldValues: CustomFieldValue[] = [];

  // notes
  public notes: Note[] = [];

  // dmlss links
  public siteDodaac: string = '';
  public dmlssSectionSerial: number;

  public isLinkedToSMS: boolean = false;

  // PT only
  public currentSectionConditionList: SectionCondition[] = [];
  public historicalSectionConditionList: SectionCondition[] = [];

  constructor(obj?: Section) {
    this.id = obj && obj.id || '';
    this.sectionName = obj && obj.sectionName || '';
    this.facilityRef = obj && obj.facilityRef || new FacilityRef();
    this.managedByNodeRef = obj && obj.managedByNodeRef || null;
    this.floorRef = obj && obj.floorRef || new FloorRef();
    this.sectionConditionIndex = obj && obj.sectionConditionIndex || 0;
    if (obj && obj.tagRefList) {
      this.tagRefList = [];
      for (let i = 0; i < obj.tagRefList.length; i++) {
        this.tagRefList.push(new TagRef(obj.tagRefList[i]));
      }
    } else {
      this.tagRefList = [];
    }

    this.systemRef = obj && obj.systemRef || new FacilitySystemRef();
    this.systemConditionIndex = obj && obj.systemConditionIndex || 0;
    this.systemReplacementCost = obj && obj.systemReplacementCost || 0;
    this.externalSystemGuid = obj && obj.externalSystemGuid || '';

    this.subsystemRef = obj && obj.subsystemRef || new FacilitySubsystemRef();
    this.subsystemConditionIndex = obj && obj.subsystemConditionIndex || 0;
    this.subsystemReplacementCost = obj && obj.subsystemReplacementCost || 0;
    this.externalSubsystemGuid = obj && obj.externalSubsystemGuid || '';

    this.assemblyCategoryRef = obj && obj.assemblyCategoryRef || new AssemblyCategoryRef();
    this.componentSubtypeRef = obj && obj.componentSubtypeRef || new ComponentSubtypeRef();

    this.quantity_1 = obj && obj.quantity_1 || 0;
    this.measurementUnit_1 = obj && obj.measurementUnit_1 || '';
    this.quantity_2 = obj && obj.quantity_2 || 0;
    this.measurementUnit_2 = obj && obj.measurementUnit_2 || '';

    this.sectionReplacementCost = obj && obj.sectionReplacementCost || 0;

    this.installYear = obj && obj.installYear || '';
    this.installYearEstimatedInd = obj && obj.installYearEstimatedInd || false;

    this.renewalYear = obj && obj.renewalYear || '';
    this.renewalYearEstimatedInd = obj && obj.renewalYearEstimatedInd || false;
    this.sectionAge = obj && obj.sectionAge || 0;
    this.remainingServiceLife = obj && obj.remainingServiceLife || 0;
    this.externalSystemSectionGuid = obj && obj.externalSystemSectionGuid || null;

    this.designLife = obj && obj.designLife || 0;
    this.designLifeRemaining = obj && obj.designLifeRemaining || 0;

    this.paintedInd = obj && obj.paintedInd || false;
    this.paintedYear = obj && obj.paintedYear || '';
    this.paintTypeRef = obj && obj.paintTypeRef || new PaintTypeRef();
    this.remainingPaintLife = obj && obj.remainingPaintLife || 0;

    this.comments = obj && obj.comments || '';
    this.customFieldValues = obj && obj.customFieldValues || [];

    if (obj && obj.sectionConditionList) {
      this.sectionConditionList = [];
      for (let i = 0; i < obj.sectionConditionList.length; i++) {
        this.sectionConditionList.push(new SectionCondition(obj.sectionConditionList[i]));
      }
    } else {
      this.sectionConditionList = [];
    }

    if (obj && obj.assetRefList) {
      this.assetRefList = [];
      for (let i = 0; i < obj.assetRefList.length; i++) {
        this.assetRefList.push(new AssetRef(obj.assetRefList[i]));
      }
    } else {
      this.assetRefList = [];
    }

    this.lastAuditDate = obj && obj.lastAuditDate || null;
    this.lastAuditBy = obj && obj.lastAuditBy || '';

    this.isRecordActive = obj && obj.isRecordActive || false;

    if (obj && obj.attachments) {
      this.attachments = [];
      for (let i = 0; i < obj.attachments.length; i++) {
        this.attachments.push(new Attachment(obj.attachments[i]));
      }
    } else {
      this.attachments = [];
    }

    if (obj && obj.notes) {
      this.notes = [];
      for (let i = 0; i < obj.notes.length; i++) {
        this.notes.push(new Note(obj.notes[i]));
      }
    } else {
      this.notes = [];
    }

    this.siteDodaac = obj && obj.siteDodaac || '';
    this.dmlssSectionSerial = obj && obj.dmlssSectionSerial || 0;

    this.isLinkedToSMS = obj && obj.isLinkedToSMS || false;

    // PT only
    if (obj && obj.currentSectionConditionList) {
      this.currentSectionConditionList = [];
      for (let i = 0; i < obj.currentSectionConditionList.length; i++) {
        this.currentSectionConditionList.push(new SectionCondition(obj.currentSectionConditionList[i]));
      }
    } else {
      this.currentSectionConditionList = [];
    }
    if (obj && obj.historicalSectionConditionList) {
      this.historicalSectionConditionList = [];
      for (let i = 0; i < obj.historicalSectionConditionList.length; i++) {
        this.historicalSectionConditionList.push(new SectionCondition(obj.historicalSectionConditionList[i]));
      }
    } else {
      this.historicalSectionConditionList = [];
    }
  }
}

