import {Component, OnInit} from '@angular/core';
import {SideNavItem} from '../../../common-components/lc-side-nav/models/side-nav-item';
import {ElementConstants, RouteConstants} from '@lc-constants/*';
import {SidePanelService} from '../../../services/side-panel.service';

@Component({
  selector: 'maximo-management',
  templateUrl: './maximo-management.component.html',
  styleUrls: []
})
export class MaximoManagementComponent implements OnInit {

  public navItems: SideNavItem[] = [
    {route: RouteConstants.MAXIMO_WORK_ORDER}
  ];
  public woElement: string = ElementConstants.MAXIMO_WORK_ORDER;

  constructor(public sidePanelService: SidePanelService) {
  }

  public ngOnInit() {
  }

}
