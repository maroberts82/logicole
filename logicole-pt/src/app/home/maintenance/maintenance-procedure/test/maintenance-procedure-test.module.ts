import {ModuleWithProviders, NgModule} from '@angular/core';
import {MaintenanceProcedureModule} from '../maintenance-procedure.module';
import {MaintenanceProcedureApiService} from '../services/maintenance-procedure-api.service';
import {MaintenanceProcedureApiServiceMock} from '../services/maintenance-procedure-api.service.mock';

@NgModule({
  imports: [MaintenanceProcedureModule],
  exports: [MaintenanceProcedureModule]
})
export class MaintenanceProcedureTestModule {
  public static forRoot(): ModuleWithProviders<MaintenanceProcedureModule> {
    return {
      ngModule: MaintenanceProcedureModule,
      providers: [
        {provide: MaintenanceProcedureApiService, useClass: MaintenanceProcedureApiServiceMock},
      ]
    };
  }
}
