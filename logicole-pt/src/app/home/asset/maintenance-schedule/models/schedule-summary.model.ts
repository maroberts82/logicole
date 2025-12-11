import {Recurrence} from '../../../../models/recurrence/recurrence.model';
import {ScheduleBusinessContact} from './schedule-business-contact.model';
import {AssetGroupRef} from './asset-group-ref.model';
import {MaintenanceProcedureRef} from '../../maintenance-procedures/models/maintenance-procedure-ref.model';
import {AssetRef} from '../../asset-management/models/asset-ref.model';
import {SiteRef} from '../../../real-property/models/site-ref.model';
import {FacilityRef} from '../../../real-property/models/facility-ref.model';

export class ScheduleSummary {
  public id: string;
  public scheduleIdentifier: string;
  public assetRefs: AssetRef[] = [];
  public assetGroupRef: AssetGroupRef = new AssetGroupRef();
  public maintenanceProcedureRef: MaintenanceProcedureRef = new MaintenanceProcedureRef();
  public isQualityAssuranceRequired: boolean;
  public isQualityControlRequired: boolean;
  public startDate: Date;
  public endDate: Date;
  public recurrence: Recurrence = new Recurrence();
  public scheduleBusinessContact: ScheduleBusinessContact = new ScheduleBusinessContact();
  public siteRef: SiteRef = new SiteRef();
  public facilityRef: FacilityRef = new FacilityRef();
  public dmlssSafetyRequirementIdentifier: string;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.scheduleIdentifier = obj && obj.scheduleIdentifier;
    this.assetRefs = obj && obj.assetRefs || [];
    this.assetGroupRef = obj && obj.assetGroupRef || new AssetGroupRef();
    this.maintenanceProcedureRef = obj && obj.maintenanceProcedureRef || new MaintenanceProcedureRef();
    this.isQualityAssuranceRequired = obj && obj.isQARequired;
    this.isQualityControlRequired = obj && obj.isQCRequired;
    this.startDate = obj && obj.startDate;
    this.endDate = obj && obj.endDate;
    this.recurrence = obj && obj.recurrence || new Recurrence();
    this.scheduleBusinessContact = obj && obj.scheduleBusinessContact || new ScheduleBusinessContact();
    this.siteRef = obj && obj.siteRef ? new SiteRef(obj.siteRef) : new SiteRef();
    this.facilityRef = obj && obj.facilityRef ? new FacilityRef(obj.facilityRef) : new FacilityRef();
    this.dmlssSafetyRequirementIdentifier = obj && obj.dmlssSafetyRequirementIdentifier;
  }
}
