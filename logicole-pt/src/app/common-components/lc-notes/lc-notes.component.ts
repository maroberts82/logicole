import {AfterViewInit, Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {CurrentUserProfile} from '../../models/current-user-profile.model';
import {Note} from '../../models/note.model';
import {LoginService} from '@lc-services/*';
import {LcDataWrapperSettings} from '../lc-data-wrapper/model/lc-data-wrapper-settings';
import {LcDataWrapperComponent} from '../lc-data-wrapper/lc-data-wrapper.component';
import {DmlesDateTimePipe} from '../../pipes/dmles-date-time.pipe';
import {PermissionService} from '../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';

/*
 Description:  This component displays a list of notes for a parent component.

 Usage: Include this component in your page, with the possible following attributes:
 <lc-notes
 [isReadOnly]='false'
 [section]='sectionName'
 [showHeader]='true'
 [notes]='notes'
 [noteCharLimit]='100'
 [isLoading]='{{myNotesAreLoading}}'
 [isAscOrder]='true'
 [allowSubmitOnEnterKeyPress]='allowSubmitOnEnterKeyPress'
 (saveCallback)='saveNote($event)'
 (removeCallback)='removeNote($event)'
 >
 </lc-notes>


 Explained:
 <lc-notes
 [isReadOnly]='false'                                      ==> controls if the list is read-only (editing will be suppressed)
 [section]='sectionName'                                   ==> if showSections is true then you have to specific the name of the section
 [showHeader]='true'                                       ==> controls if the surrounding card header is shown (in case the caller wants their own header)
 [notes]='notes'                                            ==> the list of Note objects, containing the notes for your component
 [isLoading]='{{myNotesAreLoading}}'                       ==> variable in your component that shows when notes are loading, controls the loading spinner icon
 [noteCharLimit]='100'                                      ==> set the note char limit: Default is 400
 [isAscOrder]='true'                                       ==> controls the Modified date column to sort by ascending (when true) or descending (when false) order. default is ascending order
 [allowSubmitOnEnterKeyPress]='allowSubmitOnEnterKeyPress' ==> controls the ability to submit the form upon Enter key press
 (saveCallback)='saveNote($event)'                         ==> function to be called when a note is saved, the Note object is the parameter
 (removeCallback)='removeNote($event)'                     ==> function to be called when a note is removed, the Note object to be removed is the parameter
 >
 </lc-notes>

 Example of saveNote() and removeNote() in your component:

 public notes: Array<Note>;

 public saveNote(note){
   let found = false;
   if (this.notes == null) {
     this.notes = [];
   }
   // This finds if the note already exists and updates it
   for (let i = 0; i < this.notes.length; i++) {
     if (this.notes[i].dateCreated === note.dateCreated) {
       this.notes[i] = note;
       found = true;
       break;
     }
   }
   // If it wasn't found then add it to the array
   if (!found) {
     this.notes.push(note);
   }
 }

 public removeNote(note){
   this.notes.splice(this.notes.indexOf(note), 1);
 }

 */

@Component({
  selector: 'lc-notes',
  templateUrl: './lc-notes.component.html',
})
export class LcNotesComponent implements OnInit, AfterViewInit {

  @ViewChild('notesDataWrapper')
  public notesDataWrapperComponent: LcDataWrapperComponent;

  @Input() public notesId: string;
  @Input() public isReadOnly: boolean;
  @Input() public showSections: boolean = false;
  @Input() public filterBySections: boolean = false;
  @Input() public section: string;
  @Input() public showHeader: boolean;
  @Input() public notes: Array<Note>;
  @Input() public noteCharLimit: number = 400;
  @Input() public isLoading: boolean;
  @Input() public isAscOrder: boolean;
  @Input() public itemsPerPageOnInit: number;
  @Input() public allowSubmitOnEnterKeyPress: boolean;
  @Output() public saveCallback = new EventEmitter<Note>();
  @Output() public removeCallback = new EventEmitter<Note>();

  public displayNotes: Array<Note> = [];

  public notesDataWrapperSettings: LcDataWrapperSettings = {
    id: 'notesDataWrapper',
    title: 'Notes',
    titleIcon: 'fas fa-sticky-note',
    filterSettings: {
      fields: [
        'dateCreatedFormatted',
        'section',
        'noteText',
        'author',
        'dateModifiedFormatted',
      ],
      placeholder: 'Filter...'
    },
    sortSettings: {
      sortFields: [
        {name: 'dateCreatedFormatted', label: 'Date Created'},
        {name: 'dateModifiedFormatted', label: 'Date Modified'},
        {name: 'author', label: 'Author'},
        {name: 'noteText', label: 'Text'},
      ],
      sortDirection: '-',
      defaultSortField: 'dateCreatedFormatted'
    },
    paginationSettings: {
      itemsPerPage: 10 // This is the default but is customizable
    },
    showRefresh: false
  };

  public currentUser: CurrentUserProfile;
  public isEditing: boolean = false;
  public noteToEdit: Note = new Note();
  public sortOrder: string = 'dateCreatedFormatted';
  public userCanEdit: boolean = false;

  constructor(private loginService: LoginService,
              private dateTimePipe: DmlesDateTimePipe,
              private permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.currentUser = this.loginService.getCurrentUser();
    this.canEdit();
    this.isLoading = false;

    if (this.showHeader === undefined || this.showHeader === null) {
      this.showHeader = true;
    }

    if (this.isAscOrder === undefined || this.isAscOrder === null) {
      this.isAscOrder = true;
    }

    if (this.allowSubmitOnEnterKeyPress === undefined || this.allowSubmitOnEnterKeyPress === null) {
      this.allowSubmitOnEnterKeyPress = true;
    }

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
  }

  public ngAfterViewInit(): void {
    this.updateNotes(this.notes);
  }

  public updateNotes(newNotes: Note[]): void {
    this.notes = newNotes;
    this.notes.forEach(note => this.populateExtraFields(note));
    if (this.notesDataWrapperComponent) {
      this.notesDataWrapperComponent.populateDataList(this.notes);
    }
  }

  private populateExtraFields(note: Note) {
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


  public canEdit() {
    this.userCanEdit = this.permissionService.checkElements(ElementConstants.NOTES_MANAGE_ALL);
  }

  public cancelEdit() {
    this.isEditing = false;
    this.noteToEdit = new Note();
  }

  public editNote(note) {
    this.noteToEdit = new Note(note);
    this.isEditing = true;
  }

  public notesDisplayUpdated(data: any): void {
    if (data) {
      this.displayNotes = data.length ? data : [];
    }
  }

  public saveNote(text) {
    if (text.trim() !== '' && text !== null) {
      let newNote = false;
      if (!this.noteToEdit.dateCreated) {
        this.noteToEdit.firstName = this.currentUser.profile.firstName;
        this.noteToEdit.lastName = this.currentUser.profile.lastName;
        this.noteToEdit.userId = this.currentUser.profile.id;
        this.noteToEdit.dateCreated = new Date();
        newNote = true;
      }
      this.noteToEdit.dateModified = new Date();
      this.noteToEdit.section = this.section;
      this.noteToEdit.noteText = text;

      this.saveCallback.emit(this.noteToEdit);
      this.noteToEdit = new Note();
      this.isEditing = false;
    }
  }

  public removeNote(noteToBeDeleted: Note) {
    noteToBeDeleted.isMarkedForDelete = true;
    // when set to true, the other row actions are hidden, except this one.
    this.isEditing = true;
  }

  public confirmRemoveNote(note: Note) {
    this.removeCallback.emit(note);
    this.isEditing = false;
  }

  public cancelDeleteNote(note: Note) {
    note.isMarkedForDelete = false;
    this.isEditing = false;
  }
}
