import {MedicalEquipmentWorkOrderApiService} from '../medical-equipment/services/medical-equipment-work-order-api.service';
import {CoreWorkOrderApiService} from '../core-work-orders/services/core-work-order-api.service';
import {Injectable} from '@angular/core';
import {WorkOrderDomain} from '../models/work-order-domain.enum';
import {WorkOrderApiService} from '../core-work-orders/services/work-order-api.service';
import {RealPropertyWorkOrderApiService} from '../real-property/services/real-property-work-order-api.service';

@Injectable({
  providedIn: 'root'
})
export class WorkOrderApiServiceFactory {
  private domainApi: Map<WorkOrderDomain, WorkOrderApiService> = new Map<WorkOrderDomain, WorkOrderApiService>();

  constructor(private coreWorkOrderApiService: CoreWorkOrderApiService,
              private realPropertyWorkOrderApiService: RealPropertyWorkOrderApiService,
              private medicalEquipmentWorkOrderApiService: MedicalEquipmentWorkOrderApiService) {
    this.domainApi[WorkOrderDomain.MEDICAL_EQUIPMENT] = this.medicalEquipmentWorkOrderApiService;
    this.domainApi[WorkOrderDomain.REAL_PROPERTY] = this.realPropertyWorkOrderApiService;
    this.domainApi[WorkOrderDomain.CORE] = this.coreWorkOrderApiService;
  }

  public getApi(domain: string): WorkOrderApiService {
    return this.domainApi[domain];
  }
}
