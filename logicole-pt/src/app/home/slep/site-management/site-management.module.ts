import {NgModule} from '@angular/core';
import {CommonModule, DatePipe} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {SiteManagementRouterModule} from './site-management-router.module';
import {SlepSiteManagementComponent} from './site-management.component';
import {AddSiteComponent} from './add-site/add-site.component';
import {EditSiteComponent} from './edit-site/edit-site.component';
import {SiteManagementApiService} from './services/site-management-api.service';
import {SiteManagementStateService} from './services/site-management-state.service';
import {PipesModule} from '../../../pipes/pipes.module';

@NgModule({
    imports: [
        CommonComponentsModule.forRoot(),
        CommonModule,
        FormsModule,
        SiteManagementRouterModule,
        PipesModule
    ],
  declarations: [
    AddSiteComponent,
    EditSiteComponent,
    SlepSiteManagementComponent
  ],
  exports: [
    AddSiteComponent,
    EditSiteComponent,
    SlepSiteManagementComponent
  ],
  providers: [
    DatePipe,
    SiteManagementApiService,
    SiteManagementStateService
  ]
})
export class SiteManagementModule {
}
