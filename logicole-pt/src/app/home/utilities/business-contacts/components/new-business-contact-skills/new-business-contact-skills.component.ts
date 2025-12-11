import {Component, EventEmitter, OnDestroy, OnInit, Output, QueryList, ViewChild, ViewChildren} from '@angular/core';
import {Subject} from 'rxjs';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {NgForm} from '@angular/forms';
import {DmlesTitleCasePipe} from '../../../../../pipes/dmles-title-case.pipe';
import {BusinessContactsService} from '../../services/business-contacts.service';
import {NewBusinessContactSkillComponent} from '../new-business-contact-skill/new-business-contact-skill.component';

@Component({
  selector: 'lc-new-business-contact-skills',
  templateUrl: './new-business-contact-skills.component.html',
  styles: []
})
export class NewBusinessContactSkillsComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public loadingData: boolean = false;

  @ViewChild('businessContactsDataWrapper', { static: true })
  public businessContactsDataWrapper: LcDataWrapperComponent;
  public businessContactsDataWrapperSettingsNoFilter: LcDataWrapperSettings = {
    id: 'businessContactDataWrapper',
    title: 'Shops',
    showRefresh: false,
    isInnerObject: true,
  };
  public businessContactsDataWrapperSettings: LcDataWrapperSettings = {
    id: 'businessContactDataWrapper',
    title: 'Skills',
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

  @ViewChild('servicesForm') public servicesForm: NgForm;
  @ViewChildren('businessContactSkill')
  public skills: QueryList<NewBusinessContactSkillComponent>;

  @Output() public saveBusinessContactSkillsClicked: EventEmitter<string> = new EventEmitter();

  constructor(private dmlesTitleCasePipe: DmlesTitleCasePipe,
              public businessContactsService: BusinessContactsService) { }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public saveServices(): void {
    if (this.servicesForm) { this.servicesForm.form.markAsPristine(); }
    this.saveBusinessContactSkillsClicked.emit('yes');
  }

  public isServicesFormValid(): boolean {
    let anyInvalid: boolean = false;
    if (this.skills) {
      this.skills.forEach(skill => {
        if (!skill.isSkillFormValid()) {
          anyInvalid = true;
        }
      });
    }
    return !anyInvalid;
  }

  public isServicesFormDirty(): boolean {
    if (this.servicesForm) {
      return this.servicesForm.dirty;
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

  public saveNewSkills() {
    if (this.skills) {
      this.skills.forEach(skill => {
        skill.saveSkillData();
      });
    }
  }

}
