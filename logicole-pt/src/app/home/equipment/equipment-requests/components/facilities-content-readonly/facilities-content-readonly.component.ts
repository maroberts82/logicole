import {Component, OnInit, Input} from '@angular/core';
import {RequestSection} from '../../constants/request-section';
import {RequestService} from '../../services/request.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-facilities-content-readonly',
  templateUrl: './facilities-content-readonly.component.html'
})
export class FacilitiesContentReadonlyComponent implements OnInit {

  public reviewName: string = ElementConstants.EQUIP_REQUESTS_FACILITIES;

  public facilitiesSectionName = RequestSection.FACILITY_INFORMATION;
  @Input() public isPrintView: boolean = false;

  constructor(public requestService: RequestService) {
  }

  public ngOnInit(): void {
    this.requestService.verifyFacilitiesComplete();
  }

}
