import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {PermissionService} from '../../../../../../services/permission.service';
import {UtilService} from '../../../../../../services/util.service';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {NotificationService} from '@lc-services/*';
import {ExpandCollapseEditService} from '../../form-controls/lc-expand-collapse-with-edit/services/expand-collapse-edit.service';
import {LcDataWrapperComponent, LcDataWrapperSettings} from '@lc-common-components';
import {CatalogNotesService} from '../../../../catalog-management/services/catalog-notes.service';
import {CatalogNote} from '../../../../models/catalog-note.model';
import {ItemNotesService} from '../../../../item-management/services/item-notes.service';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-catalog-notes',
  templateUrl: './catalog-notes.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class CatalogNotesComponent implements OnInit, OnChanges, OnDestroy {
  @Input() public associatedRecordId: string;
  // 'item', 'catalog', 'abi', 'sourcing'
  @Input() public pageDisplayMode: string = 'item';
  @Input() public currentlyActive: boolean;

  public catalogNotes: CatalogNote[];
  public selectedNote: CatalogNote = new CatalogNote();
  public isLoading: boolean = false;

  public isAddNote: boolean = false;
  public isEditNote: boolean = false;

  public isDeleteDialog: boolean = false;
  public recordToDelete: CatalogNote;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public catalogNoteAddElem: string = ElementConstants.CATALOG_NOTE_ADD;
  public catalogNoteEditElem: string = ElementConstants.CATALOG_NOTE_EDIT;
  public catalogNoteDeleteElem: string = ElementConstants.CATALOG_NOTE_DELETE;

  public itemNoteAddElem: string = ElementConstants.ITEM_NOTE_ADD;
  public itemNoteEditElem: string = ElementConstants.ITEM_NOTE_EDIT;
  public itemNoteDeleteElem: string = ElementConstants.ITEM_NOTE_DELETE;

  public hasAddNotePrivileges: boolean = false;
  public hasEditNotePrivileges: boolean = false;
  public hasDeleteNotePrivileges: boolean = false;

  public ITEM: string = 'item';
  public CATALOG: string = 'catalog';

  @ViewChild('catalogNotesWrapper', {static: true})
  public catalogNotesWrapperComponent: LcDataWrapperComponent;
  public wrapperSettings: LcDataWrapperSettings = {
    id: 'catalogNotesWrapper',
    title: 'Notes',
    headerButtons: [],
    dataFields: [
      {label: 'Last Changed Date', name: 'dateModified', sortable: true, filterable: true, exportable: true},
      {label: 'Last Changed By', name: 'firstAndLastName', sortable: true, filterable: true, exportable: true},
      {label: 'Note Text', name: 'noteText', sortable: true, filterable: true, exportable: true},
    ],
    sortSettings: {
      sortFields: [
        {name: 'dateModified', label: 'Last Changed Date'},
        {name: 'firstAndLastName', label: 'Last Changed By'},
        {name: 'noteText', label: 'Note Text'},
      ],
      sortDirection: '-',
      defaultSortField: 'dateModified'
    },
    exportSettings: {
      generateHeaders: false,
      fileName: 'catalogNotes',
      columns: [
        {fieldName: 'dateModified', header: 'Last Changed Date'},
        {fieldName: 'firstAndLastName', header: 'Last Changed By'},
        {fieldName: 'noteText', header: 'Note Text'},
      ]
    },
    paginationSettings: {
      itemsPerPage: 25
    },
    showRefresh: true
  };

  constructor(
    protected permissionService: PermissionService,
    public utilService: UtilService,
    public itemNotesService: ItemNotesService,
    public catalogNotesService: CatalogNotesService,
    public notificationService: NotificationService,
    public expandCollapseEditService: ExpandCollapseEditService,
  ) {

  }

  public ngOnInit() {
    this.checkPrivileges();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes['currentlyActive']) {
      const change = changes['currentlyActive'];
      if (change && this.currentlyActive === true) {
        if (!this.utilService.isNullOrUndefined(this.associatedRecordId)){
          this.getCatalogNoteRecords();
        }
      }
    }
  }

  private checkPrivileges(){
    this.hasAddNotePrivileges = (this.pageDisplayMode === this.ITEM    && this.permissionService.checkElements(this.itemNoteAddElem))
      || (this.pageDisplayMode === this.CATALOG && this.permissionService.checkElements(this.catalogNoteAddElem));
    this.hasEditNotePrivileges = (this.pageDisplayMode === this.ITEM    && this.permissionService.checkElements(this.itemNoteEditElem))
      || (this.pageDisplayMode === this.CATALOG && this.permissionService.checkElements(this.catalogNoteEditElem));
    this.hasDeleteNotePrivileges = (this.pageDisplayMode === this.ITEM    && this.permissionService.checkElements(this.itemNoteDeleteElem))
      || (this.pageDisplayMode === this.CATALOG && this.permissionService.checkElements(this.catalogNoteDeleteElem));
  }

  private getCatalogNoteRecords(): void {
    this.isLoading = true;
    switch (this.pageDisplayMode){
      case 'item':
        this.itemNotesService.getNotesByAssociatedRecordId(this.associatedRecordId)
          .pipe(
            takeUntil(this.destroy$))
          .subscribe(result => {
            this.catalogNotes = result;
            for (let i = 0; i < this.catalogNotes.length; i++) {
              this.catalogNotes[i].firstAndLastName = this.catalogNotes[i].firstName + ' ' + this.catalogNotes[i].lastName;
            }
            this.populateDataWrapper();
            this.isLoading = false;
          });
        break;
      case 'catalog':
        this.catalogNotesService.getNotesByAssociatedRecordId(this.associatedRecordId)
          .pipe(
            takeUntil(this.destroy$))
          .subscribe(result => {
            this.catalogNotes = result;
            for (let i = 0; i < this.catalogNotes.length; i++) {
              this.catalogNotes[i].firstAndLastName = this.catalogNotes[i].firstName + ' ' + this.catalogNotes[i].lastName;
            }
            this.populateDataWrapper();
            this.isLoading = false;
          });
        break;
      default:
        break;
    }
  }

  public onRefreshClick() {
    this.getCatalogNoteRecords();
  }

  private populateDataWrapper() {
    if (!this.utilService.isNullOrUndefined(this.catalogNotesWrapperComponent)) {
      this.catalogNotesWrapperComponent.populateDataList(this.catalogNotes);
    }
  }

  public dataDisplayUpdated(data: CatalogNote[]) {
    this.catalogNotes = data.length ? data : [];
  }

  public showAddCatalogNote(){
    this.isAddNote = true;
    this.isEditNote = false;
    this.selectedNote = new CatalogNote();
  }

  public onCancelButtonClicked(){
    this.isAddNote = false;
    this.isEditNote = false;

    this.getCatalogNoteRecords();
  }

  public onEditButtonClicked(note: CatalogNote){
    this.isAddNote = false;
    this.isEditNote = true;
    this.selectedNote = note;
  }

  public onDeleteButtonClicked(note: CatalogNote) {
    this.recordToDelete = note;
    this.isDeleteDialog = true;
  }

  public onDeleteConfirmClicked(note: CatalogNote){
    this.isDeleteDialog = false;
    switch (this.pageDisplayMode){
      case 'item':
        this.itemNotesService.deleteNote(note)
          .pipe(
          takeUntil(this.destroy$))
          .subscribe(result => {
            this.onCancelButtonClicked();
              this.notificationService.successMsg('Note deleted');
          },
            error => {
              this.notificationService.errorMsg('Error attempting to delete note');
            });
        break;
      case 'catalog':
        this.catalogNotesService.deleteNote(note)
          .pipe(
            takeUntil(this.destroy$))
          .subscribe(result => {
            this.onCancelButtonClicked();
              this.notificationService.successMsg('Note deleted');
          },
            error => {
              this.notificationService.errorMsg('Error attempting to delete note');
            });
        break;
      default:
        this.notificationService.errorMsg('Delete Exception');
        break;
    }
  }

  public onDeleteCancelClicked(){
    this.recordToDelete = null;
    this.isDeleteDialog = false;
  }
}
