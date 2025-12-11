import { Component, OnInit } from '@angular/core';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {SideNavItem} from '../../../../../common-components/lc-side-nav/models/side-nav-item';
import {RouteConstants} from '@lc-constants/*';
import {StateNavigationService} from '../../../../../services/state-navigation.service';

@Component({
  selector: 'lc-communications-translations',
  templateUrl: './communications-translations.component.html',
  styles: []
})
export class CommunicationsTranslationsComponent implements OnInit {

  public navItems: SideNavItem[] = [
    {route: RouteConstants.INBOUND_TRANSLATION},
    {route: RouteConstants.OUTBOUND_TRANSLATION}
  ];

  constructor(public sidePanelService: SidePanelService, private stateNavigationService: StateNavigationService) { }

  public ngOnInit() {
    this.stateNavigationService.navigateToState(this.navItems[0].route);

  }

}
