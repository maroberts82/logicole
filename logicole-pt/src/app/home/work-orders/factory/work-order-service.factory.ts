import {Injectable} from '@angular/core';
import {WorkOrderDomain} from '../models/work-order-domain.enum';
import {MedicalEquipmentWorkOrderService} from '../medical-equipment/services/medical-equipment-work-order.service';
import {CoreWorkOrderService} from '../core-work-orders/services/core-work-order.service';
import {RealPropertyWorkOrderService} from '../real-property/services/real-property-work-order.service';

@Injectable({
  providedIn: 'root'
})
export class WorkOrderServiceFactory {
  private domainService: Map<WorkOrderDomain, CoreWorkOrderService> = new Map<WorkOrderDomain, CoreWorkOrderService>();

  constructor(private coreWorkOrderService: CoreWorkOrderService,
              private realPropertyWorkOrderService: RealPropertyWorkOrderService,
              private medicalEquipmentWorkOrderService: MedicalEquipmentWorkOrderService) {
    this.domainService[WorkOrderDomain.MEDICAL_EQUIPMENT] = this.medicalEquipmentWorkOrderService;
    this.domainService[WorkOrderDomain.REAL_PROPERTY] = this.realPropertyWorkOrderService;
    this.domainService[WorkOrderDomain.CORE] = this.coreWorkOrderService;
  }

  public getService(domain: string): CoreWorkOrderService {
    return this.domainService[domain];
  }
}
