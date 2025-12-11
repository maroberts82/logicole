import {ModuleWithProviders, NgModule} from '@angular/core';
import {CoreWorkOrderApiService} from './services/core-work-order-api.service';
import {CoreWorkOrderService} from './services/core-work-order.service';
import {CoreWorkOrderApiServiceMock} from './services/core-work-order-api.service.mock';
import {WorkOrderDomainElementService} from './services/work-order-domain-element.service';
import {WorkOrderUtilService} from './services/work-order-util.service';
import {CoreWorkOrdersModule} from './core-work-orders.module';
import {MainNavService} from '../../main-nav/main-nav.service';
import {MainNavServiceMock} from '../../main-nav/main-nav.service.mock';
import {UtilService} from '../../../services/util.service';
import {CurrencyPipe} from '@angular/common';

@NgModule({
  imports: [CoreWorkOrdersModule],
  exports: [CoreWorkOrdersModule]
})
export class CoreWorkOrdersTestModule {
  public static forRoot(): ModuleWithProviders<CoreWorkOrdersTestModule> {
    return {
      ngModule: CoreWorkOrdersTestModule,
      providers: [
        WorkOrderUtilService,
        WorkOrderDomainElementService,
        {provide: CoreWorkOrderApiService, useClass: CoreWorkOrderApiServiceMock},
        {provide: CoreWorkOrderService, useClass: CoreWorkOrderApiServiceMock},
        {provide: MainNavService, useClass: MainNavServiceMock},
        UtilService,
        CurrencyPipe
      ]
    };
  }

}

