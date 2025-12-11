import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {MenuSelectionField} from '../../models/menu-selection-field';
import {LoggerService} from '@lc-logger-service';
import {Contact} from '@lc-app-models';
import {BusinessContactsApiService} from '../../home/utilities/business-contacts/services/business-contacts-api-service';
import {BusinessContact} from '../../home/utilities/business-contacts/models/business-contact.model';
import {BusinessContactsService} from '../../home/utilities/business-contacts/services/business-contacts.service';

/*
Usage example

  public specificSkill: string = 'Carpentry';
  public specificType: string = 'CONTRACTOR';
  public contactId: string = '5e723c55949584dd1f6e3ea8';
  public excludedSearchFields: string[] = ['Type', 'Skill'];

  public onContactSelected($event: BusinessContact) {
    this.logger.info(`onContactSelected event emitted: ${$event.name}`);
  }

  public onIsContactValid($event: boolean) {
    this.logger.info('Parent onIsContactValid: ' + $event);
  }

  <div class="row">
    <div class="col-5">
      <lc-business-contact-finder
      [contactId]="contactId"         // Used to get a previously selected service contact
      [inputId]="inputId"             // Used to get a previously selected service contact
      [isReadOnly]="isReadOnly"       // switch between edit or readonly
      [isRequired]="isRequired"       // Is input required
      [specificSkill]="specificSkill"     // Tailor search to include only a specific skill
      [specificType]="specificType"       // Tailor search to include only a specific type
      [excludedSearchFields]="excludedSearchFields"     // Exclude search fields, if a specific above is used, then it's fields should be excluded
      (contactSelectedEmitter)="onContactSelected($event)">    // The service contact selected is emitted
      (isContactValidEmitter)="onIsContactValid($event)"></lc-business-contact-finder>       // If the input field valid or not is emitted
    </div>
  </div>
 */

@Component({
  selector: 'lc-business-contact-finder',
  templateUrl: './lc-business-contact-finder.component.html',
  styleUrls: ['./lc-business-contact-finder.component.scss']
})
export class LcBusinessContactFinderComponent implements OnInit, OnDestroy {

  private readonly NO_CONTACTS_FOUND: string = 'No Contacts Found';
  private readonly LOADING: string = 'Loading...';

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input() public contactId: string;
  @Input() public excludedSearchFields: string[] = [];
  @Input() public inputId: string = 'businessContactSearch';
  @Input() public isReadOnly: boolean = false;
  @Input() public isRequired: boolean = true;
  @Input() public specificSkill: string;
  @Input() public specificType: string;

  @Output() public contactSelectedEmitter = new EventEmitter<BusinessContact>();
  @Output() public isContactValidEmitter = new EventEmitter<boolean>();

  @ViewChild('searchStringModel') public searchStringModel;

  public contactsFound: Array<BusinessContact> = [];
  public isFindSubmitted: boolean = false;
  public isSearchDisabled: boolean = true;
  public label: string = 'Business Contact';
  public menuSelectionFields: MenuSelectionField[];
  public noContactsFound: string;
  public selectedContact: BusinessContact = new BusinessContact();

  constructor(private service: BusinessContactsService, public logger: LoggerService,
              private api: BusinessContactsApiService) {
  }

  public ngOnInit() {
    this.getSearchFields();
    if (this.contactId) {
      this.getPreviouslySelectedContact();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onSearchChange() {
    this.selectedContact.isSelected = false;
    this.isSearchDisabled = false;
    this.isContactValidEmitter.emit(this.selectedContact.isSelected);
  }

  public onClearAllSearchFields(): void {
    this.menuSelectionFields.forEach(field => field.isSelected = false);
  }

  public onCloseResultsClick() {
    this.closeSearch();
  }

  public onContactSelected(contact: BusinessContact) {
    this.selectedContact = contact;
    this.selectedContact.isSelected = true;
    this.isSearchDisabled = true;
    this.selectedContact.searchString = this.getInputDisplayText();
    this.contactSelectedEmitter.emit(this.selectedContact);
    this.isContactValidEmitter.emit(this.selectedContact.isSelected);
    this.closeSearch();
  }

  public onFindClick() {
    this.findContacts();
  }

  public onSelectAllSearchFields(): void {
    this.menuSelectionFields.forEach(field => field.isSelected = true);
  }

  public onViewDetails(id: any) {
    this.service.newBusinessContact = false;
    this.service.getBusinessContactById(id);
  }

  private closeSearch() {
    this.contactsFound = [];
    this.isFindSubmitted = false;
  }

  private findContacts() {
    const searchFields = this.getSelectedFields();
    this.isFindSubmitted = true;
    this.noContactsFound = this.LOADING;

    if (this.specificSkill === 'undefined') {
      this.specificSkill = '';
    }

    if (this.specificType === 'undefined') {
      this.specificType = '';
    }

    this.api.findContacts(this.selectedContact.searchString, this.specificSkill, this.specificType, searchFields).pipe(takeUntil(this.destroy$)).subscribe((businessContacts: BusinessContact[]) => {
      this.contactsFound = businessContacts;
      if (this.contactsFound === null || this.contactsFound.length === 0) {
        this.noContactsFound = this.NO_CONTACTS_FOUND;
      }
    });
  }

  private getSearchFields() {
    this.api.getSearchFields(this.excludedSearchFields).pipe(takeUntil(this.destroy$)).subscribe((fields: string[]) => {
      this.menuSelectionFields = fields.map(field => {
        return {
          label: field,
          field: field,
          isSelected: true
        };
      });
    });
  }

  private getSelectedFields() {
    const searchFields: string[] = [];

    this.menuSelectionFields.forEach(field => {
      if (field.isSelected) {
        searchFields.push(field.label);
      }
    });

    return searchFields;
  }

  private getInputDisplayText(): string {
    const primaryContact = this.getPrimaryContact(this.selectedContact);
    return `${this.selectedContact.name} - ${primaryContact.firstName} ${primaryContact.lastName}`;
  }

  public getPrimaryContact(businessContact: BusinessContact): Contact {
    return BusinessContactsService.getPrimaryContact(businessContact);
  }

  private getPreviouslySelectedContact() {
    this.api.getBusinessContactById(this.contactId).pipe(takeUntil(this.destroy$)).subscribe((previousContact: BusinessContact) => {
      this.selectedContact = previousContact;
      this.selectedContact.isSelected = true;
      this.isSearchDisabled = true;
      this.selectedContact.searchString = this.getInputDisplayText();
    });
  }

}
