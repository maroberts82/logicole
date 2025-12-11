import {Component} from '@angular/core';
import {RequestService} from '../../../services/request.service';

@Component({
  selector: 'lc-comp-acc-sup-readonly',
  templateUrl: './comp-acc-sup-readonly.component.html'
})
export class CompAccSupReadonlyComponent {

  constructor(public requestService: RequestService) {
  }

}
