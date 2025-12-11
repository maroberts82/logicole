import {ModuleWithProviders, NgModule} from '@angular/core';
import {NewCatalogItemOfferSearchPipe} from './new-catalog-item-offer-search.pipe';
import {CatalogItemOfferSearchPipe} from './catalog-item-offer-search.pipe';
import {CommonModule} from '@angular/common';

@NgModule({
  imports: [
    CommonModule,
  ],
  declarations: [
    CatalogItemOfferSearchPipe,
    NewCatalogItemOfferSearchPipe
  ],
  exports: [
    CatalogItemOfferSearchPipe,
    NewCatalogItemOfferSearchPipe
  ],
  providers: [
  ]
})
export class CatalogItemPipesModule {
  public static forRoot(): ModuleWithProviders<CatalogItemPipesModule> {
    return {
      ngModule: CatalogItemPipesModule,
      providers: [
        CatalogItemOfferSearchPipe,
        NewCatalogItemOfferSearchPipe
      ],
    };
  }
}
