import {Component, Input, OnDestroy, OnInit} from '@angular/core';
import {BuyerService} from '../services/buyer.service';
import {StateNavigationService} from '@lc-services/*';
import {RouteConstants} from '@lc-constants/*';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-buyer-details',
  templateUrl: './buyer-details.component.html'
})
export class BuyerDetailsComponent implements OnInit, OnDestroy {

  @Input() public showBackButton: boolean = true;
  public associatedBuyerAccountForm: NgForm;
  public editCustomerAccountForm: NgForm;
  public contactForm: NgForm;
  public shippingAddressForm: NgForm;

  protected destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public buyerService: BuyerService,
              private stateNavigationService: StateNavigationService) { }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public confirmDeleteCustomer() {
    this.buyerService.confirmingDelete = true;
  }

  public cancelDeleteCustomer() {
    this.buyerService.confirmingDelete = false;
  }

  public deleteCustomer() {
    this.buyerService.delete(this.destroy$);
    this.buyerService.confirmingDelete = false;
  }
}
