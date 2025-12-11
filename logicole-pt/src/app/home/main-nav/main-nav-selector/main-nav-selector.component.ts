import {Component, Input, OnInit} from '@angular/core';
import {NavigationModel} from '../navigation.model';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {BusinessIntelligenceService} from '../../../services/business-intelligence.service';
import {RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'app-main-nav-selector',
  templateUrl: './main-nav-selector.component.html'
})
export class MainNavSelectorComponent implements OnInit {

  @Input() public navigationModel: NavigationModel;

  constructor(private businessIntelligenceService: BusinessIntelligenceService,
              private stateNavigationService: StateNavigationService,
              private logger: LoggerService) {
  }

  public ngOnInit() {
  }

  public callClickEvent(clickEvent: string) {
    if (clickEvent) {
      this[clickEvent]();
    } else {
      this.logger.error(`unknown clickEvent: ${clickEvent}`);
    }
  }
}
