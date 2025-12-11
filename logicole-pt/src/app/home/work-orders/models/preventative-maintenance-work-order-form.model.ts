import {ReportEquipment} from './report-equipment.model';
import {WorkOrderForm} from './work-order-form.model';
import {ReportSchedule} from './report-schedule.model';

export class PreventativeMaintenanceWorkOrderForm extends WorkOrderForm {
  public equipment: Array<ReportEquipment>;
  public nomenclatures: string;
  public unscheduledWorkOrders: string;
  public schedule: ReportSchedule;
  public safetyPrecautions: string;
  public totalEquipment: number;
}
