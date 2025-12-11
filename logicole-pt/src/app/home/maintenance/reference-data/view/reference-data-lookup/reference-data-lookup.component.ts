import {Component, OnInit} from '@angular/core';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {SideNavItem} from '../../../../../common-components/lc-side-nav/models/side-nav-item';
import {RouteConstants, RouteInfo} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {StateNavigationService} from '../../../../../services/state-navigation.service';

class ReferenceSideItemNav extends SideNavItem {
  public area: string;
}

@Component({
  selector: 'lc-reference-data-lookup',
  templateUrl: './reference-data-lookup.component.html'
})
export class ReferenceDataLookupComponent implements OnInit {
  public static readonly WORK_ORDER = 'Work Order';
  public static readonly EXPENSE_CENTER = 'Expense Center';
  public static readonly MAINTENANCE_PROCEDURE = 'Maintenance Procedure';
  public static readonly PERSONNEL = 'Personnel';

  public readonly navItems: ReferenceSideItemNav[] = [
    {area: ReferenceDataLookupComponent.WORK_ORDER, route: RouteConstants.WORK_ORDER_LOOKUP_CLASSIFICATION_TYPE},
    {area: ReferenceDataLookupComponent.WORK_ORDER, route: RouteConstants.WORK_ORDER_LOOKUP_PRIORITY_GROUP},
    {area: ReferenceDataLookupComponent.WORK_ORDER, route: RouteConstants.WORK_ORDER_LOOKUP_WORK_ORDER_TYPE},
    {area: ReferenceDataLookupComponent.WORK_ORDER, route: RouteConstants.WORK_ORDER_LOOKUP_SHOPS},
    {area: ReferenceDataLookupComponent.EXPENSE_CENTER, route: RouteConstants.WORK_ORDER_LOOKUP_CMMS_EXPENSE_CENTER},
    {
      area: ReferenceDataLookupComponent.MAINTENANCE_PROCEDURE,
      route: RouteConstants.MAINTENANCE_PROCEDURE_GENERIC_PARTS
    },
    {
      area: ReferenceDataLookupComponent.MAINTENANCE_PROCEDURE,
      route: RouteConstants.MAINTENANCE_PROCEDURE_TEST_EQUIPMENT_SPECIAL_TOOLS
    },
    {
      area: ReferenceDataLookupComponent.MAINTENANCE_PROCEDURE,
      route: RouteConstants.MAINTENANCE_PROCEDURE_MISCELLANEOUS_SUPPLIES
    },
    {
      area: ReferenceDataLookupComponent.MAINTENANCE_PROCEDURE,
      route: RouteConstants.MAINTENANCE_PROCEDURE_SPECIAL_CHARACTERS
    },
    {
      area: ReferenceDataLookupComponent.PERSONNEL,
      route: RouteConstants.MAINTENANCE_MASTER_TRAINING
    }
  ];

  public workOrderNavItems: SideNavItem[] = [];
  public navItemsCMMSExpenseCenter: SideNavItem[] = [];
  public maintenanceProcedureNavItems: SideNavItem[] = [];
  public personnelNavItems: SideNavItem[] = [];
  private defaultRoute: RouteInfo;

  constructor(public sidePanelService: SidePanelService,
              private permissionService: PermissionService,
              private stateNavigationService: StateNavigationService) {
  }

  public ngOnInit(): void {
    this.addSideNavigationItems();
    this.navigateToDefaultRoute();
  }

  private addSideNavigationItems(): void {
    this.navItems.filter(navItem => this.isAllowedAccess(navItem))
      .forEach(navItem => this.addNavItemToArea(navItem));
  }

  private isAllowedAccess(navItem: ReferenceSideItemNav): boolean {
    return this.permissionService.checkStates(navItem.route.name);
  }

  private addNavItemToArea(navItem: ReferenceSideItemNav): void {
    this.defaultRoute = !this.defaultRoute ? navItem.route : this.defaultRoute;

    switch (navItem.area) {
      case ReferenceDataLookupComponent.WORK_ORDER:
        this.workOrderNavItems.push(navItem);
        break;
      case ReferenceDataLookupComponent.EXPENSE_CENTER:
        this.navItemsCMMSExpenseCenter.push(navItem);
        break;
      case ReferenceDataLookupComponent.MAINTENANCE_PROCEDURE:
        this.maintenanceProcedureNavItems.push(navItem);
        break;
      case ReferenceDataLookupComponent.PERSONNEL:
        this.personnelNavItems.push(navItem);
        break;
      default:
      // do nothing
    }
  }

  private navigateToDefaultRoute(): void {
    if (this.defaultRoute) {
      this.stateNavigationService.navigateToStateWithOptions(this.defaultRoute, {location: 'replace'});
    }
  }
}
