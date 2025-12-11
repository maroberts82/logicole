import {ModuleWithProviders, NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';

import {OrderFulfillmentSearchPipe} from './order-fulfillment-pipe';
import {DueOutSearchPipe} from './dueout.pipe';
import {PickRequestSearchPipe} from './pick-request.pipe';
import {PickListSearchPipe} from './pick-list.pipe';
import {FulfillmentActivitySearchPipe} from './fulfillment-activity.pipe';
import {SellerSearchPipe} from './seller-search.pipe';
import {DeliverylistFilterPipe} from './deliverylist-filter-pipe';
import {PicklistFilterPipe} from './picklist-filter-pipe';


@NgModule({
  imports: [
    CommonModule
  ],
  declarations: [
    DueOutSearchPipe,
    OrderFulfillmentSearchPipe,
    PickRequestSearchPipe,
    PickListSearchPipe,
    FulfillmentActivitySearchPipe,
    SellerSearchPipe,
    DeliverylistFilterPipe,
    PicklistFilterPipe
      ],
  exports: [
    DueOutSearchPipe,
    OrderFulfillmentSearchPipe,
    PickRequestSearchPipe,
    PickListSearchPipe,
    FulfillmentActivitySearchPipe,
    SellerSearchPipe,
    DeliverylistFilterPipe,
    PicklistFilterPipe
  ],
  providers: [
    DueOutSearchPipe
  ]
})
export class FulfillmentPipesModule {

  public static forRoot(): ModuleWithProviders<FulfillmentPipesModule> {
    return {
      ngModule: FulfillmentPipesModule,
      providers: [
        DueOutSearchPipe,
        OrderFulfillmentSearchPipe,
        PickRequestSearchPipe,
        PickListSearchPipe,
        FulfillmentActivitySearchPipe,
        SellerSearchPipe,
        DeliverylistFilterPipe,
        PicklistFilterPipe
      ],
    };
  }
}




