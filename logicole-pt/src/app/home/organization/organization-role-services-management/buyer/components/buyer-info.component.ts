import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {BuyerService} from '../services/buyer.service';
import {NotificationService} from '@lc-services/*';
import {Buyer} from '@lc-buyer-models';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {Subject} from 'rxjs';

@Component({
  selector: 'buyer-info',
  templateUrl: 'buyer-info.component.html'
})
export class BuyerInfoComponent implements OnInit, OnDestroy {

  public buyerCopy: Buyer;
  public collapsed: boolean = false;

  public collapseInfoIsOpen: boolean = true;
  protected destroy$: Subject<boolean> = new Subject<boolean>();
  @ViewChild('editCustomerAccountForm') public editCustomerAccountForm: NgForm;

  constructor(public buyerService: BuyerService,
              private utilService: UtilService,
              private notificationService: NotificationService) { }

  public ngOnInit() {

  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToInformationEditMode() {
    if (this.buyerService.associatedBuyerAccountsSectionEditable || this.buyerService.contactSectionEditable || this.buyerService.addressSectionEditable) {
      this.notificationService.warningMsg('Another section is being edited.  Only one section may be edited at a time');
    } else {
      this.buyerCopy = new Buyer(this.buyerService.currentBuyer);
      this.buyerService.informationSectionEditable = true;
    }
  }

  public saveInformationSection() {
    if (this.isFormValid(this.editCustomerAccountForm)) {
      this.buyerService.saveCustomerInfo(this.destroy$);
    }

  }

  public cancelInformationEdit() {
    // restore previous values
    this.buyerService.currentBuyer.name = this.buyerCopy.name;
    this.buyerService.currentBuyer.description = this.buyerCopy.description;
    this.buyerService.currentBuyer.acceptedDocumentType = this.buyerCopy.acceptedDocumentType;
    this.buyerService.currentBuyer.maxOrderLimit = this.buyerCopy.maxOrderLimit;
    this.buyerService.currentBuyer.isVerifyOrders = this.buyerCopy.isVerifyOrders;
    this.buyerService.currentBuyer.isAutoReceipts = this.buyerCopy.isAutoReceipts;
    this.buyerService.currentBuyer.isIssueIndicator = this.buyerCopy.isIssueIndicator;
    this.buyerService.currentBuyer.costCenter = this.buyerCopy.costCenter;

    this.buyerService.informationSectionEditable = false;
  }

  private isFormValid(form: NgForm): boolean {
    if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }
}
