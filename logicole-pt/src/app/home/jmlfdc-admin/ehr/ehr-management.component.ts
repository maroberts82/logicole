import {Component, OnInit} from '@angular/core';
import {SideNavItem} from '../../../common-components/lc-side-nav/models/side-nav-item';
import {RouteConstants} from '@lc-constants/*';
import {SidePanelService} from '../../../services/side-panel.service';

@Component({
  selector: 'lc-ehr-management',
  templateUrl: './ehr-management.component.html',
  styleUrls: []
})
export class EhrManagementComponent implements OnInit {

  public navItems: SideNavItem[] = [
    {route: RouteConstants.EHR_SITE_CUSTOMER_MANAGEMENT},
    {route: RouteConstants.EHR_MANAGE_CLIENT_URLS},
    {route: RouteConstants.EHR_EQUIPMENT_SYNC},
    {
      text: 'Item Synchronization',
      collapsed: false,
      seleniumId: 'ItemSynchronization',
      items: [
        {route: RouteConstants.EHR_ITEM_SYNC_ITEM_SEARCH},
        {route: RouteConstants.EHR_ITEM_SYNC_ABI_SEARCH}
      ]
    },
    {route: RouteConstants.EHR_TESTING}
  ];

  constructor(public sidePanelService: SidePanelService) {
  }

  public ngOnInit() {
  }

}
