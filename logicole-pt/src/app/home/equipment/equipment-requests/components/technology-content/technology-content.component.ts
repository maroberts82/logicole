import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {RequestService} from '../../services/request.service';
import {RequestSection} from '../../constants/request-section';
import {ElementConstants} from '@lc-constants/*';
import {Software} from '../../models/software.model';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-technology-content',
  templateUrl: './technology-content.component.html'
})
export class TechnologyContentComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public technologyContentName = RequestSection.TECHNOLOGY_INFORMATION;
  public softwareTypeOptions = ['Application', 'Database', 'Operating System', 'Other'];
  public reviewName: string = ElementConstants.EQUIP_REQUESTS_TECHNOLOGY;
  @Output() public submitReviewClicked: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output() public holdReviewClicked: EventEmitter<boolean> = new EventEmitter<boolean>();

  @ViewChild('techForm', {static: true}) public techForm: NgForm;

  constructor(public requestService: RequestService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.requestService.techForm = this.techForm;
    this.requestService.verifySystemsComplete();
    this.subscribeToRequiredAttachmentCheck();
    this.markAllAsTouched();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public markAllAsTouched(): void {
    // Mark as touched so the red box shows around required Comments fields
    setTimeout(() => {
      Object.keys(this.techForm.controls).forEach(key => {
        if (key.includes('Comment')) {
          this.techForm.controls[key].markAsTouched();
        }
      });
    });
  }

  public setAvailability(option, avail): void {
    option.available = avail;
    option.availableUnknown = false;
  }

  public setAvailabilityUnknown(option): void {
    option.available = false;
    option.availableUnknown = true;
  }

  public removeSoftware(software: Software): void {
    this.requestService.removeSoftware(software);
    this.requestService.verifySystemsComplete();
  }

  public saveTechnology(): void {
    if (this.requestService.request.requestInformation.requestTitle) {
      this.requestService.saveTechnology();
    }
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
      this.verifySystemsComplete.bind(this));
  }

  private verifySystemsComplete(): void {
    this.requestService.verifySystemsComplete();
  }

}
