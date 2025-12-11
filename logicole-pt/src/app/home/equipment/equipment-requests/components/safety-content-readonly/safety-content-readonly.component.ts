import {Component, OnInit, Input} from '@angular/core';
import {RequestSection} from '../../constants/request-section';
import {RequestService} from '../../services/request.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-safety-content-readonly',
  templateUrl: './safety-content-readonly.component.html'
})
export class SafetyContentReadonlyComponent implements OnInit {

  public safetyContentName = RequestSection.SAFETY_INFORMATION;
  public reviewName: string = ElementConstants.EQUIP_REQUESTS_SAFETY;
  @Input() public isPrintView: boolean = false;

  constructor(public requestService: RequestService) {
  }

  public ngOnInit(): void {
    this.requestService.verifySafetyComplete(null);
  }

}
