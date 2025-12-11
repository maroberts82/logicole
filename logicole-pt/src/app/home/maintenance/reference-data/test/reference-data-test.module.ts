import {ModuleWithProviders, NgModule} from '@angular/core';
import {WorkOrdersService} from '../../../work-orders/services/work-orders.service';
import {WorkOrdersApiService} from '../../../work-orders/services/work-orders-api.service';
import {WorkOrdersApiServiceMock} from '../../../work-orders/services/work-orders-api.service.mock';
import {WorkOrdersServiceMock} from '../../../work-orders/services/work-orders.service.mock';
import {ReferenceDataModule} from '../reference-data.module';
import {MainNavService} from '../../../main-nav/main-nav.service';
import {MainNavServiceMock} from '../../../main-nav/main-nav.service.mock';
import {UIRouterModule} from '@uirouter/angular';

@NgModule({
  imports: [ReferenceDataModule, UIRouterModule.forRoot()],
  exports: [ReferenceDataModule]
})
export class ReferenceDataTestModule {
  public static forRoot(): ModuleWithProviders<ReferenceDataTestModule> {
    return {
      ngModule: ReferenceDataTestModule,
      providers: [
        {provide: WorkOrdersApiService, useClass: WorkOrdersApiServiceMock},
        {provide: WorkOrdersService, useClass: WorkOrdersServiceMock},
        {provide: MainNavService, useClass: MainNavServiceMock}
      ]
    };
  }

}

