import {AfterViewInit, Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {CurrentUserProfile, Note} from '@lc-app-models';
import {LoginService} from '@lc-services/*';
import {DmlesDateTimePipe} from '../../pipes/dmles-date-time.pipe';
import {PermissionService} from '../../services/permission.service';
import {LcDataWrapperComponent} from '../lc-data-wrapper/lc-data-wrapper.component';
import {LcExportSettings} from '../lc-data-wrapper/model/lc-export-settings';
import {LcHeaderButton} from '../lc-data-wrapper/model/lc-header-button';
import {LcDataWrapperSettings} from '../lc-data-wrapper/model/lc-data-wrapper-settings';
import {UtilService} from '../../services/util.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-notes2',
  templateUrl: './lc-notes2.component.html',
  styleUrls: ['./lc-notes2.component.scss']
})
export class LcNotes2Component implements OnInit, AfterViewInit, OnChanges {
  @ViewChild('notesDataWrapper')
  public notesDataWrapperComponent: LcDataWrapperComponent;

  @Input() public notesId: string;
  @Input() public isReadOnly: boolean;
  @Input() public showSections: boolean;
  @Input() public filterBySections: boolean;
  @Input() public section: string;
  @Input() public showHeader: boolean;
  @Input() public notes: Array<Note>;
  @Input() public noteCharLimit: number = 400;
  @Input() public isLoading: boolean;
  @Input() public isAscOrder: boolean;
  @Input() public itemsPerPageOnInit: number;
  @Input() public allowSubmitOnEnterKeyPress: boolean;
  @Input() public permission: string = 'createdById';
  @Input() public element: string;
  @Input() public manageAllElement: string = ElementConstants.NOTES_MANAGE_ALL;
  @Input() public showRefresh: boolean;
  @Input() public showExport: boolean = false;
  @Input() public exportFileName: string = 'notes';
  @Input() public isInnerObject: boolean;
  @Input() public isManageAllAllowed: boolean = true;

  @Output() public addCallback = new EventEmitter<Note>();
  @Output() public saveCallback = new EventEmitter<Note>();
  @Output() public removeCallback = new EventEmitter<Note>();
  @Output() public refreshCallback = new EventEmitter();
  @Output() public editingCallback: EventEmitter<boolean> = new EventEmitter<boolean>();

  public displayNotes: Array<Note> = [];
  public currentUser: CurrentUserProfile;

  public notesToEdit: Map<string, Note> = new Map();
  public noteToAdd: Note;
  public isRemovingNote: boolean;
  public isEditing: boolean;

  private notesExportSettings: LcExportSettings = {
    generateHeaders: true,
    fileName: 'notes',
    columns: [
      {fieldName: 'section', header: 'Section'},
      {fieldName: 'noteText', header: 'Text'},
      {fieldName: 'firstName', header: 'First Name'},
      {fieldName: 'lastName', header: 'Last Name'},
      {fieldName: 'dateCreated', header: 'Created Date', dataType: 'date'},
      {fieldName: 'dateModified', header: 'Modified Date', dataType: 'date'}
    ]
  };

  private newNoteHeaderButton: LcHeaderButton = {
    actionId: 'newNote', text: 'New', icon: 'fa-plus',
    tooltipSettings: {
      ariaLabel: 'New Note',
      placement: 'right',
      text: 'Create a New Note'
    }
  };

  public notesDataWrapperSettings: LcDataWrapperSettings = {
    id: 'notesDataWrapper',
    title: 'Notes',
    titleIcon: 'fas fa-sticky-note',
    headerButtons: [],
    filterSettings: {
      fields: [
        'dateCreated',
        'section',
        'noteText',
        'author',
        'dateCreatedFormatted',
        'dateModifiedFormatted',
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'dateModifiedFormatted', label: 'Date Modified'},
        {name: 'dateCreatedFormatted', label: 'Date Created'},
        {name: 'author', label: 'Author'},
        {name: 'noteText', label: 'Text'},
      ],
      sortDirection: '-',
      defaultSortField: 'dateCreatedFormatted'
    },
    paginationSettings: {
      itemsPerPage: 10 // This is the default but is customizable
    },
    showRefresh: false,
    showExport: this.showExport
  };
  private hasManageAllNotesPermission = false;

  constructor(
    private loginService: LoginService,
    private dateTimePipe: DmlesDateTimePipe,
    private permissionService: PermissionService,
    private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.currentUser = this.loginService.getCurrentUser();
    this.hasManageAllNotesPermission = this.permissionService.checkElements(this.manageAllElement);
    this.isLoading = false;

    this.showHeader = this.utilService.defaultIfNullOrUndefined(this.showHeader, true);
    this.isAscOrder = this.utilService.defaultIfNullOrUndefined(this.isAscOrder, true);
    this.allowSubmitOnEnterKeyPress = this.utilService.defaultIfNullOrUndefined(this.allowSubmitOnEnterKeyPress, true);
    this.showExport = this.utilService.defaultIfNullOrUndefined(this.showExport, true);
    this.setDefaultsForDataWrapper();
  }

  private setDefaultsForDataWrapper(): void {
    if (!this.isAscOrder) {
      this.notesDataWrapperSettings.sortSettings.sortDirection = '-';
    } else {
      this.notesDataWrapperSettings.sortSettings.sortDirection = '';
    }

    if (this.itemsPerPageOnInit) {
      this.notesDataWrapperSettings.paginationSettings.itemsPerPage = this.itemsPerPageOnInit;
    }

    if (this.notesId) {
      this.notesDataWrapperSettings.id = this.notesId + 'NotesDataWrapper';
    }

    if (this.showRefresh) {
      this.notesDataWrapperSettings.showRefresh = true;
    }

    if (this.showExport) {
      this.setDefaultsForExport();
    }

    this.notesDataWrapperSettings.isInnerObject = this.isInnerObject;
    this.updateHeaderButtonPermissions();
  }

  private updateHeaderButtonPermissions(): void {
    this.notesDataWrapperSettings.headerButtons = [];

    if (!this.isReadOnly) {
      this.notesDataWrapperSettings.headerButtons.push(this.newNoteHeaderButton);
    }
  }

  private setDefaultsForExport(): void {
    this.notesDataWrapperSettings.exportSettings = this.notesExportSettings;
    this.notesDataWrapperSettings.exportSettings.fileName = this.exportFileName;

    if (!this.showSections) {
      this.notesDataWrapperSettings.exportSettings.columns.splice(0, 1);
    }
  }

  public ngAfterViewInit(): void {
    this.updateNotes(this.notes);
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes.hasOwnProperty('isReadOnly') && !changes['isReadOnly'].firstChange) {
      this.updateHeaderButtonPermissions();
    }

    if (changes.hasOwnProperty('notes') && !changes['notes'].firstChange) {
      this.updateNotes(this.notes);
    }
  }

  // This method is public to allow for components and views that utilize the lc-notes2 to be able to invoke an update.
  // This exists to support backwards capability when converting from the original lc-notes component.
  public updateNotes(newNotes: Note[]): void {
    this.notes = newNotes;
    if (!this.utilService.isNullOrEmpty(this.notes)) {
      this.notes.forEach(note => this.setPermissionsAndPopulateExtraFields(note));
      if (this.notesDataWrapperComponent) {
        this.notesDataWrapperComponent.populateDataList(this.notes);
      }
    }
  }

  private canNoteBeEdited(note: Note): boolean {
    return note.userId === this.currentUser.profile.id || (this.isManageAllAllowed && this.hasManageAllNotesPermission);
  }

  private setPermissionsAndPopulateExtraFields(note: Note): void {
    if (this.canNoteBeEdited(note)) {
      this.notesToEdit.set(note.noteId, null);
    }

    if (!note['author']) {
      note['author'] = `${note.firstName} ${note.lastName}`;
    }
    if (!note['dateModifiedFormatted']) {
      note['dateModifiedFormatted'] = this.dateTimePipe.transform(note.dateModified);
    }
    if (!note['dateCreatedFormatted']) {
      note['dateCreatedFormatted'] = this.dateTimePipe.transform(note.dateCreated);
    }
  }

  public onNotesDisplayUpdated(data: Note[]): void {
    if (data) {
      this.displayNotes = data.length ? data : [];
    }
  }

  public onEditNote(note: Note): void {
    this.isEditing = true;
    this.notesToEdit.set(note.noteId, Object.assign(new Note(), note));
    this.displayModifyButtons(false);
    this.editingCallback.emit(true);
  }

  public onCancelEdit(noteId: string): void {
    this.notesToEdit.set(noteId, null);
    this.isEditing = false;
    this.displayModifyButtons(true);
    this.editingCallback.emit(false);
  }

  public onNewNote(): void {
    this.noteToAdd = new Note();
    this.displayModifyButtons(false);
    this.editingCallback.emit(true);
  }

  public onCancelAdd(): void {
    this.noteToAdd = null;
    this.displayModifyButtons(true);
    this.editingCallback.emit(false);
  }

  public onAddNote(): void {
    this.noteToAdd.firstName = this.currentUser.profile.firstName;
    this.noteToAdd.lastName = this.currentUser.profile.lastName;
    this.noteToAdd.userId = this.currentUser.profile.id;
    this.noteToAdd.dateCreated = new Date();
    this.noteToAdd.section = this.section;
    this.displayModifyButtons(true);
    this.editingCallback.emit(false);

    this.addCallback.emit(this.noteToAdd);

    if (this.hasNoObserversOfAddCallback()) {
      // This exists only to support backwards compatibility for switching from lc-notes to lc-notes2.  This can be
      // removed once all screens have been converted to have separate add/save methods
      this.saveCallback.emit(this.noteToAdd);
    }

    this.noteToAdd = null;
  }

  private hasNoObserversOfAddCallback(): boolean {
    // This exists only to support backwards compatibility for switching from lc-notes to lc-notes2.  This can be
    // removed once all screens have been converted to have separate add/save methods
    return this.addCallback.observers.length === 0;
  }

  public onSaveNote(note: Note): void {
    note.dateModified = new Date();
    this.saveCallback.emit(note);
    this.onCancelEdit(note.noteId);
  }

  public onRemoveNote(note: Note): void {
    note.isMarkedForDelete = true;
    this.displayModifyButtons(false);
    this.editingCallback.emit(true);

    // when set to true, the other row actions are hidden, except this one.
    this.isRemovingNote = true;
  }

  public onRefreshNotes(): void {
    this.refreshCallback.emit();
  }

  public onConfirmRemoveNote(note: Note) {
    this.isRemovingNote = false;
    this.displayModifyButtons(true);
    this.removeCallback.emit(note);
    this.editingCallback.emit(false);
  }

  public onCancelRemoveNote(note: Note) {
    this.isRemovingNote = false;
    this.displayModifyButtons(true);
    note.isMarkedForDelete = false;
    this.editingCallback.emit(false);
  }

  /**
   * Hide buttons on the UI
   * @param isDisplayed, if true buttons are hidden, else shown.
   */
  public displayModifyButtons(isDisplayed: boolean) {
    if (isDisplayed) {
      this.notesDataWrapperSettings.headerButtons.forEach(button => button.isDisabled = false);

      this.isRemovingNote = false;
      this.isEditing = false;
    } else {
      // Hide Notes New Button
      this.notesDataWrapperSettings.headerButtons.forEach(button => button.isDisabled = true);

      // Hide Journal Edit/Delete Buttons
      this.isRemovingNote = true;
      this.isEditing = true;
    }
  }
}
