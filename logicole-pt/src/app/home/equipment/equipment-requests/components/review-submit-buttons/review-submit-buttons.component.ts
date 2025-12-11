import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {PermissionService} from '../../../../../services/permission.service';
import {RequestService} from '../../services/request.service';
import {ReviewStatus} from '../../constants/review-status';

@Component({
  selector: 'lc-review-submit-buttons',
  templateUrl: './review-submit-buttons.component.html'
})
export class ReviewSubmitButtonsComponent implements OnInit {

  public hasPermission: boolean = false;

  @Input() public reviewName: string;
  @Input() public formValid: boolean;
  @Output() public holdReviewClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output() public submitReviewClicked: EventEmitter<void> = new EventEmitter<void>();

  constructor(private permissionService: PermissionService,
              public requestService: RequestService) {
  }

  public ngOnInit(): void {
    this.hasPermission = this.permissionService.checkElements(this.reviewName);
  }

  public isResumeReviewVisible(): boolean {
    return this.requestService.getReviewStatus(this.reviewName) === ReviewStatus.HOLD;
  }

  public isSubmitReviewVisible(): boolean {
    return this.requestService.getReviewStatus(this.reviewName) === ReviewStatus.PENDING || this.requestService.getReviewStatus(this.reviewName) === ReviewStatus.REWORK;
  }

  public isHoldReviewVisible(): boolean {
    return this.requestService.getReviewStatus(this.reviewName) === ReviewStatus.PENDING || this.requestService.getReviewStatus(this.reviewName) === ReviewStatus.REWORK;
  }

  public resumeReview(): void {
    this.requestService.sendReviewResume(this.requestService.reviewSelected);
  }

  public submitReview(): void {
    this.submitReviewClicked.emit();
  }

  public holdReview(): void {
    this.holdReviewClicked.emit();
  }

}
