import {Component, OnInit} from '@angular/core';
import {InvReturnService} from '../services/inv-return.service';
import {InvReturn} from '../models/inv-return.model';
import {InvReturnPrimeVendorRef} from '../models/inv-return-prime-vendor-ref.model';
import {InvReturnTypeRef} from '../models/inv-return-type-ref.model';
import {SellerService} from '../../../order/seller/services/seller.service';
import {LoginService, NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-inv-return-action-type-info',
  templateUrl: './inv-return-action-type-info.component.html',
  styles: []
})
export class InvReturnActionTypeInfoComponent implements OnInit {

  public returnCopy: InvReturn;

  public bsValue: Date = new Date();
  public minDate: Date = new Date();

  public destructionMethods: string[] = [];

  public collapseDispositionInfoIsOpen: boolean = true;
  public confirmingDelete: boolean = false;
  public isDispositionInfoFormEnabled: boolean = true;
  public informationSectionEditable: boolean = true;
  public message: string;

  public dispositionTypes: InvReturnTypeRef[] = [];

  public creditStatus: string[] = [
    'Pending',
    'Complete',
  ];

  public primeVendorList: InvReturnPrimeVendorRef[] = [];

  constructor(public invReturnService: InvReturnService,
              private sellerService: SellerService,
              private loginService: LoginService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    // this.logger.debug(`InvReturnActionTypeInfoComponent ngOnInit() - this.returnCopy = ${JSON.stringify(this.returnCopy)}`);
    if (this.invReturnService.selectedReturn.returnTypeRef.name === 'Prime Vendor Credit') {
      this.actionTypeSelect('Prime Vendor Credit');
    } else if (this.invReturnService.selectedReturn.returnTypeRef.name === 'Credit') {
      this.actionTypeSelect('Credit');
    } else if (this.invReturnService.selectedReturn.returnTypeRef.name === 'Check') {
      this.actionTypeSelect('Check');
    } else if (this.invReturnService.selectedReturn.returnTypeRef.name === 'Destroy') {
      this.actionTypeSelect('Destroy');
    } else {
      this.actionTypeSelect('None');
    }

    this.returnCopy = new InvReturn(this.invReturnService.selectedReturn);

    this.invReturnService.getDestructionMethods().then((methods) => {
      for (let i = 0; i < methods.length; i++) {
        this.destructionMethods.push(methods[i].name);
      }
    });

    this.invReturnService.getReturnTypes().then((returnTypes) => {
      for (let i = 0; i < returnTypes.length; i++) {
        const returnTypeRef: InvReturnTypeRef = new InvReturnTypeRef();
        returnTypeRef.id = returnTypes[i].id;
        returnTypeRef.name = returnTypes[i].name;
        this.dispositionTypes.push(returnTypeRef);
      }
    });

    // // TODO the BT knows who the current user is - change to get my returns
    const orgId = this.loginService.getCurrentUserProfileNodeRefId();
    this.sellerService.getPrimeVendorListByBuyerOrganizationId(orgId).then((primeVendors) => {
      for (let i = 0; i < primeVendors.length; i++) {
        const primeVendor: InvReturnPrimeVendorRef = new InvReturnPrimeVendorRef();
        primeVendor.id = primeVendors[i].id;
        primeVendor.sellerName = primeVendors[i].sellerName;
        primeVendor.sellerType = primeVendors[i].sellerType;

        this.primeVendorList.push(primeVendor);
      }
    });
  }

  public compareByName(s1, s2) {
    return s1 && s2 ? s1.name === s2.name : s1 === s2;
  }

  public compareById(s1, s2) {
    return s1 && s2 ? s1.id === s2.id : s1 === s2;
  }

  public actionTypeSelect(actionType) {
    if (actionType) {
      this.invReturnService.selectedReturn.returnTypeRef.name = actionType;
    }

    if (actionType === 'None') {
      this.informationSectionEditable = true;
    } else {
      this.informationSectionEditable = false;
    }
  }

  public goToInformationEditMode() {
    if (this.invReturnService.selectedReturn.returnDestruction.destructDate === null || this.invReturnService.selectedReturn.returnDestruction.destructDate.length === 0) {
      this.bsValue = this.minDate;
    } else {
      this.bsValue = new Date(this.invReturnService.selectedReturn.returnDestruction.destructDate);
    }
    this.returnCopy = new InvReturn(this.invReturnService.selectedReturn);
    this.informationSectionEditable = true;
  }

  public saveInformationSection() {
    if (this.invReturnService.selectedReturn.returnTypeRef.name === 'Destroy') {
      this.invReturnService.selectedReturn.returnDestruction.destructDate = this.bsValue.toISOString();
    }
    if (this.dispositionInformationFormIsValid()) {
      this.informationSectionEditable = false;
      this.returnCopy = new InvReturn(this.invReturnService.selectedReturn);
    }
  }

  public cancelInformationEdit() {
    // restore previous values
    // this.logger.debug(`InvReturnInfoComponent cancelInformationEdit() - this.returnCopy = ${JSON.stringify(this.returnCopy)}`);
    this.invReturnService.setSelectedReturn(this.returnCopy);
    this.informationSectionEditable = false;
  }

  public dispositionInformationFormIsValid() {
    let isValid: boolean = true;
    if (!this.verifyDispositionInformationForm()) {
      isValid = false;
      this.notificationService.warningMsg(this.message);
    }
    return isValid;
  }

  public verifyDispositionInformationForm() {
    let complete: boolean = true;
    this.message = 'Please fill out all required disposition information';
    if (this.invReturnService.selectedReturn.returnTypeRef.name === 'Prime Vendor Credit') {
      if (this.invReturnService.selectedReturn.returnPrimeVendor.primeVendorRef === null ||
        this.invReturnService.selectedReturn.returnPrimeVendor.primeVendorRef.sellerName === null || this.invReturnService.selectedReturn.returnPrimeVendor.primeVendorRef.sellerName.length === 0 ||
        this.invReturnService.selectedReturn.returnPrimeVendor.creditAccount === null || this.invReturnService.selectedReturn.returnPrimeVendor.creditAccount.length === 0 ||
        this.invReturnService.selectedReturn.returnPrimeVendor.creditAmount === null || this.invReturnService.selectedReturn.returnPrimeVendor.creditAmount.toString().length === 0) {
        complete = false;
      } else if (this.invReturnService.selectedReturn.returnPrimeVendor.creditAmount <= 0) {
        this.message = 'Please enter a valid amount (Must be greater than 0)';
        complete = false;
      }
    } else if (this.invReturnService.selectedReturn.returnTypeRef.name === 'Credit') {
      if (this.invReturnService.selectedReturn.itemManufacturer === null || this.invReturnService.selectedReturn.itemManufacturer.length === 0 ||
          this.invReturnService.selectedReturn.returnVendor.creditAmount === null || this.invReturnService.selectedReturn.returnVendor.creditAmount.toString().length === 0 ||
          this.invReturnService.selectedReturn.returnVendor.status === null || this.invReturnService.selectedReturn.returnVendor.status.length === 0) {
        complete = false;
      } else if (this.invReturnService.selectedReturn.returnVendor.creditAmount <= 0) {
        this.message = 'Please enter a valid amount (Must be greater than 0)';
        complete = false;
      }
    } else if (this.invReturnService.selectedReturn.returnTypeRef.name === 'Check') {
      if (this.invReturnService.selectedReturn.returnCheck.checkFrom === null || this.invReturnService.selectedReturn.returnCheck.checkFrom.length === 0 ||
          this.invReturnService.selectedReturn.returnCheck.checkNumber === null || this.invReturnService.selectedReturn.returnCheck.checkNumber.length === 0 ||
          this.invReturnService.selectedReturn.returnCheck.amount === null || this.invReturnService.selectedReturn.returnCheck.amount.toString().length === 0) {
        complete = false;
      } else if (this.invReturnService.selectedReturn.returnCheck.amount <= 0) {
        this.message = 'Please enter a valid amount (Must be greater than 0)';
        complete = false;
      }
    } else if (this.invReturnService.selectedReturn.returnTypeRef.name === 'Destroy') {
      if (this.invReturnService.selectedReturn.returnDestruction.destructDate === null || this.invReturnService.selectedReturn.returnDestruction.destructDate.length === 0 ||
          this.invReturnService.selectedReturn.returnDestruction.method === null || this.invReturnService.selectedReturn.returnDestruction.method.length === 0 ||
          this.invReturnService.selectedReturn.returnDestruction.cost === null || this.invReturnService.selectedReturn.returnDestruction.cost.toString().length === 0 ||
          this.invReturnService.selectedReturn.returnDestruction.status === null || this.invReturnService.selectedReturn.returnDestruction.status.length === 0) {
        complete = false;
      } else if (this.invReturnService.selectedReturn.returnDestruction.cost <= 0) {
        this.message = 'Please enter a valid cost (Must be greater than 0)';
        complete = false;
      }
    } else {
      this.message = 'Please select a disposition type';
      complete = false;
    }
    return complete;
  }
}




