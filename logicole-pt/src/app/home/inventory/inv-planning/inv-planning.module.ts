import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {InvPlanningComponent} from './inv-planning.component';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../pipes/pipes.module';
import {InvPlanningDetailsComponent} from './inv-planning-details/inv-planning-details.component';
import {UIRouterModule} from '@uirouter/angular';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    PipesModule,
    CommonComponentsModule,
    UIRouterModule
  ],
  declarations: [
    InvPlanningComponent,
    InvPlanningDetailsComponent
  ],
  exports: [
    InvPlanningComponent,
    InvPlanningDetailsComponent,
  ]
})
export class InvPlanningModule {
}
