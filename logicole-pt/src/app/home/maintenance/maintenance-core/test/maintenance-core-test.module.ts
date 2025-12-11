import {ModuleWithProviders, NgModule} from '@angular/core';
import {UIRouterModule} from '@uirouter/angular';
import {MaintenanceCoreModule} from "../maintenance-core.module";

@NgModule({
  imports: [MaintenanceCoreModule, UIRouterModule.forRoot()],
  exports: [MaintenanceCoreModule]
})
export class MaintenanceCoreTestModule {
  public static forRoot(): ModuleWithProviders<MaintenanceCoreTestModule> {
    return {
      ngModule: MaintenanceCoreTestModule
    };
  }

}

