import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {NgForm} from '@angular/forms';
import {Service} from '../../models/service.model';
import {DmlesTitleCasePipe} from '../../../../../pipes/dmles-title-case.pipe';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {MessageBoxConfiguration, PhoneNumber} from '@lc-app-models';
import {LcMessageBoxComponent} from '@lc-common-components';

@Component({
  selector: 'lc-new-business-contact-skill',
  templateUrl: './new-business-contact-skill.component.html',
  styles: []
})
export class NewBusinessContactSkillComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public skill: string;
  @Input() public index: number;

  @Output() public saveSkillClicked: EventEmitter<string> = new EventEmitter();

  @ViewChild('servicesForm') public servicesForm: NgForm;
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

  constructor(private dmlesTitleCase: DmlesTitleCasePipe,
              public businessContactsService: BusinessContactsService) { }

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
    this.saveSkillData();
    this.saveSkillClicked.emit('yes');
  }

  public saveSkillData() {
    let found: boolean = false;
    if (this.servicesForm) { this.servicesForm.form.markAsPristine(); }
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

  public anyPhoneNumbersOfType(type: string, phoneNumbers: Array<PhoneNumber>) {
    for (let i = 0; i < phoneNumbers.length; i++) {
      if (phoneNumbers[i].phoneNumberType === type) {
        return true;
      }
    }
    return false;
  }

  public getPhoneNumbersOfType(type: string, phoneNumbers: Array<PhoneNumber>) {
    let returnValue: string = '(' + this.dmlesTitleCase.transform(type) + ')';
    phoneNumbers.forEach(number => {
      if (number.phoneNumberType === type) {
        returnValue += ' - ' + number.value;
      }
    });
    return returnValue;
  }

  public isSkillFormValid(): boolean {
    if (this.servicesForm) {
      return this.servicesForm.valid;
    } else {
      return true;
    }
  }

  public isSkillFormDirty(): boolean {
    if (this.servicesForm) {
      return this.servicesForm.dirty;
    } else {
      return false;
    }
  }


}
