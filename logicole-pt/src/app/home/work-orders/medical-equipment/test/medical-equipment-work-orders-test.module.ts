import {ModuleWithProviders, NgModule} from '@angular/core';
import {MedicalEquipmentModule} from '../medical-equipment.module';
import {MedicalEquipmentWorkOrderApiService} from '../services/medical-equipment-work-order-api.service';
import {MedicalEquipmentWorkOrderApiServiceMock} from '../mocks/medical-equipment-work-order-api.service.mock';
import {CoreWorkOrdersTestModule} from '../../core-work-orders/core-work-orders-test.module';
import {MedicalEquipmentWorkOrderService} from '../services/medical-equipment-work-order.service';
import {MedicalEquipmentWorkOrderServiceMock} from '../mocks/medical-equipment-work-order.service.mock';

@NgModule({
  imports: [MedicalEquipmentModule, CoreWorkOrdersTestModule.forRoot()],
  exports: [MedicalEquipmentModule]
})
export class MedicalEquipmentWorkOrdersTestModule {
  public static forRoot(): ModuleWithProviders<MedicalEquipmentWorkOrdersTestModule> {
    return {
      ngModule: MedicalEquipmentWorkOrdersTestModule,
      providers: [
        {provide: MedicalEquipmentWorkOrderApiService, useClass: MedicalEquipmentWorkOrderApiServiceMock},
        {provide: MedicalEquipmentWorkOrderService, useClass: MedicalEquipmentWorkOrderServiceMock}
      ]
    };
  }

}

