import {Component, OnInit} from '@angular/core';
import {InvReturn} from '../models/inv-return.model';
import {InvReturnService} from '../services/inv-return.service';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-inv-return-pickup-info',
  templateUrl: './inv-return-pickup-info.component.html',
  styles: []
})
export class InvReturnPickupInfoComponent implements OnInit {

  public selectedReturn: InvReturn;
  public returnCopy: InvReturn;

  public bsValue: Date = new Date();
  public minDate: Date = new Date();

  public collapsePickupInfoIsOpen: boolean = true;
  public confirmingDelete: boolean = false;
  public isPickupInfoFormEnabled: boolean = true;
  public informationSectionEditable: boolean = false;
  public isEmailValid: boolean = true;

  constructor(private invReturnService: InvReturnService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.selectedReturn = this.invReturnService.getSelectedReturn();
    if (this.selectedReturn.returnPickup.pocFirstName === null) {
      this.selectedReturn.returnPickup.pocFirstName = '';
    }
    if (this.selectedReturn.returnPickup.pocLastName === null) {
      this.selectedReturn.returnPickup.pocLastName = '';
    }
    this.returnCopy = new InvReturn(this.selectedReturn);
    // this.logger.debug(`InvReturnInfoComponent ngOnInit() - this.returnCopy = ${JSON.stringify(this.returnCopy)}`);
  }

  public goToInformationEditMode() {
    this.selectedReturn = this.invReturnService.getSelectedReturn();
    if (this.selectedReturn.returnPickup.pickupDate === null || this.selectedReturn.returnPickup.pickupDate.length === 0) {
      this.bsValue = this.minDate;
    } else {
      this.bsValue = new Date(this.selectedReturn.returnPickup.pickupDate);
    }
    this.informationSectionEditable = true;
  }

  public saveInformationSection() {
    this.selectedReturn.returnPickup.pickupDate = this.bsValue.toISOString();
    if (this.pickupInformationFormIsValid()) {
      this.invReturnService.setSelectedReturn(this.selectedReturn);
      this.informationSectionEditable = false;
      this.selectedReturn = this.invReturnService.getSelectedReturn();
      this.returnCopy = new InvReturn(this.selectedReturn);
    }
  }

  public cancelInformationEdit() {
    // restore previous values
    // this.logger.debug(`InvReturnInfoComponent cancelInformationEdit() - this.returnCopy = ${JSON.stringify(this.returnCopy)}`);
    this.selectedReturn.callNumber = this.returnCopy.callNumber;
    this.selectedReturn.returnPickup.referenceDoc = this.returnCopy.returnPickup.referenceDoc;
    this.selectedReturn.returnPickup.comments = this.returnCopy.returnPickup.comments;
    this.selectedReturn.returnPickup.pickupDate = this.returnCopy.returnPickup.pickupDate;
    this.selectedReturn.returnPickup.pocFirstName = this.returnCopy.returnPickup.pocFirstName;
    this.selectedReturn.returnPickup.pocLastName = this.returnCopy.returnPickup.pocLastName;
    this.selectedReturn.returnPickup.pocPhone = this.returnCopy.returnPickup.pocPhone;
    this.selectedReturn.returnPickup.pocEmail = this.returnCopy.returnPickup.pocEmail;
    this.informationSectionEditable = false;
  }

  public pickupInformationFormIsValid() {
    let isValid: boolean = false;
    if (!this.verifyPickupInformationForm()) {
      this.notificationService.warningMsg('Please fill out all required pickup information');
    } else if (!this.isEmailValid) {
      this.notificationService.warningMsg('Please enter a valid email address');
    } else {
      isValid = true;
    }
    return isValid;
  }

  public verifyPickupInformationForm() {
    let complete: boolean = true;
    if (this.selectedReturn.callNumber === null || this.selectedReturn.callNumber.length === 0 ||
      this.selectedReturn.returnPickup.referenceDoc === null || this.selectedReturn.returnPickup.referenceDoc.length === 0 ||
      this.selectedReturn.returnPickup.pickupDate === null || this.selectedReturn.returnPickup.pickupDate.length === 0 ||
      this.selectedReturn.returnPickup.pocFirstName === null || this.selectedReturn.returnPickup.pocFirstName.length === 0 ||
      this.selectedReturn.returnPickup.pocLastName === null || this.selectedReturn.returnPickup.pocLastName.length === 0 ||
      this.selectedReturn.returnPickup.pocPhone === null || this.selectedReturn.returnPickup.pocPhone.length === 0) {
      complete = false;
    }
    return complete;
  }

  public setEmailValid(valid: boolean) {
    this.isEmailValid = valid;
  }
}

