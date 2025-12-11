import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {AccessControlComponent} from './access-control.component';
import {AccessControlRoutingModule} from './access-control-routing.module';
import {SlepPipesModule} from '../pipes/slep-pipes.module';
import {AccessControlApiService} from './services/access-control-api.service';
import {SiteManagementApiService} from '../site-management/services/site-management-api.service';

@NgModule({
  imports: [
    AccessControlRoutingModule,
    CommonComponentsModule.forRoot(),
    CommonModule,
    FormsModule,
    SlepPipesModule
  ],
  declarations: [
    AccessControlComponent
  ],
  exports: [
    AccessControlComponent
  ],
  providers: [
    AccessControlApiService,
    SiteManagementApiService
  ]
})
export class AccessControlModule {
}
