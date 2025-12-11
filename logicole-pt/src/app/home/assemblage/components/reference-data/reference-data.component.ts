import { Component, OnInit } from '@angular/core';
import {SideNavItem} from '../../../../common-components/lc-side-nav/models/side-nav-item';
import {SidePanelService} from '../../../../services/side-panel.service';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {RouteAssemblageConstants} from '../../constants/route-assemblage.constants';

@Component({
  selector: 'lc-reference-data',
  templateUrl: './reference-data.component.html'
})
export class ReferenceDataComponent implements OnInit {
  public navItems: SideNavItem[] = [
    {route: RouteAssemblageConstants.ASSEMBLAGE_CRITICAL_CODE},
    {route: RouteAssemblageConstants.ASSEMBLAGE_DEFERRED_CODE},
    {route: RouteAssemblageConstants.ASSEMBLAGE_EQUIPMENT_REPORTING_CODE},
    {route: RouteAssemblageConstants.ASSEMBLAGE_COMMINGLED_CODE}];

    constructor(public sidePanelService: SidePanelService,
  public stateNavigationService: StateNavigationService) {
}

  public ngOnInit() {
    this.stateNavigationService.navigateToState(this.navItems[0].route);
  }

}
