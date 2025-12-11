import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {CoreWorkOrderApiService} from './services/core-work-order-api.service';
import {AssociatedWorkOrdersComponent} from './components/associated-work-orders/associated-work-orders.component';
import {CommonComponentsModule} from '@lc-common-components';
import {DirectivesModule} from '../../../directives/directives.module';
import {WorkOrderDomainSelectorComponent} from './components/work-order-domain-selector/work-order-domain-selector.component';
import {FormsModule} from '@angular/forms';
import {CoreWorkOrderHeaderComponent} from './components/core-work-order-header/core-work-order-header.component';
import {WorkOrderDomainElementDirective} from './directives/work-order-domain-element.directive';
import {WorkOrderDomainElementService} from './services/work-order-domain-element.service';
import {WorkOrderDomainDirective} from './directives/work-order-domain.directive';
import {PipesModule} from '../../../pipes/pipes.module';
import {CoreWorkOrderService} from './services/core-work-order.service';
import {WorkOrderUtilService} from './services/work-order-util.service';


@NgModule({
  declarations: [
    AssociatedWorkOrdersComponent,
    WorkOrderDomainSelectorComponent,
    CoreWorkOrderHeaderComponent,
    WorkOrderDomainElementDirective,
    WorkOrderDomainDirective
  ],
  imports: [
    CommonModule,
    FormsModule,
    CommonComponentsModule.forRoot(),
    DirectivesModule,
    PipesModule
  ],
  providers: [
    CoreWorkOrderApiService,
    CoreWorkOrderService,
    WorkOrderDomainElementService,
    WorkOrderUtilService
  ],
  exports: [
    AssociatedWorkOrdersComponent,
    WorkOrderDomainSelectorComponent,
    WorkOrderDomainElementDirective,
    WorkOrderDomainDirective,
    CoreWorkOrderHeaderComponent
  ]
})
export class CoreWorkOrdersModule {
}
