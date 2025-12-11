import {Component, EventEmitter, OnDestroy, OnInit, Output, QueryList, ViewChild, ViewChildren} from '@angular/core';
import {NgForm} from '@angular/forms';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {DmlesTitleCasePipe} from '../../../../../pipes/dmles-title-case.pipe';
import {Subject} from 'rxjs';
import {BusinessContactSkillComponent} from '../business-contact-skill/business-contact-skill.component';
import {ElementConstants} from '@lc-constants/*';
import {ElementUtilitiesConstants} from '../../../constants/element-utilities.constants';

@Component({
  selector: 'business-contact-skills',
  templateUrl: './business-contact-skills.component.html',
  styles: []
})
export class BusinessContactSkillsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public loadingData: boolean = false;

  public editElement: string = ElementUtilitiesConstants.BUSINESS_CONTACT_EDIT;

  @ViewChild('businessContactsDataWrapper', { static: true })
  public businessContactsDataWrapper: LcDataWrapperComponent;

  public businessContactsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'businessContactDataWrapper',
    title: 'Shops',
    dataFields: [
      {label: 'Shop', name: 'skill', sortable: false, filterable: true, exportable: false},
      {label: 'First Name', name: 'firstName', sortable: false, filterable: true, exportable: false},
      {label: 'Last Name', name: 'lastName', sortable: false, filterable: true, exportable: false},
      {label: 'Address', name: 'address', sortable: false, filterable: true, exportable: false},
      {label: 'Rank', name: 'rankGrade', sortable: false, filterable: true, exportable: false},
      {label: 'Duty Title', name: 'dutyTitle', sortable: false, filterable: true, exportable: false},
    ],
    showRefresh: false,
    isInnerObject: true,
  };

  @ViewChild('editServicesForm') public editServicesForm: NgForm;
  @ViewChildren('businessContactSkill')
  public skills: QueryList<BusinessContactSkillComponent>;

  @Output() public saveBusinessContactSkillsClicked: EventEmitter<string> = new EventEmitter();

  constructor(public businessContactsService: BusinessContactsService) { }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public saveServices(): void {
    if (this.editServicesForm) { this.editServicesForm.form.markAsPristine(); }
    this.saveBusinessContactSkillsClicked.emit('yes');
  }

  public isServicesFormDirty(): boolean {
    if (this.editServicesForm) {
      return this.editServicesForm.dirty;
    } else {
      return false;
    }
  }

  public dataDisplayUpdated(allData: any[]): void {
    this.businessContactsService.businessContactsList = allData || [];
  }

  public allDataUpdated(data: any[]): void {
  }

  public scrollToBottom() {
    window.scrollTo(0, document.body.scrollHeight);
  }

  public addSkillsClicked() {
    if (!this.businessContactsService.newBusinessContact) {
      this.businessContactsService.initializeContactEdit();
    }
  }
}
