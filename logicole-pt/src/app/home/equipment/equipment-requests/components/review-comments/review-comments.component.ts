import {Component, Input} from '@angular/core';
import {Review} from '../../models/review.model';
import {RequestService} from '../../services/request.service';
import {LoginService} from '@lc-services/*';

@Component({
  selector: 'lc-review-comments',
  templateUrl: './review-comments.component.html'
})
export class ReviewCommentsComponent {

  @Input()
  public reviewId: string;
  @Input()
  public review: Review;

  public collapsed = true;

  constructor(public requestService: RequestService,
              public loginService: LoginService) {
  }

}
