import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {BuyerService} from '../services/buyer.service';
import {NotificationService} from '@lc-services/*';
import {Buyer, BuyerShippingAddress} from '@lc-buyer-models';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'buyer-shipping-address',
  templateUrl: 'buyer-shipping-address.component.html'
})
export class BuyerShippingAddressComponent implements OnInit, OnDestroy {

  public isRequired: boolean = true;
  public isReadOnly: boolean = false;
  private defaultMaxChar: number = 120;
  public charLimit: number;
  public buyerCopy: Buyer;
  public collapsed: boolean = false;
  protected destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('shippingAddressForm') public shippingAddressForm: NgForm;

  constructor(public buyerService: BuyerService, private notificationService: NotificationService, private utilService: UtilService) { }

  public ngOnInit() {
    if (this.charLimit == null){
      this.charLimit = this.defaultMaxChar;
    }

  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public goToAddressEditMode() {
    this.buyerCopy = new Buyer(this.buyerService.currentBuyer);
    this.buyerService.addressSectionEditable = true;
  }

  public removeFacilityContact(shippingaddress: BuyerShippingAddress) {
    shippingaddress.isMarkedForDelete = true;
  }

  public undoDeleteFacilityContact(shippingaddress: BuyerShippingAddress) {
    shippingaddress.isMarkedForDelete = false;
  }


  public saveAddressSection() {
    if (this.isFormValid(this.shippingAddressForm)) {
      this.buyerService.currentBuyer.Address = this.buyerService.currentBuyer.Address.filter(address => !address.isMarkedForDelete);
      this.buyerService.saveShippingAddresses(this.destroy$);
    }
  }

  public cancelAddressEdit() {
    // restore previous values
    this.buyerService.currentBuyer.Address = [];
    for (let i: number = 0; i < this.buyerCopy.Address.length; i++) {
      const newAddress = new BuyerShippingAddress();
      newAddress.isPrimary = this.buyerCopy.Address[i].isPrimary;
      newAddress.title = this.buyerCopy.Address[i].title;
      newAddress.line1 = this.buyerCopy.Address[i].line1;
      newAddress.line2 = this.buyerCopy.Address[i].line2;
      newAddress.city = this.buyerCopy.Address[i].city;
      newAddress.state = this.buyerCopy.Address[i].state;
      newAddress.zip = this.buyerCopy.Address[i].zip;
      this.buyerService.currentBuyer.Address.push(newAddress);
    }

    this.buyerService.addressSectionEditable = false;
  }

  private isFormValid(form: NgForm): boolean {
    if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }

}
