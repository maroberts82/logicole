import {MaintenanceProcedureRef} from '../../maintenance-procedures/models/maintenance-procedure-ref.model';
import {FrequencyRef} from '../../maintenance-procedures/models/frequency-ref.model';
import {Recurrence} from '../../../../models/recurrence/recurrence.model';
import {Note, OrganizationRef} from '@lc-app-models';
import {ScheduleBusinessContact} from './schedule-business-contact.model';
import {Review} from './review.model';
import {AssetRef} from '../../asset-management/models/asset-ref.model';
import {FacilityRef} from '../../../real-property/models/facility-ref.model';
import {SpaceRef} from '../../../real-property/space/models/space-ref.model';
import {AssetGroupRef} from './asset-group-ref.model';
import {SiteRef} from '../../../real-property/models/site-ref.model';
import {RealPropertyFunding} from '../../../real-property/models/real-property-funding.model';

export class Schedule {
  public id: string;
  public scheduleIdentifier: string;
  public assetRefs: AssetRef[] = [];
  public assetGroupRef: AssetGroupRef;
  public maintenanceProcedureRef: MaintenanceProcedureRef;
  public isQualityAssuranceRequired: boolean;
  public isQualityControlRequired: boolean;
  public startDate: Date;
  public endDate: Date;
  public frequencyRef: FrequencyRef = new FrequencyRef();
  public recurrence: Recurrence = new Recurrence();
  public estimatedCost: number;
  public notes: Array<Note> = new Array<Note>();
  public scheduleBusinessContact: ScheduleBusinessContact = new ScheduleBusinessContact();
  public remarks: string;
  public rosterInfoLocation: string;
  public review: Review = new Review();
  public facilityRef: FacilityRef = new FacilityRef();
  public spaceRefs: SpaceRef[] = [];
  public otherLocation: string;
  public siteRef: SiteRef = new SiteRef();
  public laborFunding: RealPropertyFunding;
  public materialFunding: RealPropertyFunding;
  public managedByOrganizationRef: OrganizationRef;
  public dmlssSafetyRequirementIdentifier: string;

  public firstWorkOrderDate: Date;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.scheduleIdentifier = obj && obj.scheduleIdentifier;
    this.assetRefs = obj && obj.assetRefs || [];
    this.assetGroupRef = obj && obj.assetGroupRef || null;
    this.maintenanceProcedureRef = obj && obj.maintenanceProcedureRef || null;
    this.isQualityAssuranceRequired = obj && obj.isQualityAssuranceRequired || false;
    this.isQualityControlRequired = obj && obj.isQualityControlRequired || false;
    this.startDate = obj && obj.startDate;
    this.endDate = obj && obj.endDate;
    this.frequencyRef = obj && obj.frequencyRef || new FrequencyRef();
    this.recurrence = obj && obj.recurrence || new Recurrence();
    this.estimatedCost = obj && obj.estimatedCost || 0;
    this.notes = obj && obj.notes || new Array<Note>();
    this.scheduleBusinessContact = obj && obj.scheduleBusinessContact || new ScheduleBusinessContact();
    this.remarks = obj && obj.remarks;
    this.rosterInfoLocation = obj && obj.rosterInfoLocation;
    this.review = obj && obj.review || new Review();
    this.facilityRef = obj && obj.facilityRef || new FacilityRef();
    this.spaceRefs = obj && obj.spaceRefs || [];
    this.otherLocation = obj && obj.otherLocation;
    this.siteRef = obj && obj.siteRef || new SiteRef();
    this.firstWorkOrderDate = obj && obj.firstWorkOrderDate;
    this.laborFunding = obj && obj. laborFunding || null;
    this.materialFunding = obj && obj. materialFunding || null;
    this.managedByOrganizationRef = obj && obj.managedByOrganizationRef || new OrganizationRef();
    this.dmlssSafetyRequirementIdentifier = obj && obj.dmlssSafetyRequirementIdentifier;
  }
}
