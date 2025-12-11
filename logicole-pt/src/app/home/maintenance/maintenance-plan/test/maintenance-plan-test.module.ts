import {ModuleWithProviders, NgModule} from '@angular/core';
import {MaintenancePlanModule} from '../maintenance-plan.module';
import {MaintenancePlanApiService} from '../services/maintenance-plan-api.service';
import {MaintenancePlanApiServiceMock} from '../services/maintenance-plan-api.service.mock';
import {UtilService} from '../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {MainNavService} from '../../../main-nav/main-nav.service';
import {MainNavServiceMock} from '../../../main-nav/main-nav.service.mock';

@NgModule({
  imports: [MaintenancePlanModule],
  exports: [MaintenancePlanModule]
})
export class MaintenancePlanTestModule {
  public static forRoot(): ModuleWithProviders<MaintenancePlanTestModule> {
    return {
      ngModule: MaintenancePlanTestModule,
      providers: [
        {provide: MaintenancePlanApiService, useClass: MaintenancePlanApiServiceMock},
        {provide: MainNavService, useClass: MainNavServiceMock},
        UtilService,
        CurrencyPipe
      ]
    };
  }

}

