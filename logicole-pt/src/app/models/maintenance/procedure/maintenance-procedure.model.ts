import {MaintenanceProcedure as MP} from '../../../home/asset/maintenance-procedures/models/maintenance-procedure.model';
import {Metadata} from '../../metadata.model';
import {Attachment, OrganizationRef} from '@lc-app-models';
import {MaintenanceProcedureGenericPart} from './maintenance-procedure-generic-part.model';
import {MaintenanceProcedureTestEquipmentSpecialTool} from './maintenance-procedure-test-equipment-special-tool.model';
import {MaintenanceProcedureCatalogedPart} from './maintenance-procedure-cataloged-part.model';
import {Task} from './task.model';
import {MaintenanceProcedureMiscellaneousSupply} from './maintenance-procedure-miscellaneous-supply.model';
import {CalibrationTask} from './calibration-task.model';
import {MaintenancePlanRef} from '../../asset/maintenance/maintenance-plan-ref.model';
import {MedicalEquipmentMaintenanceProcedureSummary} from './medical-equipment-maintenance-procedure-summary.model';

// Maintenance related classes and processes will eventually be migrated to the 'maintenance' code structure
export class MaintenanceProcedure extends MP {

  public _metadata: Metadata;
  public procedureTitle: string;
  public versionNumber: number;
  public isDraft: boolean;
  public isAgencyLevel: boolean;
  public inspectionHoursRequired: number;
  public preventativeMaintenanceHoursRequired: number;
  public calibrationHoursRequired: number;
  public scheduledPartsReplacementHoursRequired: number;
  public scope: string;
  public precautions: string;
  public specialTraining: string;
  public author: string;
  public managedByNodeRef: OrganizationRef;
  public genericParts: MaintenanceProcedureGenericPart[] = [];
  public testEquipmentSpecialTools: MaintenanceProcedureTestEquipmentSpecialTool[] = [];
  public catalogedParts: MaintenanceProcedureCatalogedPart[] = [];
  public miscellaneousSupplies: MaintenanceProcedureMiscellaneousSupply[] = [];
  public preventiveMaintenanceTasks: Task[] = [];
  public inspectionTasks: Task[] = [];
  public calibrationTasks: CalibrationTask[] = [];
  public scheduledPartsReplacementTasks: Task[] = [];
  public acceptanceInspectionTasks: Task[] = [];
  public acceptanceCalibrationTasks: CalibrationTask[] = [];
  public maintenancePlanRefs: MaintenancePlanRef[] = [];
  public derivedFromProcedureSummary: MedicalEquipmentMaintenanceProcedureSummary;
  public attachments: Attachment[] = [];

  constructor(obj?: MaintenanceProcedure) {
    super(obj);
    this._metadata = obj && obj._metadata;
    this.procedureTitle = obj && obj.procedureTitle;
    this.versionNumber = obj && obj.versionNumber;
    this.isDraft = obj && obj.isDraft;
    this.isAgencyLevel = obj && obj.isAgencyLevel;
    this.inspectionHoursRequired = obj && obj.inspectionHoursRequired;
    this.preventativeMaintenanceHoursRequired = obj && obj.preventativeMaintenanceHoursRequired;
    this.calibrationHoursRequired = obj && obj.calibrationHoursRequired;
    this.scheduledPartsReplacementHoursRequired = obj && obj.scheduledPartsReplacementHoursRequired;
    this.scope = obj && obj.scope;
    this.precautions = obj && obj.precautions;
    this.specialTraining = obj && obj.specialTraining;
    this.author = obj && obj.author;
    this.managedByNodeRef = obj && obj.managedByNodeRef;
    this.genericParts = obj && obj.genericParts || [];
    this.testEquipmentSpecialTools = obj && obj.testEquipmentSpecialTools || [];
    this.catalogedParts = obj && obj.catalogedParts || [];
    this.preventiveMaintenanceTasks = obj && obj.preventiveMaintenanceTasks || [];
    this.inspectionTasks = obj && obj.inspectionTasks || [];
    this.calibrationTasks = obj && obj.calibrationTasks || [];
    this.scheduledPartsReplacementTasks = obj && obj.scheduledPartsReplacementTasks || [];
    this.acceptanceInspectionTasks = obj && obj.acceptanceInspectionTasks || [];
    this.acceptanceCalibrationTasks = obj && obj.acceptanceCalibrationTasks || [];
    this.maintenancePlanRefs = obj && obj.maintenancePlanRefs || [];
    this.derivedFromProcedureSummary = obj && obj.derivedFromProcedureSummary;
    this.attachments = obj && obj.attachments || [];
  }

}
