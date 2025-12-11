import {Component} from '@angular/core';
import {RouteConstants} from '@lc-constants/*';
import {SidePanelService} from '../../../services/side-panel.service';
import {SideNavItem} from '../../../common-components/lc-side-nav/models/side-nav-item';

@Component({
  selector: 'app-permission-management',
  templateUrl: './permission-management.component.html'
})
export class PermissionManagementComponent {

  public navItems: SideNavItem[] = [
    {route: RouteConstants.ACCESS_PERMISSIONS},
    {route: RouteConstants.ACCESS_STATES},
    {route: RouteConstants.ACCESS_ENDPOINTS},
    {route: RouteConstants.ACCESS_ELEMENTS},
    {route: RouteConstants.ACCESS_REPORTS}

  ];

  constructor(public sidePanelService: SidePanelService) {
  }

}
