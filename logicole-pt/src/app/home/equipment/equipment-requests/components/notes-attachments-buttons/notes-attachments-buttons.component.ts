import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {RequestService} from '../../services/request.service';
import {LcMessageBoxComponent, LcNotesComponent} from '@lc-common-components';
import {Attachment, MessageBoxConfiguration, Note} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-notes-attachments-buttons',
  templateUrl: './notes-attachments-buttons.component.html'
})
export class NotesAttachmentsButtonsComponent implements OnInit, OnDestroy {

  @Input() public name: string;
  @Input() public hasPermission: boolean;
  @Input() public consultantMode: boolean;
  @Input() public showNotes: boolean = true;
  @Input() public isAttachmentSectionAccumulative: boolean;
  @Input() public isAttachmentRequired: boolean;
  @Output() public attachmentAction = new EventEmitter<string>();
  public nameId: string;

  @ViewChild('attachmentsBox', { static: true }) public attachmentsBox: LcMessageBoxComponent;
  @ViewChild('notesBox', { static: true }) public notesBox: LcMessageBoxComponent;
  @ViewChild('notesComponent', { static: true }) public notesComponent: LcNotesComponent;

  public attachmentsBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: false,
    showCloseButton: true,
    showLargeModal: true
  };
  public notesBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: false,
    showOkCancelButtons: false,
    showCloseButton: true,
    showLargeModal: true
  };

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public requestService: RequestService) {
  }

  public ngOnInit(): void {
    this.nameId = this.name.replace(' ', '');
  }

  public getAttachments(): Attachment[] {
    let attachments: Attachment[];
    if (this.isAttachmentSectionAccumulative){
      attachments = this.requestService.request.attachments.filter(attachment => attachment.section.includes(this.name));
    } else {
      attachments = this.requestService.request.attachments.filter(attachment => attachment.section === this.name);
    }
    return attachments;
  }

  public getNotes(): Note[] {
    return this.requestService.request.notes.filter(note => note.section === this.name);
  }

  public addUpdateAttachments(): void {
    this.attachmentsBox.showDialog();
  }

  public addUpdateNotes(): void {
    this.notesComponent.updateNotes(this.getNotes());
    this.notesBox.showDialog();
  }

  public saveNote(noteToEdit: Note): void {
    this.requestService.saveNote(noteToEdit)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
      this.notesComponent.updateNotes(this.requestService.request.notes);
    });
  }

  public removeNote(noteToBeDeleted: Note): void {
    this.requestService.removeNote(noteToBeDeleted)
      .pipe(takeUntil(this.destroy$))
      .subscribe(() => {
      this.notesComponent.updateNotes(this.requestService.request.notes);
    });
  }

  // public buttonClicked($event: string) {
  //   this.attachmentAction.emit($event);
  // }

  public onAttachmentHide() {
    this.attachmentAction.emit('attachmentModalHide');
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }
}
