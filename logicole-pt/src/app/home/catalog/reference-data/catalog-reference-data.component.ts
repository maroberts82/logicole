import {Component, OnInit} from '@angular/core';
import {SideNavItem} from '../../../common-components/lc-side-nav/models/side-nav-item';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {SidePanelService} from '../../../services/side-panel.service';
import {StateNavigationService} from '../../../services/state-navigation.service';

@Component({
  selector: 'lc-catalog-reference-data',
  templateUrl: './catalog-reference-data.component.html'
})
export class CatalogReferenceDataComponent implements OnInit {

  public catalogReferenceElement: string = ElementConstants.CATALOG_REFERENCE_DATA_VIEW;

  public navItems: SideNavItem[] = [
    {route: RouteConstants.CATALOG_ATTRIBUTE_CASING},
    {route: RouteConstants.CATALOG_BUSINESS_NAME},
    {route: RouteConstants.CATALOG_CRITICAL_ITEM_CATEGORY},
    {route: RouteConstants.CATALOG_ENTERPRISE_PRODUCT_IDENTIFIER_TYPE},
    {route: RouteConstants.CATALOG_HCPCS_IMPLANT},
    {route: RouteConstants.CATALOG_MANUFACTURER_PREFIX},
    {route: RouteConstants.CATALOG_NET_CONTENT},
    {route: RouteConstants.CATALOG_PACKAGING_UNIT},
    {route: RouteConstants.CATALOG_PRODUCT_NOUN},
    {route: RouteConstants.CATALOG_PRODUCT_TYPE},
    {route: RouteConstants.CATALOG_UNSPSC_CRITICAL_ITEM_CATEGORY_MAP},
    {route: RouteConstants.CATALOG_GENERIC_ID_UNSPSC_MAP},
  ];

  constructor(public sidePanelService: SidePanelService,
              public stateNavigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.stateNavigationService.navigateToState(this.navItems[0].route);
  }
}
