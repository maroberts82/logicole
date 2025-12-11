import {Component, Input, OnInit} from '@angular/core';
import {InvShipper} from '../models/inv-shipper.model';
import {InvShippingService} from '../services/inv-shipping.service';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-inv-shipper-info',
  templateUrl: './inv-shipper-info.component.html',
  styles: []
})
export class InvShipperInfoComponent implements OnInit {

  @Input() public addingNewShipper: boolean = false;
  @Input() public editShipper: boolean = true;

  public selectedShipper: InvShipper;
  public shipperCopy: InvShipper;

  public shippers: InvShipper[] = [];

  public collapseInfoIsOpen: boolean = true;
  public confirmingDelete: boolean = false;
  public isShipperInfoFormEnabled: boolean = true;
  public informationSectionEditable: boolean = false;

  constructor(private invShippingService: InvShippingService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    if (this.addingNewShipper) {
      this.selectedShipper = new InvShipper();
      this.shipperCopy = new InvShipper();
      this.informationSectionEditable = true;
    } else {
      this.selectedShipper = this.invShippingService.getSelectedShipper();
      this.shipperCopy = new InvShipper(this.selectedShipper);
      if (this.invShippingService.getSelectedShipment().shipStatus === 'PENDING') {
        this.informationSectionEditable = true;
      } else {
        this.informationSectionEditable = false;
      }

      this.invShippingService.getShippers()
        .subscribe(shippers => {
          this.shippers = shippers;
        });
    }
    // this.logger.debug(`InvShipperInfoComponent ngOnInit() - this.selectedShipper = ${JSON.stringify(this.selectedShipper)}`);
  }

  public goToInformationEditMode() {
    this.selectedShipper = this.invShippingService.getSelectedShipper();
    this.shipperCopy = new InvShipper(this.selectedShipper);
    this.informationSectionEditable = true;
  }

  public saveInformationSection() {
    if (this.shipperInformationFormIsValid()) {
      this.save();
      this.informationSectionEditable = false;
    }
  }

  public compareShipperByName(s1: InvShipper, s2: InvShipper) {
    return s1 && s2 ? s1.name === s2.name : s1 === s2;
  }

  public cancelInformationEdit() {
    // restore previous values
    // this.logger.debug(`cancelInformationEdit - this.shipperCopy = ${JSON.stringify(this.shipperCopy)}`);
    this.invShippingService.setSelectedShipper(this.shipperCopy);
    this.selectedShipper = this.invShippingService.getSelectedShipper();
    this.informationSectionEditable = false;
  }

  public shipperInformationFormIsValid() {
    // let message: string = '';
    // let complete = true;
    /****
     if (this.buyerAccount.name == null || this.buyerAccount.name === '' || this.buyerAccount.description == null || this.buyerAccount.description === '' ||
     this.buyerAccount.acceptedDocumentType == null || this.buyerAccount.maxOrderLimit == null) {
      complete = false;
    }
     if (!this.isMaxOrderLimitValid) {
      message = '. The Maximum Order Limit value is not valid';
      complete = false;
    }
     this.isAccountInformationFormCompleted = complete;
     if (!complete) {
      this.notificationService.warningMsg('Further Customer Information required' + message);
    }
     ***/
    return true;
  }

  public verifyShipperInformationForm() {
    return true;
  }

  public save() {
    if (this.shipperInformationFormIsValid()) {
      this.invShippingService.setSelectedShipper(this.selectedShipper);
      this.notificationService.successMsg('The Shipper has been saved');
    }
  }

}
