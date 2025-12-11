import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {SellerService} from '../services/seller.service';
import {Seller, SellerAddress} from '@lc-seller-models';
import {UtilService} from '../../../../services/util.service';
import {
  ControlContainer,
  NgForm
} from '@angular/forms';

@Component({
  selector: 'lc-seller-address',
  templateUrl: 'seller-address.component.html',
  providers: [
    {
      provide: ControlContainer,
      useFactory: function (form: NgForm) {
        return form;
      },
      deps: [NgForm]
    }]
})
export class SellerAddressComponent implements OnInit{

  @Input() public address: SellerAddress = new SellerAddress();
  @Input() public addressLabel: string = '';
  @Input() public required: boolean = true;
  @Input() public uniqueId: string = '';
  @Output() public formCallback = new EventEmitter<NgForm>();

  public states: Array<any> = [
    {text: 'Alabama', value: 'Alabama'},
    {text: 'Alaska', value: 'Alaska'},
    {text: 'American Samoa', value: 'American Samoa'},
    {text: 'Arizona', value: 'Arizona'},
    {text: 'Arkansas', value: 'Arkansas'},
    {text: 'California', value: 'California'},
    {text: 'Colorado', value: 'Colorado'},
    {text: 'Connecticut', value: 'Connecticut'},
    {text: 'Delaware', value: 'Delaware'},
    {text: 'District of Columbia', value: 'District of Columbia'},
    {text: 'Florida', value: 'Florida'},
    {text: 'Georgia', value: 'Georgia'},
    {text: 'Guam', value: 'Guam'},
    {text: 'Hawaii', value: 'Hawaii'},
    {text: 'Idaho', value: 'Idaho'},
    {text: 'Illinois', value: 'Illinois'},
    {text: 'Indiana', value: 'Indiana'},
    {text: 'Iowa', value: 'Iowa'},
    {text: 'Kansas', value: 'Kansas'},
    {text: 'Kentucky', value: 'Kentucky'},
    {text: 'Louisiana', value: 'Louisiana'},
    {text: 'Maine', value: 'Maine'},
    {text: 'Maryland', value: 'Maryland'},
    {text: 'Massachusetts', value: 'Massachusetts'},
    {text: 'Michigan', value: 'Michigan'},
    {text: 'Minnesota', value: 'Minnesota'},
    {text: 'Mississippi', value: 'Mississippi'},
    {text: 'Missouri', value: 'Missouri'},
    {text: 'Montana', value: 'Montana'},
    {text: 'Nebraska', value: 'Nebraska'},
    {text: 'Nevada', value: 'Nevada'},
    {text: 'New Hampshire', value: 'New Hampshire'},
    {text: 'New Jersey', value: 'New Jersey'},
    {text: 'New Mexico', value: 'New Mexico'},
    {text: 'New York', value: 'New York'},
    {text: 'North Carolina', value: 'North Carolina'},
    {text: 'North Marianas Islands', value: 'North Marianas Islands'},
    {text: 'North Dakota', value: 'North Dakota'},
    {text: 'Ohio', value: 'Ohio'},
    {text: 'Oklahoma', value: 'Oklahoma'},
    {text: 'Oregon', value: 'Oregon'},
    {text: 'Pennsylvania', value: 'Pennsylvania'},
    {text: 'Puerto Rico', value: 'Puerto Rico'},
    {text: 'Rhode Island', value: 'Rhode Island'},
    {text: 'South Carolina', value: 'South Carolina'},
    {text: 'South Dakota', value: 'South Dakota'},
    {text: 'Tennessee', value: 'Tennessee'},
    {text: 'Texas', value: 'Texas'},
    {text: 'Utah', value: 'Utah'},
    {text: 'Vermont', value: 'Vermont'},
    {text: 'Virginia', value: 'Virginia'},
    {text: 'Virgin Islands', value: 'Virgin Islands'},
    {text: 'Washington', value: 'Washington'},
    {text: 'West Virginia', value: 'West Virginia'},
    {text: 'Wisconsin', value: 'Wisconsin'},
    {text: 'Wyoming', value: 'Wyoming'}
  ];

  @ViewChild('addressForm', {static: true}) public addressForm: NgForm;

  constructor(public sellerService: SellerService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
      this.emitChange();
  }

  public emitChange(){
    this.formCallback.emit(this.addressForm);
  }

  public pickState(state: any) {
    if (!this.utilService.isNullOrUndefined(state) ) {
      this.address.state = state.value;
    } else {
      this.address.state = '';
    }
    this.emitChange();
  }

  // public ngOnInit() {
  //   if (this.charLimit == null){
  //     this.charLimit = this.defaultMaxChar;
  //   }
  //   if (this.sellerService.currentSeller === null) {
  //     this.sellerService.currentSeller = new Seller();
  //   }
  // }
  //
  // public goToAddressEditMode() {
  //   if (this.sellerService.informationSectionEditable || this.sellerService.contactSectionEditable || this.sellerService.associatedBuyerAccountsSectionEditable) {
  //     this.notificationService.warningMsg('Another section is being edited.  Only one section may be edited at a time');
  //   } else {
  //     this.sellerAccountCopy = new Seller(this.sellerService.currentSeller);
  //     this.sellerService.addressSectionEditable = true;
  //   }
  // }
  //
  // public saveAddressSection() {
  //   if (this.sellerService.sellerAddressFormIsValid()) {
  //   //  this.sellerService.save();
  //     this.sellerService.addressSectionEditable = false;
  //   }
  // }
  //
  // public cancelAddressEdit() {
  //   // // restore previous values
  //   // this.sellerService.currentSeller.seller.address = [];
  //   // for (let i: number = 0; i < this.sellerAccountCopy.address.length; i++) {
  //   //   const newAddress = new SellerAddress();
  //   //   newAddress.isPrimary = this.sellerAccountCopy.address[i].isPrimary;
  //   //   newAddress.line1 = this.sellerAccountCopy.address[i].line1;
  //   //   newAddress.line2 = this.sellerAccountCopy.address[i].line2;
  //   //   newAddress.city = this.sellerAccountCopy.address[i].city;
  //   //   newAddress.state = this.sellerAccountCopy.address[i].state;
  //   //   newAddress.zip = this.sellerAccountCopy.address[i].zip;
  //   //   newAddress.country = this.sellerAccountCopy.address[i].country;
  //   //   this.sellerService.currentSeller.seller.address.push(newAddress);
  //   // }
  //   //
  //    this.sellerService.addressSectionEditable = false;
  // }
}
