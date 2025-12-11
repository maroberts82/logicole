import {ModuleWithProviders, NgModule} from '@angular/core';
import {CommonComponentsModule} from '@lc-common-components';

@NgModule({
  imports: [CommonComponentsModule],
  exports: [CommonComponentsModule]
})
export class CommonComponentsTestModule {
  public static forRoot(): ModuleWithProviders<CommonComponentsTestModule> {
    return {
      ngModule: CommonComponentsTestModule,
      providers: []
    };
  }

}

