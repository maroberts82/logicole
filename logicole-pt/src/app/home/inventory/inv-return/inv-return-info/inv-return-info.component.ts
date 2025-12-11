import {Component, OnInit} from '@angular/core';
import {InvReturn} from '../models/inv-return.model';
import {InvReturnService} from '../services/inv-return.service';
import {LoginService, NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-inv-return-info',
  templateUrl: './inv-return-info.component.html',
  styles: []
})
export class InvReturnInfoComponent implements OnInit {

  public selectedReturn: InvReturn;
  public returnCopy: InvReturn;

  public collapseReturnInfoIsOpen: boolean = true;
  public returnActive: boolean = true;
  public confirmingDelete: boolean = false;
  public isReturnInfoFormEnabled: boolean = true;
  public informationSectionEditable: boolean = false;

  public message: string;

  public acceptedReturnStatusTypes: string[] = [
    'INITIALIZE',
    'IN-TRANSIT',
    'CANCELLED',
    'COMPLETED',
  ];

  constructor(public invReturnService: InvReturnService,
              private notificationService: NotificationService,
              private loginService: LoginService) {
  }

  public ngOnInit() {
    this.selectedReturn = this.invReturnService.getSelectedReturn();
    this.returnCopy = new InvReturn(this.invReturnService.getSelectedReturn());
    this.returnActive = this.selectedReturn.isActive;
    if (this.selectedReturn.returnCustomerNodeRef.id !== this.loginService.getCurrentUserProfileNodeRefId()) {
      this.isReturnInfoFormEnabled = false;
    }
    // this.logger.debug(`InvReturnInfoComponent ngOnInit() - this.returnCopy = ${JSON.stringify(this.returnCopy)}`);
  }

  public goToInformationEditMode() {
    this.selectedReturn = this.invReturnService.getSelectedReturn();
    this.returnCopy = new InvReturn(this.invReturnService.getSelectedReturn());
    this.informationSectionEditable = true;
  }

  public saveInformationSection() {
    if (this.returnInformationFormIsValid()) {
      this.invReturnService.setSelectedReturn(this.selectedReturn);
      this.invReturnService.saveReturnInfo();
      this.informationSectionEditable = false;
      this.returnCopy = new InvReturn(this.invReturnService.getSelectedReturn());
    }
  }

  public cancelInformationEdit() {
    // restore previous values
    // this.logger.debug(`InvReturnInfoComponent cancelInformationEdit() - this.returnCopy = ${JSON.stringify(this.returnCopy)}`);
    this.invReturnService.setSelectedReturn(this.returnCopy);
    this.informationSectionEditable = false;
  }

  public returnInformationFormIsValid() {
    let isValid: boolean = true;
    if (!this.verifyReturnInformationForm()) {
      isValid = false;
      this.notificationService.warningMsg(this.message);
    }
    return isValid;
  }

  public verifyReturnInformationForm() {
    let complete: boolean = true;
    this.message = 'Please fill out all required return information';

    if (this.selectedReturn.returnQuantity.toString().length === 0 || this.selectedReturn.returnReason.length === 0) {
      complete = false;
    } else if (this.selectedReturn.returnQuantity <= 0) {
      this.message = 'Please enter a valid return quantity (Must be greater than 0)';
      complete = false;
    }
    return complete;
  }
}
