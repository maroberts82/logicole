import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcNotesComponent} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {SectionService} from '../../../real-property/services/section.service';
import {ElementConstants} from '@lc-constants/*';
import {Note} from '@lc-app-models';
import {takeUntil, tap} from 'rxjs/operators';
import {InvRecord} from '../../models/inv-record.model';
import {InventoryService} from '../../services/inventory.service';
import {InventoryApiService} from '../../services/inventory-api.service';
import {NotificationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {InvPlanning} from '../../models/inv-planning.model';
import {ItemQuantity} from '../../models/item.quantity.model';
import {InvItemLocation} from '../../models/inv-item-location.model';

@Component({
  selector: 'lc-inv-rec-details-notes',
  templateUrl: './inv-rec-details-notes.component.html',
  styles: [
  ]
})
export class InvRecDetailsNotesComponent implements OnInit, OnDestroy {
  public collapsed: boolean = false;
  public myNotesAreLoading: boolean = false;
  public hasNotesEditPermission: boolean;
  public savingInventoryRecordNote: boolean = false;
  @ViewChild('notesComponent', {static: true})
  public notesComponent: LcNotesComponent;
  protected destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              public inventoryService: InventoryService,
              private inventoryApiService: InventoryApiService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.hasNotesEditPermission = true;
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public saveNote (note: Note): void {
    this.savingInventoryRecordNote = true;
    this.inventoryApiService.saveInventoryRecordNote(this.inventoryService.selectedInventoryRecord.id, note).pipe(
      tap(() => {
        this.savingInventoryRecordNote = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((result: InvRecord) => {
      this.inventoryService.selectedInventoryRecord.notes = result.notes;
      this.inventoryService.setSelectedInventoryRecord(this.inventoryService.selectedInventoryRecord);
      this.notificationService.successMsg('The Note has been saved');
      this.notesComponent.updateNotes(this.inventoryService.selectedInventoryRecord.notes);
      this.inventoryService.refreshInventoryRecordsSearchDataRequired$.next(true);
    });
  }

  public removeNote (noteToBeDeleted: Note): void {
    this.savingInventoryRecordNote = true;
    this.inventoryApiService.removeInventoryRecordNote(this.inventoryService.selectedInventoryRecord.id, noteToBeDeleted.noteId).pipe(
      tap(() => {
        this.savingInventoryRecordNote = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((result) => {
      this.inventoryService.selectedInventoryRecord.notes = result.notes;
      this.inventoryService.setSelectedInventoryRecord(this.inventoryService.selectedInventoryRecord);
      this.notificationService.successMsg('The Note has been deleted');
      let newNotes: Note[] = this.inventoryService.selectedInventoryRecord.notes;
      if ((newNotes === null) || (typeof (newNotes) === 'undefined')) {
        newNotes = [];
      }
      this.notesComponent.updateNotes(newNotes);
    });
  }

}
