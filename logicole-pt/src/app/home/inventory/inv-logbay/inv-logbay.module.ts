import {NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {InvLogbayAvailableItemExcessInfoComponent} from './inv-logbay-available-item-excess-info/inv-logbay-available-item-excess-info.component';
import {InvLogbayItemDetailsComponent} from './inv-logbay-item-details/inv-logbay-item-details.component';
import {InvLogbayManagerComponent} from './inv-logbay-manager/inv-logbay-manager.component';
import {InvLogbayManagementFilterPipe} from './pipes/inv-logbay-management-filter.pipe';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {InvLogbaySearchComponent} from './inv-logbay-search/inv-logbay-search.component';
import {InvLogbaySearchResultsFilterPipe} from './pipes/inv-logbay-search-results-filter.pipe';
import {UIRouterModule} from '@uirouter/angular';

@NgModule({
  imports: [
    CommonModule,
    CommonComponentsModule,
    PipesModule,
    FormsModule,
    UIRouterModule
  ],
  declarations: [
    InvLogbayAvailableItemExcessInfoComponent,
    InvLogbayItemDetailsComponent,
    InvLogbayManagerComponent,
    InvLogbaySearchComponent,
    InvLogbayManagementFilterPipe,
    InvLogbaySearchResultsFilterPipe

  ],
  exports: [
    InvLogbayAvailableItemExcessInfoComponent,
    InvLogbayItemDetailsComponent,
    InvLogbayManagerComponent,
    InvLogbaySearchComponent,
    InvLogbayManagementFilterPipe,
    InvLogbaySearchResultsFilterPipe,
  ]
})
export class InvLogbayModule {
}
