import {Component, OnInit, ViewChild} from '@angular/core';
import {Note} from '@lc-app-models';
import {PermissionService} from '../../../../../services/permission.service';
import {LoggerService} from '@lc-services/*';
import {LcNotesComponent} from '@lc-common-components';
import {ElementConstants} from '@lc-constants/*';
import {SpaceService} from '../../../services/space.service';

@Component({
  selector: 'lc-space-notes',
  templateUrl: './space-notes.component.html',
  styles: []
})
export class SpaceNotesComponent implements OnInit {

  public collapsed: boolean = false;
  public myNotesAreLoading: boolean = false;
  public hasSpaceNotesEditPermission: boolean;
  @ViewChild('notesComponent', {static: true})
  public notesComponent: LcNotesComponent;

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              public spaceService: SpaceService) {
  }

  public ngOnInit() {
    this.hasSpaceNotesEditPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_SPACE_NOTES_EDIT);
  }

  public saveNote(note: Note): void {
    this.spaceService.saveRoomNote(this.spaceService.selectedRoom.id, note).subscribe((room) => {
      this.spaceService.setSelectedRoom(room);
      this.notesComponent.updateNotes(room.notes);
    });
  }

  public removeNote(noteToBeDeleted: Note): void {
    let noteKeyValue: string =  noteToBeDeleted.noteId;
    if ((noteKeyValue === null) || (noteKeyValue.trim() === '') ) {
      noteKeyValue = noteToBeDeleted.noteText;
    }
    this.spaceService.deleteRoomNote(this.spaceService.selectedRoom.id, noteKeyValue).subscribe((room) => {
      this.spaceService.setSelectedRoom(room);
      let newNotes: Note[] = room.notes;
      if (  (newNotes === null) || (typeof (newNotes) === 'undefined') ) {
        newNotes = [];
      }
      this.notesComponent.updateNotes(newNotes);
    });
  }
}

