import {ModuleWithProviders, NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {CatalogItemSearchPipe} from './catalog-item-search.pipe';
import {BuyerAccountSearchPipe} from './buyer-account-search.pipe';
import {BuyerSearchPipe} from './buyer-seach.pipe';
import {CartSearchPipe} from './cart-search.pipe';


@NgModule({
  imports: [
    CommonModule,
  ],
  declarations: [
    CatalogItemSearchPipe,
    BuyerAccountSearchPipe,
    BuyerSearchPipe,
    CartSearchPipe
  ],
  exports: [
    CatalogItemSearchPipe,
    BuyerAccountSearchPipe,
    BuyerSearchPipe,
    CartSearchPipe
  ],
  providers: [
    CatalogItemSearchPipe
  ]
})
export class OrderPipesModule {

  public static forRoot(): ModuleWithProviders<OrderPipesModule> {
    return {
      ngModule: OrderPipesModule,
      providers: [
        CatalogItemSearchPipe,
        BuyerAccountSearchPipe,
        BuyerSearchPipe,
        CartSearchPipe
      ],
    };
  }

}
