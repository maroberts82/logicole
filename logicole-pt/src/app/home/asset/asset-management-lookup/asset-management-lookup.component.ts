import {Component, OnInit} from '@angular/core';
import {SidePanelService} from '../../../services/side-panel.service';
import {SideNavItem} from '../../../common-components/lc-side-nav/models/side-nav-item';
import {RouteConstants} from '@lc-constants/*';
import {PermissionService} from '../../../services/permission.service';

@Component({
  selector: 'lc-asset-management-lookup',
  templateUrl: './asset-management-lookup.component.html'
})
export class AssetManagementLookupComponent implements OnInit {

  public allowedNavItemsEquipment: SideNavItem[] = [];
  private navItemsEquipment: SideNavItem[] = [
    {route: RouteConstants.ASSET_LOOKUP_AUTH_SEC},
    {route: RouteConstants.ASSET_LOOKUP_SEC},
    {route: RouteConstants.ASSET_LOOKUP_1691},
    {route: RouteConstants.ASSET_LOOKUP_MEC}
  ];

  public allowedNavItemsMaintenanceProcedure: SideNavItem[] = [];
  private navItemsMaintenanceProcedure: SideNavItem[] = [
    {route: RouteConstants.ASSET_LOOKUP_REGULATORY_COMPLIANCE_ACTION},
    {route: RouteConstants.ASSET_LOOKUP_REGULATORY_COMPLIANCE_CODE}
  ];

  public allowedNavItemsOthers: SideNavItem[] = [];
  private navItemsOthers: SideNavItem[] = [
    {route: RouteConstants.ASSET_LOOKUP_ASSEMBLY_CATEGORY},
    {route: RouteConstants.ASSET_LOOKUP_FACILITY_SYSTEM},
    {route: RouteConstants.ASSET_LOOKUP_FACILITY_SUB_SYSTEM},
    {route: RouteConstants.ASSET_LOOKUP_FREQUENCY},
    {route: RouteConstants.ASSET_LOOKUP_SKILL}
  ];

  constructor(public sidePanelService: SidePanelService,
              private permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.buildNavItems();
  }

  private buildNavItems() {
    this.navItemsEquipment.forEach(navItem => {
      if (this.permissionService.checkStates(navItem.route.name)) {
        this.allowedNavItemsEquipment.push(navItem);
      }
    });

    this.navItemsMaintenanceProcedure.forEach(navItem => {
      if (this.permissionService.checkStates(navItem.route.name)) {
        this.allowedNavItemsMaintenanceProcedure.push(navItem);
      }
    });

    this.navItemsOthers.forEach(navItem => {
      if (this.permissionService.checkStates(navItem.route.name)) {
        this.allowedNavItemsOthers.push(navItem);
      }
    });
  }
}
