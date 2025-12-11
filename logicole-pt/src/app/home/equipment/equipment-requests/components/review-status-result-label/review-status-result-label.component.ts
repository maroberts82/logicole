import {Component, Input} from '@angular/core';
import {RequestService} from '../../services/request.service';

@Component({
  selector: 'lc-review-status-result-label',
  templateUrl: './review-status-result-label.component.html',
  styleUrls: ['./review-status-result-label.component.scss']
})
export class ReviewStatusResultLabelComponent {

  @Input() public reviewName: string;

  constructor(public requestService: RequestService) {
  }

}
