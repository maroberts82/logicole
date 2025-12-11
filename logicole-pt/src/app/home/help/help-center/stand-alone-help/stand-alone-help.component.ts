import {Component} from '@angular/core';
import {HelpCenterService} from '../help-center.service';

@Component({
  selector: 'lc-stand-alone-help',
  templateUrl: './stand-alone-help.component.html',
})
export class StandAloneHelpComponent {

  constructor(private helpCenterService: HelpCenterService) {
    if (!this.helpCenterService.standAlone) {
      this.helpCenterService.makeStandAlone();
    }
  }
}
