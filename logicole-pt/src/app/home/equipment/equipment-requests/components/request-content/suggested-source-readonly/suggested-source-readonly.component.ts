import {Component} from '@angular/core';
import {RequestService} from '../../../services/request.service';

@Component({
  selector: 'lc-suggested-source-readonly',
  templateUrl: './suggested-source-readonly.component.html'
})
export class SuggestedSourceReadonlyComponent {

  constructor(public requestService: RequestService) {
  }

}
