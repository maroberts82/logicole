import {Component, EventEmitter, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {BuyerShippingAddress} from '@lc-buyer-models';
import {ButtonTypeEnum, LcMessageBox2Component} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {Subject} from 'rxjs';
import {BuyerService} from '../../../organization/organization-role-services-management/buyer/services/buyer.service';
import {NgForm} from '@angular/forms';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {CartService} from '../../cart/services/cart.service';

@Component({
  selector: 'lc-add-buyer-address-message-box',
  templateUrl: './lc-add-buyer-address-message-box.component.html'
})
export class LcAddBuyerAddressMessageBoxComponent implements OnInit, OnDestroy {
  @Output() public saveBuyersAddress: EventEmitter<BuyerShippingAddress> = new EventEmitter();
  @ViewChild('buyerAddressMessageBox', { static: true })
  public messageBox: LcMessageBox2Component;
  public messageConfig: MessageBoxConfiguration = {
    showButtons: 'showOkCancelButtons',
    modalSize: 'medium',
    parentCloseModal: true
  };

  public buyerShippingAddress: BuyerShippingAddress = new BuyerShippingAddress();
  public states: Array<any> = [];
  public countries: Array<any> = [];
  @ViewChild('buyerAddressForm') public buyerAddressForm: NgForm;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public buyerService: BuyerService,
              public notificationService: NotificationService,
              public utilService: UtilService,
              public navigationService: StateNavigationService,
              public cartService: CartService) { }


  public ngOnInit() {
    this.buyerService.states.forEach(obj => {
      this.states.push(obj.value);
    });
    this.buyerService.countries.forEach(obj => {
      this.countries.push(obj.name);
    });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public messageBoxClose() {
    this.messageBox.hideDialog();
  }

  public messageBoxOpen() {
    this.messageBox.showDialog();
  }

  public saveAddress(buttonType: ButtonTypeEnum) {
    if (ButtonTypeEnum.OK === buttonType) {
      if (this.addressFormIsValid()){
        this.saveBuyersAddress.emit(this.buyerShippingAddress);
        this.messageBoxClose();
      }
    } else if (ButtonTypeEnum.Cancel === buttonType) {
      this.buyerAddressForm.resetForm();
      this.messageBoxClose();
    }
  }

  public addressFormIsValid(){
      if (this.buyerAddressForm.invalid){
        this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.buyerAddressForm));
        return false;
      }
      return true;
  }
}
