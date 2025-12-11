import {FacilityInformation} from './facility-information.model';
import {MaintenanceInformation} from './maintenance-information.model';
import {RequestInformation} from './request-information.model';
import {SafetyInformation} from './safety-information.model';
import {TechnologyInformation} from './technology-information.model';
import {WorkflowProcessingRef} from './workflow-processing-ref.model';
import {Attachment, Note} from '@lc-app-models';
import {AcquisitionInformation} from './acquisition-information.model';

export class EquipmentRequest {
  public id: any;
  public requestInformation: RequestInformation;
  public facilityInformation: FacilityInformation;
  public maintenanceInformation: MaintenanceInformation;
  public safetyInformation: SafetyInformation;
  public technologyInformation: TechnologyInformation;
  public acquisitionInformation: AcquisitionInformation;
  public attachments: Array<Attachment> = [];
  public catalogItem: any;
  public notes: Array<Note> = [];
  public totalOtherCost: number;
  public totalRequisitionCost: number;
  public workflowProcessingRef: WorkflowProcessingRef;
  public updatedBy: String;
  public updatedDate: Date;

  constructor(obj?: any) {
    this.id = obj && obj.id || null;
    this.facilityInformation = obj && obj.facilityInformation || new FacilityInformation();
    this.maintenanceInformation = obj && obj.maintenanceInformation || new MaintenanceInformation();
    this.requestInformation = obj && obj.requestInformation || new RequestInformation();
    this.safetyInformation = obj && obj.safetyInformation || new SafetyInformation();
    this.technologyInformation = obj && obj.technologyInformation || new TechnologyInformation();
    this.acquisitionInformation = obj && obj.acquisitionInformation || new AcquisitionInformation();
    this.attachments = obj && obj.attachments || [];
    this.catalogItem = obj && obj.catalogItem || null;
    this.notes = obj && obj.notes || [];
    this.totalOtherCost = obj && obj.totalOtherCost || 0;
    this.totalRequisitionCost = obj && obj.totalRequisitionCost || null;
    this.workflowProcessingRef = obj && obj.workflowProcessingRef || new WorkflowProcessingRef();
    this.updatedBy = obj && obj.updatedBy || '';
    this.updatedDate = obj && obj.updatedDate || null;
  }
}
