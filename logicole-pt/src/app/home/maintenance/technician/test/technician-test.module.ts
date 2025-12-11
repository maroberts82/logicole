import {ModuleWithProviders, NgModule} from '@angular/core';
import {TechnicianModule} from '../technician.module';
import {TechnicianApiServiceMock} from '../services/technician-api.service.mock';
import {TechnicianApiService} from '../services/technician-api.service';

@NgModule({
  imports: [TechnicianModule],
  exports: [TechnicianModule]
})
export class TechnicianTestModule {
  public static forRoot(): ModuleWithProviders<TechnicianTestModule> {
    return {
      ngModule: TechnicianTestModule,
      providers: [
        {provide: TechnicianApiService, useClass: TechnicianApiServiceMock},
      ]
    };
  }

}

