import {AfterViewInit, Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {CurrentUserProfile} from '@lc-app-models';
import {Journal} from '../../models/journal.model';
import {LoginService} from '../../services/core';
import {DmlesDateTimePipe} from '../../pipes/dmles-date-time.pipe';
import {PermissionService} from '../../services/permission.service';
import {UtilService} from '../../services/util.service';
import {ElementConstants} from '../../constants';
import {LcDataWrapperComponent} from '../lc-data-wrapper/lc-data-wrapper.component';
import {LcExportSettings} from '../lc-data-wrapper/model/lc-export-settings';
import {LcHeaderButton} from '../lc-data-wrapper/model/lc-header-button';
import {LcDataWrapperSettings} from '../lc-data-wrapper/model/lc-data-wrapper-settings';
import {JournalAction} from '../../models/journal-action.model';

@Component({
  selector: 'lc-journal',
  templateUrl: './lc-journal.component.html',
  styleUrls: ['./lc-journal.component.scss']
})
export class LcJournalComponent implements OnInit, OnChanges, AfterViewInit {
  @ViewChild('journalDataWrapper')
  public journalDataWrapperComponent: LcDataWrapperComponent;

  @Input() public journalsId: string;
  @Input() public journals: Array<Journal>;

  // TODO: is this the requirement for Journals?
  @Input() public journalCharLimit: number = 400;
  @Input() public itemsPerPageOnInit: number;
  @Input() public exportFileName: string = 'journals';
  @Input() public element: string = ElementConstants.JOURNALS_MANAGE_ALL;
  @Input() public isReadOnly: boolean;
  @Input() public isLoading: boolean;
  @Input() public showHeader: boolean;
  @Input() public isAscOrder: boolean;
  @Input() public allowSubmitOnEnterKeyPress: boolean;
  @Input() public showExport: boolean = false;
  @Input() public showRefresh: boolean;
  @Input() public isInnerObject: boolean;

  @Output() public addCallback = new EventEmitter<Journal>();
  @Output() public saveCallback = new EventEmitter<Journal>();
  @Output() public removeCallback = new EventEmitter<Journal>();
  @Output() public refreshCallback = new EventEmitter();

  public displayJournals: Array<Journal> = [];
  public currentUser: CurrentUserProfile;

  public journalToAdd: Journal;
  public isRemovingJournal: boolean;
  public isEditingJournal: boolean;
  public isRemovingAction: boolean;
  public isEditingAction: boolean;
  public isNewAction: boolean;
  public newJournalAction: JournalAction;
  public journalBeingEdited: Journal;
  public actionBeingEdited: JournalAction;

  private journalExportSettings: LcExportSettings = {
    generateHeaders: true,
    fileName: `${this.exportFileName}`,
    columns: [
      {fieldName: 'author', header: 'Author'},
      {fieldName: 'createdDate', header: 'Date Entered', dataType: 'date'},
      {fieldName: 'modifiedDate', header: 'Date Modified', dataType: 'date'},
      {fieldName: 'journalEntry', header: 'Entry'},
      {fieldName: 'journalSubject', header: 'Subject'}
    ]
  };

  private newJournalHeaderButton: LcHeaderButton = {
    actionId: 'newJournal', text: 'New', icon: 'fa-plus'
  };

  public journalDataWrapperSettings: LcDataWrapperSettings = {
    id: 'journalDataWrapper',
    title: 'Journals',
    paginationSettings: {itemsPerPage: 10},
    showRefresh: true,
    showExport: this.showExport,
    dataFields: [
      {name: 'author', label: 'Author', sortable: true, filterable: true, exportable: true},
      {name: 'createdDate', label: 'Date Entered', sortable: true, filterable: true, exportable: true},
      {name: 'modifiedDate', label: 'Date Modified', sortable: true, filterable: true, exportable: true},
      {name: 'journalEntry', label: 'Entry', sortable: true, filterable: true, exportable: true},
      {name: 'journalSubject', label: 'Subject', sortable: true, filterable: true, exportable: true},
    ],
    headerButtons: [],
    sortSettings: {
      sortFields: [
        {name: 'author', label: 'Author'},
        {name: 'createdDate', label: 'Date Entered'},
        {name: 'modifiedDate', label: 'Date Modified'},
        {name: 'journalEntry', label: 'Entry'},
        {name: 'journalSubject', label: 'Subject'},
      ],
      sortDirection: '-',
      defaultSortField: 'createdDate'
    },
  };

  constructor(
    private loginService: LoginService,
    private dateTimePipe: DmlesDateTimePipe,
    private permissionService: PermissionService,
    private utilService: UtilService) {
  }

  public ngOnInit() {
    this.currentUser = this.loginService.getCurrentUser();
    this.isLoading = false;

    this.showHeader = this.utilService.defaultIfNullOrUndefined(this.showHeader, true);
    this.isAscOrder = this.utilService.defaultIfNullOrUndefined(this.isAscOrder, true);
    this.allowSubmitOnEnterKeyPress = this.utilService.defaultIfNullOrUndefined(this.allowSubmitOnEnterKeyPress, true);
    this.showExport = this.utilService.defaultIfNullOrUndefined(this.showExport, true);
    this.setDefaultsForDataWrapper();
  }

  private setDefaultsForDataWrapper(): void {
    if (!this.isAscOrder) {
      this.journalDataWrapperSettings.sortSettings.sortDirection = '-';
    } else {
      this.journalDataWrapperSettings.sortSettings.sortDirection = '';
    }

    if (this.itemsPerPageOnInit) {
      this.journalDataWrapperSettings.paginationSettings.itemsPerPage = this.itemsPerPageOnInit;
    }

    if (this.journalsId) {
      this.journalDataWrapperSettings.id = this.journalsId + 'JournalDataWrapper';
    }

    if (this.showRefresh) {
      this.journalDataWrapperSettings.showRefresh = true;
    }

    if (this.showExport) {
      this.setDefaultsForExport();
    }

    this.journalDataWrapperSettings.isInnerObject = this.isInnerObject;
    this.updateHeaderButtonPermissions();
  }

  private setDefaultsForExport(): void {
    this.journalDataWrapperSettings.exportSettings = this.journalExportSettings;
  }

  private updateHeaderButtonPermissions(): void {
    this.journalDataWrapperSettings.headerButtons = [];

    if (!this.isReadOnly) {
      this.journalDataWrapperSettings.headerButtons.push(this.newJournalHeaderButton);
    }
  }

  public ngAfterViewInit(): void {
    this.updateJournals(this.journals);
  }

  public updateJournals(newJournals: Journal[]): void {
    this.journals = newJournals;
    if (this.journals) {
      this.journals.forEach(journal => this.setPermissionsAndPopulateExtraFields(journal));
      if (this.journalDataWrapperComponent) {
        this.journalDataWrapperComponent.populateDataList(this.journals);
      }
    }
  }

  private setPermissionsAndPopulateExtraFields(journal: Journal): void {
    journal.canBeEdited = this.canJournalBeEdited(journal);

    if (!journal['author']) {
      journal['author'] = `${journal.firstName} ${journal.lastName}`;
    }
  }

  private canJournalBeEdited(journal: Journal): boolean {
    return (journal.userId === this.currentUser.profile.id || this.permissionService.checkElements(this.element));
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes.hasOwnProperty('isReadOnly') && !changes['isReadOnly'].firstChange) {
      this.updateHeaderButtonPermissions();
    }

    if (changes.hasOwnProperty('journals') && !changes['journals'].firstChange) {
      this.updateJournals(this.journals);
    }
  }

  public onDataDisplayUpdated(data: Journal[]) {
    if (data) {
      this.journalDataWrapperSettings.title = `Journals (${data.length})`;
      this.displayJournals = data.length ? data : [];
    }
  }

  public onHeaderButtonClicked() {
    this.journalToAdd = new Journal();
    this.toggleButtons(true);
  }

  public onCancelSaveNewJournal() {
    this.journalToAdd = null;
    this.toggleButtons(false);
  }

  public onRefreshButtonClicked() {
    this.refreshCallback.emit();
  }

  public trackJournals(index: number, journal: Journal) {
    return journal.journalId;
  }

  public onSaveNewJournal() {
    this.journalToAdd.firstName = this.currentUser.profile.firstName;
    this.journalToAdd.lastName = this.currentUser.profile.lastName;
    this.journalToAdd.userId = this.currentUser.profile.id;
    this.journalToAdd.createdDate = new Date();

    this.saveCallback.emit(this.journalToAdd);
    this.journalToAdd = null;
    this.toggleButtons(false);
  }

  public onSaveJournal(journal: Journal) {
    journal.modifiedDate = new Date();
    this.saveCallback.emit(journal);
    this.onCancelEdit(journal);
  }

  public onCancelSaveJournal(journal: Journal) {
    this.onCancelEdit(journal);
  }

  public onCancelEdit(journal: Journal) {
    journal.isMarkedForEditing = false;

    this.isEditingJournal = false;

    this.toggleButtons(false);

    // Restore journal to it's original state
    const index = this.displayJournals.indexOf(journal);
    this.displayJournals.splice(index, 1, {...this.journalBeingEdited});
    this.journalBeingEdited = null;
  }

  public onEditJournal(journal: Journal) {
    journal.isMarkedForEditing = true;

    // when set to true, the other row actions are hidden, except this one.
    this.isEditingJournal = true;
    this.toggleButtons(true);

    // Save journal in it's original state, in case we need to revert with cancel.
    this.journalBeingEdited = {...journal};
    this.journalBeingEdited.isMarkedForEditing = false;
  }

  public onRemoveJournal(journal: Journal) {
    journal.isMarkedForDelete = true;

    // when set to true, the other row actions are hidden, except this one.
    this.isRemovingJournal = true;

    this.toggleButtons(true);
  }

  public onCancelRemoveJournal(journal: Journal) {
    this.isRemovingJournal = false;
    journal.isMarkedForDelete = false;

    this.toggleButtons(false);
  }

  public onConfirmRemoveJournal(journal: Journal) {
    this.isRemovingJournal = false;
    this.removeCallback.emit(journal);

    this.toggleButtons(false);
  }

  public onNewAction(journal: Journal) {
    this.isNewAction = true;
    this.journalBeingEdited = journal;
    this.newJournalAction = new JournalAction();
    this.toggleButtons(true);
  }

  public cancelNewAction() {
    this.isNewAction = false;
    this.newJournalAction = null;
    this.toggleButtons(false);
  }

  public onSaveNewAction(journal: Journal) {
    this.isNewAction = false;
    this.newJournalAction.createdDate = new Date();

    // If requiredDate not filled in auto populate requiredDate
    this.checkRequiredDate(this.newJournalAction);
    // Because the date-input uses the time that the page was loaded we need to update time with the current time.
    this.setTime(this.newJournalAction.requiredDate, this.newJournalAction.createdDate);
    this.setTime(this.newJournalAction.completedDate, this.newJournalAction.createdDate);

    this.newJournalAction.firstName = this.currentUser.profile.firstName;
    this.newJournalAction.lastName = this.currentUser.profile.lastName;
    this.newJournalAction.userId = this.currentUser.profile.id;
    journal.journalActions.push(this.newJournalAction);
    this.newJournalAction = null;
    this.journalBeingEdited = null;

    this.saveCallback.emit(journal);
    this.toggleButtons(false);
  }

  private setTime(dateToUpdate: Date, timeToSet: Date) {
    if (this.utilService.isValidDate(dateToUpdate) && this.utilService.isValidDate(timeToSet)) {
      dateToUpdate.setHours(timeToSet.getHours(), timeToSet.getMinutes(), timeToSet.getSeconds(), timeToSet.getMilliseconds());
    }
  }

  private checkRequiredDate(action: JournalAction) {
    if (!action.requiredDate) {
      if (action.completedDate) {
        action.requiredDate = action.completedDate;
      } else {
        action.requiredDate = new Date();
      }
    }
  }

  public onEditAction(action: JournalAction) {
    action.isMarkedForEditing = true;

    // when set to true, the other row actions are hidden, except this one.
    this.toggleButtons(true);

    // Save journal action in it's original state, in case we need to revert with cancel.
    this.actionBeingEdited = {...action};
    this.actionBeingEdited.isMarkedForEditing = false;
  }

  public onCancelEditAction(journal: Journal, action: JournalAction) {
    action.isMarkedForEditing = false;

    this.toggleButtons(false);

    // Restore journal action to it's original state
    const index = journal.journalActions.indexOf(action);
    journal.journalActions.splice(index, 1, {...this.actionBeingEdited});
    this.actionBeingEdited = null;
  }

  public onRemoveAction(action: JournalAction) {
    action.isMarkedForDelete = true;

    // when set to true, the other row actions are hidden, except this one.
    this.isRemovingAction = true;
  }

  public onCancelRemoveAction(action: JournalAction) {
    this.isRemovingAction = false;
    action.isMarkedForDelete = false;
  }

  public onConfirmRemoveAction(journal: Journal, action: JournalAction) {
    this.isRemovingAction = false;

    const index = journal.journalActions.indexOf(action);
    journal.journalActions.splice(index, 1);

    this.saveCallback.emit(journal);
  }

  public onSaveAction(journal: Journal, action: JournalAction) {
    action.modifiedDate = new Date();
    action.isMarkedForEditing = false;

    // If requestedDate not filled in auto populate requestedDate
    this.checkRequiredDate(action);
    // Because the date-input uses the time that the page was loaded we need to update time with the current time if the date has changed.
    if (!this.areDatesEqual(action.completedDate, this.actionBeingEdited.completedDate)) {
      this.setTime(action.completedDate, action.modifiedDate);
    }

    this.toggleButtons(false);

    this.saveCallback.emit(journal);
  }

  private areDatesEqual(date1: Date, date2: Date): boolean {
    const date1ToCompare: Date = this.utilService.isValidDate(date1) ? new Date(date1) : null;
    const date2ToCompare: Date = this.utilService.isValidDate(date2) ? new Date(date2) : null;

    // we just want to compare the dates, so strip off time.
    if (this.utilService.isValidDate(date1ToCompare)) {
      date1ToCompare.setHours(0, 0, 0, 0);
    }
    if (this.utilService.isValidDate(date2ToCompare)) {
      date2ToCompare.setHours(0, 0, 0, 0);
    }
    return this.utilService.areDatesEqual(date1ToCompare, date2ToCompare);
  }

  /**
   * Hide buttons on the UI
   * @param toggle, if true buttons are hidden, else shown.
   */
  public toggleButtons(toggle: boolean) {
    if (toggle) {
      // Hide Journal New Button
      this.journalDataWrapperSettings.headerButtons = [];

      // Hide Journal Edit/Delete Buttons
      this.isRemovingJournal = true;
      this.isEditingAction = true;
    } else {
      this.journalDataWrapperSettings.headerButtons.push(this.newJournalHeaderButton);

      this.isRemovingJournal = false;
      this.isEditingAction = false;
    }
  }
}
