import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FormsModule, ReactiveFormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {InvRecSearchComponent} from './inv-rec-search.component';
import {PaginationModule} from 'ngx-bootstrap/pagination';
import {TooltipModule} from 'ngx-bootstrap/tooltip';
import {CommonComponentsModule} from '@lc-common-components';
import {InvRecAddComponent} from './inv-rec-add/inv-rec-add.component';
import {InvRecDemandPlanningInfoComponent} from './inv-rec-demand-planning-info/inv-rec-demand-planning-info.component';
import {InvRecAccountabilityComponent} from '../inv-rec-accountability/inv-rec-accountability.component';
import {InvRecLocAccountabilityDetailsComponent} from '../inv-rec-accountability/inv-rec-loc-accountability-details/inv-rec-loc-accountability-details.component';
import {InvRecAccountabilityDetailsComponent} from '../inv-rec-accountability/inv-rec-accountability-details/inv-rec-accountability-details.component';
import {InvRecAccountabilityInfoComponent} from '../inv-rec-accountability/inv-rec-accountability-info/inv-rec-accountability-info.component';
import {InvRecLocAccountabilityInfoComponent} from '../inv-rec-accountability/inv-rec-loc-accountability-info/inv-rec-loc-accountability-info.component';
import {InvRecDetailsComponent} from './inv-rec-details/inv-rec-details.component';
import {InvRecInfoComponent} from './inv-rec-info/inv-rec-info.component';
import {InvRecLocDetailsComponent} from './inv-rec-loc-details/inv-rec-loc-details.component';
import {InvRecLocInfoComponent} from './inv-rec-loc-info/inv-rec-loc-info.component';
import {UIRouterModule} from '@uirouter/angular';
import {MatExpansionModule} from '@angular/material/expansion';
import { InvRecDetailsNotesComponent } from './inv-rec-details-notes/inv-rec-details-notes.component';
import { InvRecDetailsAttachmentsComponent } from './inv-rec-details-attachments/inv-rec-details-attachments.component';

@NgModule({
    imports: [
        CommonModule,
        FormsModule,
        ReactiveFormsModule,
        CommonComponentsModule,
        PaginationModule.forRoot(),
        PipesModule,
        TooltipModule.forRoot(),
        UIRouterModule,
        MatExpansionModule
    ],

  declarations: [
    InvRecSearchComponent,
    InvRecAddComponent,
    InvRecDemandPlanningInfoComponent,
    InvRecDetailsComponent,
    InvRecInfoComponent,
    InvRecLocDetailsComponent,
    InvRecLocAccountabilityDetailsComponent,
    InvRecAccountabilityComponent,
    InvRecAccountabilityDetailsComponent,
    InvRecLocAccountabilityDetailsComponent,
    InvRecAccountabilityInfoComponent,
    InvRecLocAccountabilityInfoComponent,
    InvRecLocInfoComponent,
    InvRecDetailsNotesComponent,
    InvRecDetailsAttachmentsComponent
  ],
  exports: [
    InvRecSearchComponent,
    InvRecAddComponent,
    InvRecDemandPlanningInfoComponent,
    InvRecDetailsComponent,
    InvRecInfoComponent,
    InvRecAccountabilityInfoComponent,
    InvRecLocAccountabilityInfoComponent,
    InvRecLocDetailsComponent,
    InvRecLocAccountabilityDetailsComponent,
    InvRecLocInfoComponent,
  ]
})
export class InvRecSearchModule {
}
