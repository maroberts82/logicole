import {AssetRef} from '../../asset/asset-management/models/asset-ref.model';
import {AssetGroupRef} from '../../asset/asset-management/models/asset-group-ref.model';
import {MaintenanceProcedureRef} from '../../asset/maintenance-procedures/models/maintenance-procedure-ref.model';
import {ScheduleBusinessContact} from '../../asset/maintenance-schedule/models/schedule-business-contact.model';
import {SiteRef} from '../../real-property/models/site-ref.model';
import {FacilityRef} from '../../real-property/models/facility-ref.model';
import {CostSummary} from './cost-summary.model';
import {ScheduleRef} from '../../asset/asset-management/models/schedule-ref.model';

export class WorkLoadSummary {
  public id: string;
  public estimatedStartDate: Date;
  public isDeferred: boolean;
  public isSectionInspection: boolean;
  public assetRefs: AssetRef[];
  public assetGroupRef: AssetGroupRef;
  public scheduleBusinessContact: ScheduleBusinessContact;
  public maintenanceProcedureRef: MaintenanceProcedureRef;
  public siteRef: SiteRef;
  public facilityRef: FacilityRef;
  public estimatedCostSummary: CostSummary;
  public totalEstimatedLaborHours: number;
  public scheduleRef: ScheduleRef;
  public workOrderNumber: string;

  // PT Only
  public assetDisplay: string;
  public contactDisplay: string;
  public estimatedCostDisplay: string;
  public scheduleIdentifierDisplay: string;
  public nomenclatureDisplay: string;
  public isDeferredDisplay: string;
  public isSectionInspectionDisplay: string;

  constructor(obj?: any) {
    this.id = obj && obj.id;
    this.estimatedStartDate = obj && new Date(obj.estimatedStartDate) || new Date();
    this.isDeferred = obj && obj.isDeferred;
    this.isSectionInspection = obj && obj.isSectionInspection;
    this.assetRefs = obj && obj.assetRefs || [];
    this.assetGroupRef = obj && obj.assetGroupRef;
    this.scheduleBusinessContact = obj && obj.scheduleBusinessContact || new ScheduleBusinessContact();
    this.maintenanceProcedureRef = obj && obj.maintenanceProcedureRef || new MaintenanceProcedureRef();
    this.siteRef = obj && obj.siteRef || new SiteRef();
    this.facilityRef = obj && obj.facilityRef || new FacilityRef();
    this.estimatedCostSummary = obj && obj.estimatedCostSummary || new CostSummary();
    this.totalEstimatedLaborHours = obj && obj.totalEstimatedLaborHours;
    this.scheduleRef = obj && obj.scheduleRef || new ScheduleRef();
    this.workOrderNumber = obj && obj.workOrderNumber || '';
    this.assetDisplay = obj && obj.assetDisplay || '';
    this.contactDisplay = obj && obj.contactDisplay || '';
    this.estimatedCostDisplay = obj && obj.estimatedCostDisplay || '';
    this.scheduleIdentifierDisplay = obj && obj.scheduleIdentifierDisplay || '';
    this.nomenclatureDisplay = obj && obj.nomenclatureDisplay || '';
    this.isDeferredDisplay = obj && obj.isDeferredDisplay || '';
    this.isSectionInspectionDisplay = obj && obj.isSectionInspectionDisplay || '';
  }
}
