import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LcNotesComponent} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {Note} from '@lc-app-models';
import {takeUntil, tap} from 'rxjs/operators';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {PickList} from '../../models/pick-list.model';
import {InventoryService} from '../../../inventory/services/inventory.service';
import {InventoryApiService} from '../../../inventory/services/inventory-api.service';

@Component({
  selector: 'lc-picklist-notes',
  templateUrl: './picklist-notes.component.html',
  styles: [
  ]
})
export class PicklistNotesComponent implements OnInit, OnDestroy {
  public collapsed: boolean = false;
  public myNotesAreLoading: boolean = false;
  public hasNotesEditPermission: boolean;
  public savingPicklistRecordNote: boolean = false;
  @ViewChild('notesComponent', {static: true})
  public notesComponent: LcNotesComponent;
  protected destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private inventoryApiService: InventoryApiService,
              public inventoryService: InventoryService,
              private navigationService: StateNavigationService,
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
    this.savingPicklistRecordNote = true;
    this.inventoryApiService.savePicklistNote(this.inventoryService.selectedPicklist.id, note).pipe(
      tap(() => {
        this.savingPicklistRecordNote = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((result: PickList) => {
      this.inventoryService.selectedPicklist.notes = result.notes;
      this.inventoryService.setPicklist(this.inventoryService.selectedPicklist);
      this.notificationService.successMsg('The Note has been saved');
      this.notesComponent.updateNotes(this.inventoryService.selectedPicklist.notes);
      this.inventoryService.refreshPicklistDataRequired$.next(true);
    });
  }

  public removeNote (noteToBeDeleted: Note): void {
    this.savingPicklistRecordNote = true;
    this.inventoryApiService.removePicklistNote(this.inventoryService.selectedPicklist.id, noteToBeDeleted.noteId).pipe(
      tap(() => {
        this.savingPicklistRecordNote = false;
      }),
      takeUntil(this.destroy$)
    ).subscribe((result) => {
      this.inventoryService.selectedPicklist.notes = result.notes;
      this.inventoryService.setPicklist(this.inventoryService.selectedPicklist);
      this.notificationService.successMsg('The Note has been deleted');
      let newNotes: Note[] = this.inventoryService.selectedPicklist.notes;
      if ((newNotes === null) || (typeof (newNotes) === 'undefined')) {
        newNotes = [];
      }
      this.notesComponent.updateNotes(newNotes);
    });
  }

  public goBack(): void {
    this.navigationService.back();
  }

}
