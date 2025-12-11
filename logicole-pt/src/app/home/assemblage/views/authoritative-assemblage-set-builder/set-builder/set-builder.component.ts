import {Component, OnInit} from '@angular/core';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {RouteAssemblageConstants} from '../../../constants/route-assemblage.constants';
import {SideNavItem} from '../../../../../common-components/lc-side-nav/models/side-nav-item';
import {ElementAssemblageConstants} from '../../../constants/element-assemblage.constants';
import {PermissionService} from '../../../../../services/permission.service';

@Component({
  selector: 'lc-set-builder',
  templateUrl: './set-builder.component.html'
})
export class SetBuilderComponent implements OnInit {
  public navItems: SideNavItem[] = [
    {route: RouteAssemblageConstants.VIEW_STAGING_RECORDS}
  ];
  public navItemsMove: SideNavItem[] = [
    {route: RouteAssemblageConstants.VIEW_STAGING_RECORDS},
    {route: RouteAssemblageConstants.MOVE_RECORDS_TO_PRODUCTION}
  ];
  public hasMovePermission: boolean = false;

  constructor(public sidePanelService: SidePanelService,
              public permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.hasMovePermission = this.permissionService.checkElements(ElementAssemblageConstants.AUTHORITATIVE_ASSEMBLAGE_STAGING_CREATE);
  }
}
