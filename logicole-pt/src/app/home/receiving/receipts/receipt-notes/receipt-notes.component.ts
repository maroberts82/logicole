import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {LcNotesComponent} from '@lc-common-components';
import {Note} from '@lc-app-models';
import {ReceiptService} from '../services/receipt.service';
import {DueInService} from '../../dueIns/services/duein.service';
import {PermissionService} from '../../../../services/permission.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {ReceiptDetail} from '../../models/receipt-detail.model';
import {ReceiptDetailService} from '../services/receipt-detail-service';

@Component({
  selector: 'lc-receipt-notes',
  templateUrl: './receipt-notes.component.html',
  styles: []
})
export class ReceiptNotesComponent implements OnInit, OnDestroy {

  @Input() public receiptDetail: ReceiptDetail;
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public collapsed: boolean = false;
  public isNewReceiptDetail: boolean = false;
  public myNotesAreLoading: boolean = false;
  public hasNotesEditPermission: boolean;
  public recordId: string;
  @ViewChild('notesComponent', {static: true})
  public notesComponent: LcNotesComponent;

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private permissionService: PermissionService,
              public receiptService: ReceiptService,
              public receiptDetailService: ReceiptDetailService,
              public dueinService: DueInService) {
  }

  public ngOnInit() {

  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public createNotes(note: Note): void {
    this.receiptDetailService.getReceiptDetailByDueInId(this.receiptDetailService.selectedReceiptDetail.dueinRef?.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe(result => {
        if (result) {
          this.saveNote(result.id, note);
          this.isNewReceiptDetail = false;
        } else {
          this.isNewReceiptDetail = true;
          this.initializeNewReceiptDetail();
          this.receiptDetailService.createReceiptDetail(this.receiptDetailService.selectedReceiptDetail)
            .subscribe(receiptDetail => {
              this.receiptDetailService.selectedReceiptDetail = receiptDetail;
              this.saveNote(receiptDetail.id, note);
            });
        }
      });
  }

  public saveNote(id: string, noteToSave: Note) {
    this.receiptDetailService.saveNote(id, noteToSave)
      .subscribe((receipt) => {
        this.notesComponent.updateNotes(receipt.notes);
        this.notificationService.successMsg('Receipt Detail Note has been saved');
      });
  }

  private initializeNewReceiptDetail(){
    this.isNewReceiptDetail = true;
    this.receiptDetailService.selectedReceiptDetail = new ReceiptDetail();
    this.receiptDetailService.addReferenceDataToReceiptDetail();
  }

  public removeNote (noteToBeDeleted: Note): void {
    let noteKeyValue: string = noteToBeDeleted.noteId;
    if ((noteKeyValue === null) || (noteKeyValue.trim() === '')) {
      noteKeyValue = noteToBeDeleted.noteText;
    }
    this.receiptDetailService.deleteNote(this.receiptDetailService.selectedReceiptDetail.id, noteKeyValue)
      .subscribe((receipt) => {
        this.notificationService.successMsg('The Note has been deleted');
      let newNotes: Note[] = receipt.notes;
      if ((newNotes === null) || (typeof (newNotes) === 'undefined')) {
        newNotes = [];
      }
      this.notesComponent.updateNotes(newNotes);
    });
  }
}
