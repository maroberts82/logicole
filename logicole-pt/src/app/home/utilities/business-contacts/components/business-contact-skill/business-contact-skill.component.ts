import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Service} from '../../models/service.model';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {MessageBoxConfiguration, PhoneNumber} from '@lc-app-models';
import {DmlesTitleCasePipe} from '../../../../../pipes/dmles-title-case.pipe';
import {NgForm} from '@angular/forms';
import {Subject} from 'rxjs';
import {NotificationService} from '../../../../../services/core';
import {UtilService} from '../../../../../services/util.service';
import {ElementConstants} from '@lc-constants/*';
import {LcMessageBoxComponent} from '@lc-common-components';
import {Personnel} from '../../models/personnel.model';
import {ElementUtilitiesConstants} from '../../../constants/element-utilities.constants';

@Component({
  selector: 'business-contact-skill',
  templateUrl: './business-contact-skill.component.html',
  styles: []
})
export class BusinessContactSkillComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public skill: string;
  @Input() public index: number;

  @Output() public saveSkillClicked: EventEmitter<string> = new EventEmitter();

  @ViewChild('editServicesForm') public editServicesForm: NgForm;

  @ViewChild('confirmShopIsDeletedBox', {static: true})
  public confirmShopIsDeletedBox: LcMessageBoxComponent;
  public confirmShopIsDeletedBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false,
    showLargeModal: false,
    allowEscapeToClose: false,
    allowBackdropClickToClose: false
  };


  public currentSkill: Service;
  public currentSkillEdit: Service;
  private isNewSkill: boolean = false;

  public editElement: string = ElementUtilitiesConstants.BUSINESS_CONTACT_EDIT;

  constructor(private dmlesTitleCase: DmlesTitleCasePipe,
              public businessContactsService: BusinessContactsService,
              private notificationService: NotificationService,
              private utilService: UtilService) { }

  public ngOnInit() {
    for (let i = 0; i < this.businessContactsService.contactEdit.services.length; i++) {
      if (this.businessContactsService.contactEdit.services[i].skillRef.name === this.skill) {
        this.currentSkill = this.businessContactsService.contactEdit.services[i];
        break;
      }
    }
    if (this.businessContactsService.newSkillAdded === this.skill) {
      this.isNewSkill = true;
      this.businessContactsService.newSkillAdded = '';
      this.businessContactsService.unsavedSkill = true;
      this.businessContactsService.setSkillEditingState(this.skill, true);
      this.businessContactsService.skillBeingEdited = this.skill;
      this.currentSkillEdit = new Service(this.currentSkill);
      this.currentSkillEdit.isNewRecord = true;
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public editSkill() {
    this.businessContactsService.setSkillEditingState(this.skill, true);
    this.businessContactsService.setSkillCollapsedState(this.skill, false);
    this.businessContactsService.editingServices = true;
    this.businessContactsService.skillBeingEdited = this.skill;
    this.businessContactsService.initializeContactEdit();
    this.currentSkillEdit = new Service(this.currentSkill);
  }

  public saveSkill() {
    if (this.isFormValid(this.editServicesForm)) {
      if (this.validateDeleteAllowed()) {
         if (this.currentSkillEdit.isMarkedForDelete) {
          this.removeService();
        } else {
          const personnelToDelete = this.currentSkillEdit.personnel.filter(person => person.isMarkedForDelete);
          if (personnelToDelete.length > 0) {
            this.removePersonnelFromService(personnelToDelete);
          }
          this.saveSkillData();
          this.saveSkillClicked.emit('yes');
        }
      }
    }
  }

  private isFormValid(form: NgForm): boolean {
    if (form.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(form));
      return false;
    }
    return true;
  }

  public saveSkillData() {
    let found: boolean = false;
    if (this.editServicesForm) { this.editServicesForm.form.markAsPristine(); }
    for (let i = 0; i < this.businessContactsService.contactEdit.services.length; i++) {
      if (this.businessContactsService.contactEdit.services[i].skillRef.name === this.skill) {
        this.businessContactsService.contactEdit.services[i] = this.currentSkillEdit;
        found = true;
        break;
      }
    }
    if (!found) {
      this.businessContactsService.contactEdit.services.push(this.currentSkillEdit);
    }
    this.isNewSkill = false;
    this.businessContactsService.unsavedSkill = false;
  }

  public cancelSkillEdit() {
    if (this.isNewSkill) {
      this.isNewSkill = false;
      this.businessContactsService.unsavedSkill = false;
      this.businessContactsService.removeService(this.currentSkillEdit);
    }
    this.businessContactsService.setSkillEditingState(this.skill, false);
    this.businessContactsService.editingServices = false;
  }

  public removeService() {
    this.businessContactsService.removeService(this.currentSkillEdit);
    this.businessContactsService.editingServices = false;
    if (this.isNewSkill) {
      this.isNewSkill = false;
    } else {
      this.saveSkillClicked.emit('yes');
    }
  }

  public removePersonnelFromService(person: Array<Personnel>) {
    for (let j = 0; j < person.length; j++) {
      for (let i = 0; i < this.currentSkillEdit.personnel.length; i++) {
        if (this.currentSkillEdit.personnel[i].contact.firstName === person[j].contact.firstName &&
          this.currentSkillEdit.personnel[i].contact.lastName === person[j].contact.lastName &&
          this.currentSkillEdit.personnel[i].laborRate === person[j].laborRate &&
          this.currentSkillEdit.personnel[i].contact.dutyTitle === person[j].contact.dutyTitle &&
          this.currentSkillEdit.personnel[i].contact.email === person[j].contact.email &&
          !this.currentSkillEdit.personnel[i].contact.isDeleted &&
          this.currentSkillEdit.personnel[i].isMarkedForDelete) {
          this.currentSkillEdit.personnel[i].contact.isDeleted = true;
          break;
        }
      }
    }
  }

  public anyPhoneNumbersOfType(type: string, phoneNumbers: Array<PhoneNumber>) {
    for (let i = 0; i < phoneNumbers.length; i++) {
      if (phoneNumbers[i].phoneNumberType === type) {
        return true;
      }
    }
    return false;
  }

  public getPhoneNumbersOfType(type: string, phoneNumbers: Array<PhoneNumber>): string {
    return phoneNumbers
      .filter(number => number.phoneNumberType === type)
      .map(number => number.value)
      .join(' | ');
  }

  public isSkillFormValid(): boolean {
    if (this.editServicesForm) {
      return this.editServicesForm.valid;
    } else {
      return true;
    }
  }

  public isSkillFormDirty(): boolean {
    if (this.editServicesForm) {
      return this.editServicesForm.dirty;
    } else {
      return false;
    }
  }

  public validateDeleteAllowed(): boolean {
    let isValid: boolean = false;
    if (this.businessContactsService.contactEdit.isQualityAssuranceOrganization) {
      if (!this.currentSkillEdit.isMarkedForDelete &&
        this.currentSkillEdit.personnel.filter(person => person.isMarkedForDelete && person.contact.isQualityAssuranceEvaluator && !person.contact.isDeleted).length === 0) {
        return true;
      }
      if (!this.currentSkillEdit.isMarkedForDelete &&
        this.currentSkillEdit.personnel.filter(person => !person.isMarkedForDelete && person.contact.isQualityAssuranceEvaluator && !person.contact.isDeleted).length > 0) {
        return true;
      }
      if (this.businessContactsService.contactEdit.contacts.filter(contact => (contact.isQualityAssuranceEvaluator && !contact.isDeleted)).length > 0) {
        return true;
      }
      for (let i = 0; i < this.businessContactsService.contactEdit.services.length; i++) {
        if (this.businessContactsService.contactEdit.services[i].skillRef.id !== this.currentSkillEdit.skillRef.id) {
          if (this.businessContactsService.contactEdit.services[i].personnel.filter(person => person.contact.isQualityAssuranceEvaluator && !person.contact.isDeleted).length > 0) {
            isValid = true;
            break;
          }
        }
      }
      if (!isValid){
        this.notificationService.errorMsg('Delete not allowed - A Quality Assurance Evaluator is required as the Business Contact is set to a Quality Assurance Organization.');
      }
    } else {
      if (this.businessContactsService.contactEdit.qualityControlPercent > 0){
        if (!this.currentSkillEdit.isMarkedForDelete &&
          this.currentSkillEdit.personnel.filter(person => person.isMarkedForDelete && person.contact.isQualityControlInspector && !person.contact.isDeleted).length === 0) {
          return true;
        }
        if (!this.currentSkillEdit.isMarkedForDelete &&
          this.currentSkillEdit.personnel.filter(person => !person.isMarkedForDelete && person.contact.isQualityControlInspector && !person.contact.isDeleted).length > 0) {
          return true;
        }
        if (this.businessContactsService.contactEdit.contacts.filter(contact => (contact.isQualityControlInspector && !contact.isDeleted)).length > 0) {
          return true;
        }
        for (let i = 0; i < this.businessContactsService.contactEdit.services.length; i++) {
          if (this.businessContactsService.contactEdit.services[i].skillRef.id !== this.currentSkillEdit.skillRef.id) {
            if (this.businessContactsService.contactEdit.services[i].personnel.filter(person => person.contact.isQualityControlInspector && !person.contact.isDeleted).length > 0) {
              isValid = true;
              break;
            }
          }
        }
        if (!isValid){
          this.notificationService.errorMsg('Delete not allowed - A Quality Control Inspector is required to set the Quality Control Sampling.');
        }
      } else {
        isValid = true;
      }
    }

    return isValid;

  }

}
