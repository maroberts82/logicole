import {ModuleWithProviders, NgModule} from '@angular/core';
import {MaintenanceTeamModule} from '../maintenance-team.module';
import {MaintenanceTeamApiService} from '../services/maintenance-team-api.service';
import {MaintenanceTeamApiServiceMock} from '../services/maintenance-team-api.service.mock';

@NgModule({
  imports: [MaintenanceTeamModule],
  exports: [MaintenanceTeamModule]
})
export class MaintenanceTeamTestModule {
  public static forRoot(): ModuleWithProviders<MaintenanceTeamTestModule> {
    return {
      ngModule: MaintenanceTeamTestModule,
      providers: [
        {provide: MaintenanceTeamApiService, useClass: MaintenanceTeamApiServiceMock},
      ]
    };
  }

}

