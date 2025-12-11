import {RootModule, UIRouterModule} from '@uirouter/angular';
import {RouteConstants} from '@lc-constants/*';
import {NgModule} from '@angular/core';
import {MedicalEquipmentStates} from './medical-equipment-states';

const medicalEquipmentRoutes: RootModule = {
  states: MedicalEquipmentStates,
  useHash: false,
  otherwise: RouteConstants.LOGIN.url
};

@NgModule({
  imports: [UIRouterModule.forChild(medicalEquipmentRoutes)],
  exports: [UIRouterModule],
})
export class MedicalEquipmentRoutingModule {
}
