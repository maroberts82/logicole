import {Component, OnInit, Input} from '@angular/core';
import {RequestSection} from '../../constants/request-section';
import {RequestService} from '../../services/request.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-technology-content-readonly',
  templateUrl: './technology-content-readonly.component.html'
})
export class TechnologyContentReadonlyComponent implements OnInit {

  public technologyContentName = RequestSection.TECHNOLOGY_INFORMATION;
  public reviewName: string = ElementConstants.EQUIP_REQUESTS_TECHNOLOGY;
  @Input() public isPrintView: boolean = false;

  constructor(public requestService: RequestService) {
  }

  public ngOnInit(): void {
    this.requestService.verifySystemsComplete();
  }

}
