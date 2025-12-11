import {OrganizationRef} from '@lc-app-models';
import {NomenclatureRef} from '@lc-asset-classification-models';
import {ItemRef} from '@lc-abi-models';
import {AssetRef} from '@lc-asset-management-models';
import {Metadata} from '../../metadata.model';
import {UserProfileRef} from '../../user-profile-ref.model';
import {MaintenanceInterval} from './maintenance-interval.model';
import {MedicalEquipmentMaintenanceProcedureSummary} from '@lc-maintenance-procedure-models';

export class MaintenancePlan {
  public id: string;
  public nomenclatureRef: NomenclatureRef;
  public assetRef: AssetRef;
  public itemRef: ItemRef;
  public isAgencyLevel: boolean;
  public maintenanceResponsibility: string;
  public managedByNodeRef: OrganizationRef;
  public createdByUserProfileRef: UserProfileRef;
  public revisedByUserProfileRef: UserProfileRef;
  public _metadata: Metadata;
  public maintenanceIntervals: Array<MaintenanceInterval>;
  public localProcedureSummary: MedicalEquipmentMaintenanceProcedureSummary;
  public procedureSummary: MedicalEquipmentMaintenanceProcedureSummary;

  constructor(obj?: MaintenancePlan) {
    this.id = obj && obj.id;
    this.nomenclatureRef = obj && obj.nomenclatureRef;
    this.assetRef = obj && obj.assetRef;
    this.itemRef = obj && obj.itemRef;
    this.isAgencyLevel = obj && obj.isAgencyLevel;
    this.maintenanceResponsibility = obj && obj.maintenanceResponsibility;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
    this.createdByUserProfileRef = obj && obj.createdByUserProfileRef;
    this.revisedByUserProfileRef = obj && obj.revisedByUserProfileRef;
    this.maintenanceIntervals = obj && obj.maintenanceIntervals;
    this.localProcedureSummary = obj && obj.localProcedureSummary;
    this.procedureSummary = obj && obj.procedureSummary;
  }
}
