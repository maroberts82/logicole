import {ModuleWithProviders, NgModule} from '@angular/core';
import {MaintenanceActivityModule} from '../maintenance-activity.module';
import {MaintenanceActivityApiService} from '../services/maintenance-activity-api.service';
import {MaintenanceActivityApiServiceMock} from '../services/maintenance-activity-api.service.mock';
import {UtilService} from '../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {MainNavService} from '../../../main-nav/main-nav.service';
import {MainNavServiceMock} from '../../../main-nav/main-nav.service.mock';

@NgModule({
  imports: [MaintenanceActivityModule],
  exports: [MaintenanceActivityModule]
})
export class MaintenanceActivityTestModule {
  public static forRoot(): ModuleWithProviders<MaintenanceActivityTestModule> {
    return {
      ngModule: MaintenanceActivityTestModule,
      providers: [
        {provide: MaintenanceActivityApiService, useClass: MaintenanceActivityApiServiceMock},
        {provide: MainNavService, useClass: MainNavServiceMock},
        UtilService,
        CurrencyPipe
      ]
    };
  }

}

