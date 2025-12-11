import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CommonComponentsModule } from '@lc-common-components';
import {DetailItemComponent} from './detail-item/detail-item.component';
import {FinancialCommoditiesComponent} from './financial-commodities/financial-commodities.component';
import {FundingSearchItemComponent} from './funding-search-item/funding-search-item.component';
import {SearchFilterFieldsComponent} from './search-filter-fields/search-filter-fields.component';
import {SloaLineDisplayComponent} from './sloa-line-display/sloa-line-display.component';
import {TargetCurrencyInputComponent} from './target-currency-input/target-currency-input.component';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../pipes/pipes.module';
import {FinancePipesModule} from '../pipes/finance-pipes.module';
import {FundingSourcesComponent} from './funding-sources/funding-sources.component';
import {FundingNodesComponent} from './funding-nodes/funding-nodes.component';
import {IconBalanceComponent} from './icon-balance/icon-balance.component';

@NgModule({
  imports: [
    CommonModule,
    CommonComponentsModule,
    FormsModule,
    PipesModule,
    FinancePipesModule

  ],
  declarations: [
    DetailItemComponent,
    FinancialCommoditiesComponent,
    FundingSearchItemComponent,
    SearchFilterFieldsComponent,
    SloaLineDisplayComponent,
    TargetCurrencyInputComponent,
    FundingSourcesComponent,
    FundingNodesComponent,
    IconBalanceComponent
  ],
  exports: [
    DetailItemComponent,
    FinancialCommoditiesComponent,
    FundingSearchItemComponent,
    SearchFilterFieldsComponent,
    SloaLineDisplayComponent,
    TargetCurrencyInputComponent,
    FundingSourcesComponent,
    FundingNodesComponent,
    IconBalanceComponent
  ]
})
export class FinanceCommonComponentsModule { }
