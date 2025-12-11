import {ReportEquipment} from './report-equipment.model';
import {WorkOrderForm} from './work-order-form.model';
import {ReportRoom} from './report-room.model';

export class UnscheduledWorkRequestForm extends WorkOrderForm {
  public equipment: Array<ReportEquipment>;
  public rooms: Array<ReportRoom>;
  public unscheduledWorkOrders: string;
}
