import {Component, OnInit, ViewChild} from '@angular/core';
import {PermissionService} from '../../../../../services/permission.service';
import {LoggerService} from '@lc-services/*';
import {LcNotesComponent} from '@lc-common-components';
import {ElementConstants} from '../../../../../constants';
import {SectionService} from '../../../services/section.service';
import {Note} from '@lc-app-models';


@Component({
  selector: 'lc-section-notes',
  templateUrl: './section-notes.component.html',
  styles: []
})
export class SectionNotesComponent implements OnInit {
  public collapsed: boolean = false;
  public myNotesAreLoading: boolean = false;
  public hasNotesEditPermission: boolean;
  @ViewChild('notesComponent', {static: true})
  public notesComponent: LcNotesComponent;

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              public sectionService: SectionService) {
  }

  public ngOnInit() {
    this.hasNotesEditPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SECTION_NOTES_EDIT);
  }


  public saveNote (note: Note): void {
    this.sectionService.saveNote(this.sectionService.selectedSection.id, note).subscribe((section) => {
        this.sectionService.setSelectedSection(section);
        this.notesComponent.updateNotes(section.notes);
    });
  }

  public removeNote (noteToBeDeleted: Note): void {
    let noteKeyValue: string = noteToBeDeleted.noteId;
    if ((noteKeyValue === null) || (noteKeyValue.trim() === '')) {
      noteKeyValue = noteToBeDeleted.noteText;
    }
    this.sectionService.deleteNote(this.sectionService.selectedSection.id, noteKeyValue).subscribe((section) => {
      this.sectionService.setSelectedSection(section);
      let newNotes: Note[] = section.notes;
      if ((newNotes === null) || (typeof (newNotes) === 'undefined')) {
        newNotes = [];
      }
      this.notesComponent.updateNotes(newNotes);
    });
  }
}
