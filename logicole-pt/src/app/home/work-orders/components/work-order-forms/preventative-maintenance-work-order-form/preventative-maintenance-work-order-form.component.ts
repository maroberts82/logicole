import {Component, EventEmitter, Input, OnDestroy, OnInit, Output} from '@angular/core';
import {WorkOrder} from '../../../models/work-order.model';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {WorkOrdersApiService} from '../../../services/work-orders-api.service';
import {PreventativeMaintenanceWorkOrderForm} from '../../../models/preventative-maintenance-work-order-form.model';
import {WorkRequestReport} from '../../../models/work-request-report.model';
import {ReportColumn} from '../../../models/report-column.model';

@Component({
  selector: 'lc-preventative-maintenance-work-order-form',
  templateUrl: './preventative-maintenance-work-order-form.component.html'
})
export class PreventativeMaintenanceWorkOrderFormComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public workOrders: WorkOrder[];
  @Input()
  public isWithActions: boolean;
  @Input()
  public isWithSpecifications: boolean;
  @Input()
  public isWithPassFail: boolean;
  @Input()
  public isWithEngineering: boolean;
  @Output()
  public loadComplete: EventEmitter<boolean> = new EventEmitter<boolean>();
  public isLoadComplete: boolean;
  public reportData: PreventativeMaintenanceWorkOrderForm[];
  public totalEquipmentColumns: number;
  private remainingEquipmentColumns: number;

  public readonly IDENTIFIER: number = 0;
  public readonly ENGINEERING_ID: number = 1;
  public readonly ROOM_NUMBER: number = 2;
  public readonly OTHER_LOCATION: number = 3;
  public readonly RISK_FACTOR: number = 4;
  public readonly MANUFACTURER: number = 5;
  public readonly MODEL_NUMBER: number = 6;
  public readonly SERIAL_NUMBER: number = 7;
  public readonly CONDITION: number = 8;
  public readonly SERVICE_LIFE_REMAINING: number = 9;
  public readonly PASS: number = 10;
  public readonly FAIL: number = 11;
  public readonly SPECIFICATION_UNIT: number = 12;
  public readonly SPECIFICATION_VALUE: number = 13;

  public equipmentColumns: ReportColumn[] = [
    {name: 'identifier', weight: 1},
    {name: 'engineeringId', weight: 1},
    {name: 'roomNumber', weight: 1},
    {name: 'otherLocation', weight: 1},
    {name: 'riskFactor', weight: 1},
    {name: 'manufacturer', weight: 1},
    {name: 'modelNumber', weight: 1},
    {name: 'serialNumber', weight: 1},
    {name: 'condition', weight: 1},
    {name: 'serviceLifeRemaining', weight: 1},
    {name: 'pass', weight: 1},
    {name: 'fail', weight: 1},
    {name: 'specificationUnit', weight: 1},
    {name: 'specificationValue', weight: 1}
  ];

  constructor(private workOrdersApiService: WorkOrdersApiService) {
  }

  public ngOnInit() {
    const workOrderIds = [];
    this.workOrders.forEach(workOrder => workOrderIds.push(workOrder.id));
    const workRequestReport: WorkRequestReport = new WorkRequestReport();
    workRequestReport.isWithActions = this.isWithActions;
    workRequestReport.isWithSpecifications = this.isWithSpecifications;
    workRequestReport.isWithPassFail = this.isWithPassFail;
    workRequestReport.isWithEngineering = this.isWithEngineering;
    workRequestReport.workOrderIds = workOrderIds;

    this.workOrdersApiService.generatePreventativeMaintenanceWorkRequestForm(workRequestReport).pipe(
      takeUntil(this.destroy$)
    ).subscribe((reportData) => {
      this.reportData = reportData;
      this.loadForm();
    });
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadForm(): void {
    this.loadComplete.emit(true);
    this.isLoadComplete = true;
    this.calculateEquipmentColumns();
  }


  private calculateEquipmentColumns(): void {
    this.totalEquipmentColumns = 6;

    if (this.isWithEngineering) {
      this.totalEquipmentColumns++;
    } else {
      this.equipmentColumns[this.ENGINEERING_ID].hidden = true;
    }

    if (this.isWithSpecifications && !this.isWithPassFail) {
      this.totalEquipmentColumns += 3;
      this.equipmentColumns[this.RISK_FACTOR].hidden = true;
    } else if (this.isWithSpecifications) {
      this.totalEquipmentColumns += 2;
      this.equipmentColumns[this.RISK_FACTOR].hidden = true;
      this.equipmentColumns[this.CONDITION].hidden = true;
    } else {
      this.totalEquipmentColumns++;
      this.equipmentColumns[this.SPECIFICATION_UNIT].hidden = true;
      this.equipmentColumns[this.SPECIFICATION_VALUE].hidden = true;
      this.equipmentColumns[this.CONDITION].hidden = true;
    }

    if (this.isWithPassFail) {
      this.totalEquipmentColumns += 3;
    } else {
      this.equipmentColumns[this.SERVICE_LIFE_REMAINING].hidden = true;
      this.equipmentColumns[this.PASS].hidden = true;
      this.equipmentColumns[this.FAIL].hidden = true;
    }

    const numberOfConditional = this.totalEquipmentColumns - 6;
    this.remainingEquipmentColumns = 6 - numberOfConditional;

    this.equipmentColumns[this.IDENTIFIER].weight += this.reduceRemainingEquipmentColumns();
    this.equipmentColumns[this.ROOM_NUMBER].weight += this.reduceRemainingEquipmentColumns();
    this.equipmentColumns[this.OTHER_LOCATION].weight += this.reduceRemainingEquipmentColumns();
    this.equipmentColumns[this.MANUFACTURER].weight += this.reduceRemainingEquipmentColumns();
    this.equipmentColumns[this.MODEL_NUMBER].weight += this.reduceRemainingEquipmentColumns();
    this.equipmentColumns[this.SERIAL_NUMBER].weight += this.reduceRemainingEquipmentColumns();
    this.equipmentColumns[this.IDENTIFIER].weight += (this.remainingEquipmentColumns > 0 ? this.remainingEquipmentColumns : 0);
  }

  private reduceRemainingEquipmentColumns(): number {
    return this.remainingEquipmentColumns-- > 0 ? 1 : 0;
  }
}
