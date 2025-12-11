import { Component, OnInit } from '@angular/core';
import {SideNavItem} from '../../../common-components/lc-side-nav/models/side-nav-item';
import {RouteConstants} from '@lc-constants/*';
import {SidePanelService} from '../../../services/side-panel.service';
import {StateNavigationService} from '../../../services/state-navigation.service';

@Component({
  selector: 'lc-ref-data-search',
  templateUrl: './ref-data-search.component.html'
})
export class RefDataSearchComponent implements OnInit {
  public navItems: SideNavItem[] = [
    {route: RouteConstants.FINANCE_REF_DATA_ACCOUNTING_CLASSIFICATION},
    {route: RouteConstants.FINANCE_REF_DATA_BILLED_SERVICE_CODE},
    {route: RouteConstants.FINANCE_REF_DATA_BUDGET_LINE_ITEM},
    {route: RouteConstants.FINANCE_REF_DATA_COMMODITY_CODE},
    {route: RouteConstants.FINANCE_REF_DATA_COST_CENTER},
    {route: RouteConstants.FINANCE_REF_DATA_FINANCIAL_SYSTEM},
    {route: RouteConstants.FINANCE_REF_DATA_FOREIGN_CURRENCY},
    {route: RouteConstants.FINANCE_REF_DATA_FUND_CODE},
    {route: RouteConstants.FINANCE_REF_DATA_FUND_IDENTIFICATION},
    {route: RouteConstants.FINANCE_REF_DATA_FUND_USAGE_TYPE},
    {route: RouteConstants.FINANCE_REF_DATA_LINE_OF_ACCOUNTING_TEMPLATE},
    {route: RouteConstants.FINANCE_REF_DATA_MAIN_ACCOUNT_CODE},
    {route: RouteConstants.FINANCE_REF_DATA_MAIN_ACCOUNT_TYPE},
    {route: RouteConstants.FINANCE_REF_DATA_MAIN_ACCOUNT_TEMPLATE},
    {route: RouteConstants.FINANCE_REF_DATA_SALES_CODE_TYPE},
    {route: RouteConstants.FINANCE_REF_DATA_SUB_ALLOCATION_HOLDER},
    {route: RouteConstants.FINANCE_REF_DATA_SUB_CLASS},
    {route: RouteConstants.FINANCE_REF_DATA_TREASURY_DEPARTMENT}
  ];

  constructor(public sidePanelService: SidePanelService, private stateNavigationService: StateNavigationService) { }

  public ngOnInit() {
    this.stateNavigationService.navigateToState(this.navItems[0].route);
  }
}
