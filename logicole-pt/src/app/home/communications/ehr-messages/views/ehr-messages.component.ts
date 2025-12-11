import {Component} from '@angular/core';
import {SidePanelService} from '../../../../services/side-panel.service';
import {SideNavItem} from '../../../../common-components/lc-side-nav/models/side-nav-item';
import {ElementConstants, RouteConstants, RouteInfo} from '@lc-constants/*';

@Component({
  selector: 'lc-messages',
  templateUrl: './ehr-messages.component.html'
})
export class EhrMessagesComponent {
  public navItems: SideNavItem[] = [
    {route: RouteConstants.EHR_INCOMING_TRAFFIC_VIEW},
    {route: RouteConstants.EHR_OUTGOING_TRAFFIC_VIEW},
    {route: RouteConstants.EHR_OUTGOING_STATUS_MESSAGE_VIEW},
    {route: RouteConstants.EHR_OUTGOING_ORDER_VIEW},
    {route: RouteConstants.EHR_REQUEST_QUEUE_VIEW},
    {route: RouteConstants.EHR_TASK_HISTORY_VIEW}
  ];
  public ehrViewElement = ElementConstants.COMMUNICATIONS_EHR_VIEW;

  constructor(public sidePanelService: SidePanelService) { }
}
