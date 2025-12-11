import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {InvReturnComponent} from './inv-return.component';
import {CommonComponentsModule} from '@lc-common-components';
import {InvReturnActionTypeDetailsComponent} from './inv-return-action-type-details/inv-return-action-type-details.component';
import {InvReturnActionTypeInfoComponent} from './inv-return-action-type-info/inv-return-action-type-info.component';
import {InvReturnCompleteComponent} from './inv-return-complete/inv-return-complete.component';
import {InvReturnFinalReviewComponent} from './inv-return-final-review/inv-return-final-review.component';
import {InvReturnHistoryComponent} from './inv-return-history/inv-return-history.component';
import {InvReturnInfoComponent} from './inv-return-info/inv-return-info.component';
import {InvReturnItemInfoComponent} from './inv-return-item-info/inv-return-item-info.component';
import {InvReturnPickupDetailsComponent} from './inv-return-pickup-details/inv-return-pickup-details.component';
import {InvReturnPickupInfoComponent} from './inv-return-pickup-info/inv-return-pickup-info.component';
import {FormsModule} from '@angular/forms';
import {UIRouterModule} from '@uirouter/angular';

@NgModule({
  imports: [
    CommonModule,
    FormsModule,
    CommonComponentsModule.forRoot(),
    UIRouterModule
  ],
  declarations: [
    InvReturnComponent,
    InvReturnActionTypeDetailsComponent,
    InvReturnActionTypeInfoComponent,
    InvReturnCompleteComponent,
    InvReturnFinalReviewComponent,
    InvReturnHistoryComponent,
    InvReturnInfoComponent,
    InvReturnItemInfoComponent,
    InvReturnPickupDetailsComponent,
    InvReturnPickupInfoComponent
  ],
  exports: [
    InvReturnComponent,
    InvReturnActionTypeDetailsComponent,
    InvReturnActionTypeInfoComponent,
    InvReturnFinalReviewComponent,
    InvReturnCompleteComponent,
    InvReturnHistoryComponent,
    InvReturnInfoComponent,
    InvReturnItemInfoComponent,
    InvReturnPickupDetailsComponent,
    InvReturnPickupInfoComponent

  ]
})

export class InvReturnModule {
}

