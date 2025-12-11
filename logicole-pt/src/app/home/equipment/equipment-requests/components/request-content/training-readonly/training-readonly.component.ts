import {Component} from '@angular/core';
import {RequestService} from '../../../services/request.service';

@Component({
  selector: 'lc-training-readonly',
  templateUrl: './training-readonly.component.html'
})
export class TrainingReadonlyComponent {

  constructor(public requestService: RequestService) {
  }

}
