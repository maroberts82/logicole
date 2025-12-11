import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {BuyerAccountService} from '../services/buyer-account.service';
import {BuyerService} from '../../../services/buyer.service';
import {BuyerAccountType} from '../../../../../../order/models/buyer-account-type';
import {BuyerSellerAccountDTO} from '../../../../../../order/models/buyer-seller-account-dto.model';
import {ControlContainer, NgForm} from '@angular/forms';
import {SellerLocation} from '../../../../../../fulfillment/models/seller-location.model';
import {finalize, takeUntil} from 'rxjs/operators';
import {SellerService} from '../../../../../../order/seller/services/seller.service';
import {Subject} from 'rxjs';

@Component({
  selector: 'buyer-account-configuration',
  templateUrl: 'buyer-account-configuration.component.html',
  providers: [
    {
      provide: ControlContainer,
      useFactory: function (form: NgForm) {
        return form;
      },
      deps: [NgForm]
    }]
})
export class BuyerAccountConfigurationComponent implements OnInit, OnDestroy {

  @Input() public sellerLocation: SellerLocation;
  @Output() public formCallback = new EventEmitter<NgForm>();

  public buyerAccountType: any = BuyerAccountType;
  public locationCollapsed: boolean = true;
  public loadingSeller: boolean = false;
  public sellerLocations: SellerLocation[] = [];
  public sellerType: string;
  public formTypesDLA: Array<string> = ['EDI-MILS', 'MILSTRIP'];
  public formTypesDPV: Array<string> = ['ANSI X.12 850 TXN SET'];
  public formTypesECA: Array<string> = ['ECAT'];


  @ViewChild('customerAccountInfoForm') public customerAccountInfoForm: NgForm;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public buyerAccountService: BuyerAccountService,
              public buyerService: BuyerService,
              public sellerService: SellerService) { }

  public ngOnInit() {
    if (this.buyerAccountService.currentBuyerSellerAccount === null) {
      this.buyerAccountService.currentBuyerSellerAccount = new BuyerSellerAccountDTO();
    }
    this.sellerType = this.buyerAccountService.currentBuyerSellerAccount.sellerType;
    this.locationCollapsed = true;
    this.sellerLocations = null;

    this.emitChange();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public cancelUpdateLocation() {
    this.locationCollapsed = true;
  }

  public emitChange(){
    this.formCallback.emit(this.customerAccountInfoForm);
  }

  public getBooleanAsYesNo(value: any) {
    let returnVal = '';
    if (value === null) {
      returnVal = '';
    } else if (value === true) {
      returnVal = 'Yes';
    } else if (value === false) {
      returnVal = 'No';
    } else {
      returnVal = '';
    }
    return returnVal;
  }

  public getSellerDetails() {
    this.loadingSeller = true;
    this.sellerLocations = [];
    this.sellerService.getSellerLocationsBySellerId(this.buyerAccountService.currentBuyerSellerAccount.sellerId)
      .pipe(finalize(() => {
          this.loadingSeller = false;
        }),
        takeUntil(this.destroy$))
          .subscribe(result => {
          this.sellerLocations = result;
        });
  }

  public getSubmissionFormTypes(sellerType) {
    switch (sellerType) {
      case 'DLA':
        return this.formTypesDLA;
      case 'DPV':
        return this.formTypesDPV;
      case 'ECA':
        return this.formTypesECA;
      default:
        return [];
    }
  }

  public pickLocation(location: SellerLocation) {
    this.sellerLocation = location;
    this.buyerAccountService.currentBuyerSellerAccount.locationId = location.id;
    this.buyerAccountService.saveCustomerAccount();
    this.emitChange();
    this.locationCollapsed = true;
  }

  public trackByLocationId(index: number, location: SellerLocation) {
    return location.id;
  }

  public updateLocation() {
    this.locationCollapsed = false;
    this.getSellerDetails();
  }

}
