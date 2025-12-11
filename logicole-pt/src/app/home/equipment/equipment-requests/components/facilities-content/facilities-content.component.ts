import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {RequestSection} from '../../constants/request-section';
import {RequestService} from '../../services/request.service';
import {ElementConstants} from '@lc-constants/*';
import {RequestApiService} from '../../services/request-api.service';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-facilities-content',
  templateUrl: './facilities-content.component.html'
})
export class FacilitiesContentComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public facilitiesSectionName = RequestSection.FACILITY_INFORMATION;
  public facilitiesModQuotesSectionName = RequestSection.FACILITY_INFORMATION_MODIFICATION_QUOTES;
  public reviewName: string = ElementConstants.EQUIP_REQUESTS_FACILITIES;
  public collapsed: boolean = true;
  public isModificationQuotesRequired: boolean;

  @Output() public submitReviewClicked: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output() public holdReviewClicked: EventEmitter<boolean> = new EventEmitter<boolean>();

  @ViewChild('facForm') public facForm: NgForm;

  constructor(private requestApiService: RequestApiService,
              public requestService: RequestService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.requestService.verifyFacilitiesComplete();
    this.checkForRequiredAttachments();
    this.subscribeToCheckAttachmentCheck();
    this.markAllAsTouched();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public markAllAsTouched(): void {
    // Mark as touched so the red box shows around required Comments fields
    setTimeout(() => {
      Object.keys(this.facForm.controls).forEach(key => {
        if (key.includes('Comment')) {
          this.facForm.controls[key].markAsTouched();
        }
      });
    });
  }

  public setAvailability(utility: any, available: boolean): void {
    utility.available = available;
    utility.availableUnknown = false;
  }

  public setAvailabilityUnknown(utility: any): void {
    utility.available = false;
    utility.availableUnknown = true;
  }

  public saveFacilities(): void {
    if (this.requestService.request.requestInformation.requestTitle) {
      this.requestService.saveFacilities();
    }
  }

  public submitReview(formValid: boolean): void {
    this.submitReviewClicked.emit(formValid);
  }

  public holdReview(): void {
    this.holdReviewClicked.emit();
  }

  public checkForRequiredAttachments() {
    this.requestService.verifyFacilitiesComplete();
    this.isModificationQuotesRequired = !this.requestService.areFacilityAttachmentsValid();
  }

  private subscribeToCheckAttachmentCheck() {
    this.utilService.subscribeToRefresh(this.destroy$,
      this.requestService.checkAttachments$,
      this.checkForRequiredAttachments.bind(this));
  }

}
