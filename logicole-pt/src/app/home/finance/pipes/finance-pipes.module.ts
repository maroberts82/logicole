import {ModuleWithProviders, NgModule} from '@angular/core';
import {CommonModule} from '@angular/common';
import {FundingNodeSearchPipe} from './funding-node-search.pipe';
import {FundingSourceSearchPipe} from './funding-source-search.pipe';
import {MainAccountCodeFilterPipe} from './main-account-code-filter.pipe';
import {MainAccountTypeFilterPipe} from './main-account-type-filter.pipe';
import {FundCodeFilterPipe} from './fund-code-filter.pipe';
import {SubAllocationHolderFilterPipe} from './sub-allocation-holder-filter.pipe';
import {DurationFilterPipe} from './duration-filter.pipe';
import {FiscalYearFilterPipe} from './fiscal-year-filter.pipe';
import {CategoryFilterPipe} from './category-filter.pipe';
import {FundingCategorySearchPipe} from './funding-category-search.pipe';
import {FundingNodeUsageExcludeFilterPipe} from './funding-node-usage-exclude-filter.pipe';
import {FundingNodeUsageIncludeFilterPipe} from './funding-node-usage-include-filter.pipe';
import {MemorandumReasonFilterPipe} from './memorandum-reason-filter.pipe';

@NgModule({
  imports: [
    CommonModule
  ],
  declarations: [
    FundingNodeSearchPipe,
    FundingSourceSearchPipe,
    MainAccountCodeFilterPipe,
    MainAccountTypeFilterPipe,
    DurationFilterPipe,
    FiscalYearFilterPipe,
    FundCodeFilterPipe,
    SubAllocationHolderFilterPipe,
    CategoryFilterPipe,
    FundingCategorySearchPipe,
    FundingNodeUsageExcludeFilterPipe,
    FundingNodeUsageIncludeFilterPipe,
    MemorandumReasonFilterPipe
  ],
  exports: [
    FundingNodeSearchPipe,
    FundingSourceSearchPipe,
    MainAccountCodeFilterPipe,
    MainAccountTypeFilterPipe,
    DurationFilterPipe,
    FiscalYearFilterPipe,
    FundCodeFilterPipe,
    SubAllocationHolderFilterPipe,
    CategoryFilterPipe,
    FundingCategorySearchPipe,
    FundingNodeUsageExcludeFilterPipe,
    FundingNodeUsageIncludeFilterPipe,
    MemorandumReasonFilterPipe
  ]
})
export class FinancePipesModule {
  public static forRoot(): ModuleWithProviders<FinancePipesModule> {
    return {
      ngModule: FinancePipesModule,
      providers: [
        FundingNodeSearchPipe,
        FundingSourceSearchPipe
      ],
    };
  }
}
