import {UIRouterModule} from '@uirouter/angular';
import {CommonComponentsModule} from '@lc-common-components';
import {CommonModule} from '@angular/common';
import {PipesModule} from '../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {NgModule} from '@angular/core';
import {DirectivesModule} from '../../../directives/directives.module';
import {MaximoExternalApiService} from './services/maximo-external-api.service';
import {MaximoWorkOrderComponent} from './maximo-work-order/maximo-work-order.component';
import {MaximoManagementComponent} from './maximo-management.component';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    CommonComponentsModule.forRoot(),
    UIRouterModule.forChild(),
    PipesModule.forRoot(),
    DirectivesModule
  ],
  declarations: [
    MaximoManagementComponent,
    MaximoWorkOrderComponent,
  ],
  providers: [
    MaximoExternalApiService,
  ]
})
export class MaximoManagementModule {
}
