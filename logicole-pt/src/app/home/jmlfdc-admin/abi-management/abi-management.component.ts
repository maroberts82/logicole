import {Component} from '@angular/core';
import {SidePanelService} from '../../../services/side-panel.service';
import {RouteConstants} from '../../../constants';
import {SideNavItem} from '../../../common-components/lc-side-nav/models/side-nav-item';

@Component({
  selector: 'app-abi-management',
  templateUrl: './abi-management.component.html'
})
export class AbiManagementComponent {
  public navItems: SideNavItem[] = [
    {route: RouteConstants.ABI_STAGING_VIEW_DELTA_RECORDS},
    {
      text: 'Manage ABi Staging',
      seleniumId: 'ManageABiStaging',
      items: [
        {route: RouteConstants.ABI_VIEW_STAGING_RECORDS},
        {route: RouteConstants.ABI_STAGING_MERGE_BY_MMC},
        {route: RouteConstants.ABI_STAGING_MANAGE_MERGED_RECORDS},
        {
          text: 'Utilities',
          seleniumId: 'Utilities',
          collapsed: true,
          items: [
            {route: RouteConstants.ABI_STAGING_MANAGE_STAGING_REQUESTS_UTILITY},
            {route: RouteConstants.ABI_STAGING_MANAGE_DOWNLOADS_UTILITY},
            {route: RouteConstants.ABI_STAGING_MANAGE_UPLOADS_UTILITY},
            {route: RouteConstants.ABI_STAGING_MANAGE_DATA_COLLECTIONS_UTILITY},
            {route: RouteConstants.ABI_STAGING_SEARCH_REPLACE_UTILITY}
          ]
        }
      ]
    },
    {route: RouteConstants.ABI_STAGING_MOVE_TO_PRODUCTION},
    {route: RouteConstants.ABI_STAGING_MANAGE_SITE_RECORD_LINKAGE},
    {route: RouteConstants.ABI_STAGING_MANAGE_CONFIGURATION}
  ];

  constructor(public sidePanelService: SidePanelService) {
  }

}
