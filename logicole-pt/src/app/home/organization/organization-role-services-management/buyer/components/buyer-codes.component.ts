import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {AdviceCode} from '../../../../order/cart/models/advice-code.model';
import {DemandCode} from '../../../../order/cart/models/demand-code.model';
import {BuyerService} from '../services/buyer.service';
import {CartService} from '../../../../order/cart/services/cart.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {Buyer} from '@lc-buyer-models';
import {NotificationService} from '@lc-services/*';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-buyer-codes',
  templateUrl: 'buyer-codes.component.html'
})
export class BuyerCodesComponent implements OnInit, OnDestroy {
  public buyerCopy: Buyer;
  public adviceCodes: Array<AdviceCode> = [];
  public demandCodes: Array<DemandCode> = [];
  protected destroy$: Subject<boolean> = new Subject<boolean>();
  public collapsed: boolean = false;

  @ViewChild('editCustomerCodesForm') public editCustomerCodesForm: NgForm;

  constructor(public buyerService: BuyerService,
              private notificationService: NotificationService,
              private utilService: UtilService,
              public cartService: CartService) { }

  public ngOnInit() {
    this.getCodes();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToCustomerCodesEditMode() {
    if (this.buyerService.informationSectionEditable || this.buyerService.associatedBuyerAccountsSectionEditable || this.buyerService.contactSectionEditable
      || this.buyerService.addressSectionEditable) {
      this.notificationService.warningMsg('Another section is being edited.  Only one section may be edited at a time');
    } else {
      this.buyerCopy = new Buyer(this.buyerService.currentBuyer);
      this.buyerService.customerCodesInfoSectionEditable = true;
    }
  }

  public saveCustomerCodesInfoSection() {
    if (this.isFormValid(this.editCustomerCodesForm)) {
      this.buyerService.saveCustomerCodesInfo(this.destroy$);
    }
  }

  public cancelCustomerCodesInfoEdit() {
    // restore previous values
    this.buyerService.currentBuyer.adviceCodeRef = this.buyerCopy.adviceCodeRef;
    this.buyerService.currentBuyer.demandCodeRef = this.buyerCopy.demandCodeRef;

    this.buyerService.customerCodesInfoSectionEditable = false;
  }

  public compareCode(ref1: any, ref2: any) {
    return ref1 && ref2 ? ref1.id === ref2.id : ref1 === ref2;
  }

  private getCodes() {
    this.getAdviceCodes();
    this.getDemandCodes();
  }

  private getAdviceCodes(){
    this.cartService.getAdviceCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.adviceCodes = result;
      });
  }

  private getDemandCodes(){
    this.cartService.getDemandCodes()
      .pipe(takeUntil(this.destroy$))
      .subscribe((result) => {
        this.demandCodes = result;
      });
  }

  private isFormValid(form: NgForm): boolean {
    if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }

}
