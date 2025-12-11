import {Component, Input} from '@angular/core';
import {Note} from '@lc-app-models';

@Component({
  selector: 'lc-print-notes',
  templateUrl: './print-notes.component.html'
})
export class PrintNotesComponent {

  @Input() public notesId: string;
  @Input() public notes: Array<Note>;

  constructor() {
  }

}
