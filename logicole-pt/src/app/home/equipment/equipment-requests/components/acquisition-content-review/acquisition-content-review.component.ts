import {Component, EventEmitter, OnDestroy, OnInit, Output} from '@angular/core';
import {RequestService} from '../../services/request.service';
import {ElementConstants} from '@lc-constants/*';
import {RequestSection} from '../../constants/request-section';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-acquisition-content-review',
  templateUrl: './acquisition-content-review.component.html',
  styles: [
  ]
})
export class AcquisitionContentReviewComponent implements OnInit, OnDestroy {
  @Output() public submitReviewClicked: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output() public holdReviewClicked: EventEmitter<boolean> = new EventEmitter<boolean>();

  public reviewName: string = ElementConstants.EQUIP_REQUESTS_CONSULTANT;
  public acquisitionContentName = RequestSection.ACQUISITION_INFORMATION;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public requestService: RequestService,
              private utilService: UtilService) { }

  public ngOnInit(): void {
    this.requestService.verifyAcquisitionComplete();
    this.subscribeToRequiredAttachmentCheck();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public submitReview(formValid: boolean): void {
    this.submitReviewClicked.emit(formValid);
  }

  public holdReview(): void {
    this.holdReviewClicked.emit();
  }

  private subscribeToRequiredAttachmentCheck(): void {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.requestService.checkAttachments$,
      this.verifyAcquisitionComplete.bind(this));
  }

  private verifyAcquisitionComplete(): void {
    this.requestService.verifyAcquisitionComplete();
  }

}
