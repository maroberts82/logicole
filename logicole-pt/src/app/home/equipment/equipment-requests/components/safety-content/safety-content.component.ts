import {Component, EventEmitter, OnInit, Output, ViewChild} from '@angular/core';
import {RequestSection} from '../../constants/request-section';
import {RequestService} from '../../services/request.service';
import {ElementConstants} from '@lc-constants/*';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-safety-content',
  templateUrl: './safety-content.component.html'
})
export class SafetyContentComponent implements OnInit {

  public safetyContentName = RequestSection.SAFETY_INFORMATION;
  public reviewName: string = ElementConstants.EQUIP_REQUESTS_SAFETY;
  @Output() public submitReviewClicked: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output() public holdReviewClicked: EventEmitter<boolean> = new EventEmitter<boolean>();

  @ViewChild('safetyForm', { static: true }) public safetyForm: NgForm;

  constructor(public requestService: RequestService) {
  }

  public ngOnInit(): void {
    this.requestService.safetyForm = this.safetyForm;
    this.requestService.verifySafetyComplete(null);
    this.markAllAsTouched();
  }

  public naChecked(item): void {
    item.generates = false;
    item.uses = false;
    this.requestService.verifySafetyComplete(item);
  }

  public markAllAsTouched(): void {
    // Mark as touched so the red box shows around required Comments fields
    setTimeout(() => {
      Object.keys(this.safetyForm.controls).forEach(key => {
        if (key.includes('Comment')) {
          this.safetyForm.controls[key].markAsTouched();
        }
      });
    });
  }

  public usesGeneratesChecked(item): void {
    item.na = false;
    this.requestService.verifySafetyComplete(item);
  }

  public saveSafety(): void {
    if (this.requestService.request.requestInformation.requestTitle) {
      this.requestService.saveSafety();
    }
  }

  public submitReview(formValid: boolean): void {
    this.submitReviewClicked.emit(formValid);
  }

  public holdReview(): void {
    this.holdReviewClicked.emit();
  }
}
