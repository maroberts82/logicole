import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {CommonComponentsModule} from '@lc-common-components';
import {DirectivesModule} from '../../../directives/directives.module';
import {ReferenceDataRoutingModule} from './reference-data-routing.module';
import {ReferenceDataLookupComponent} from './view/reference-data-lookup/reference-data-lookup.component';
import {WorkOrdersService} from '../../work-orders/services/work-orders.service';
import {WorkOrdersApiService} from '../../work-orders/services/work-orders-api.service';
import {ClassificationTypeComponent} from './component/work-orders/classification-type/classification-type.component';
import {CmmsExpenseCenterComponent} from './component/work-orders/cmms-expense-center/cmms-expense-center.component';
import {PriorityGroupComponent} from './component/work-orders/priority-group/priority-group.component';
import {WorkOrderTypeComponent} from './component/work-orders/work-order-type/work-order-type.component';
import {UIRouterModule} from '@uirouter/angular';
import {GenericPartsComponent} from './component/maintenance-procedures/generic-parts/generic-parts.component';
import {MaintenanceProcedureApiService} from '../maintenance-procedure/services/maintenance-procedure-api.service';
import {TestEquipmentSpecialToolsComponent} from './component/maintenance-procedures/test-equipment-special-tools/test-equipment-special-tools.component';
import {SpecialCharactersComponent} from './component/maintenance-procedures/special-characters/special-characters.component';
import {MiscellaneousSuppliesComponent} from './component/maintenance-procedures/miscellaneous-supplies/miscellaneous-supplies.component';
import {MaintenanceCoreModule} from '../maintenance-core/maintenance-core.module';
import {MasterTrainingComponent} from './component/personnel/master-training/master-training.component';

@NgModule({
  declarations: [
    ReferenceDataLookupComponent,
    ClassificationTypeComponent,
    CmmsExpenseCenterComponent,
    PriorityGroupComponent,
    WorkOrderTypeComponent,
    GenericPartsComponent,
    TestEquipmentSpecialToolsComponent,
    MiscellaneousSuppliesComponent,
    SpecialCharactersComponent,
    MasterTrainingComponent
  ],
  imports: [
    CommonModule,
    FormsModule,
    CommonComponentsModule.forRoot(),
    PipesModule.forRoot(),
    UIRouterModule,
    ReferenceDataRoutingModule,
    DirectivesModule,
    MaintenanceCoreModule
  ],
  providers: [
    WorkOrdersService,
    WorkOrdersApiService,
    MaintenanceProcedureApiService
  ],
  exports: []
})
export class ReferenceDataModule {
}
