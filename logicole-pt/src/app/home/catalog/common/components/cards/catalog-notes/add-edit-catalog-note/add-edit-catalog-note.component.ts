import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {LoggerService, LoginService, NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../../../../services/permission.service';
import {ExpandCollapseEditService} from '../../../form-controls/lc-expand-collapse-with-edit/services/expand-collapse-edit.service';
import {UtilService} from '../../../../../../../services/util.service';
import {CatalogNote} from '../../../../../models/catalog-note.model';
import {CatalogNotesService} from '../../../../../catalog-management/services/catalog-notes.service';
import {ItemNotesService} from '../../../../../item-management/services/item-notes.service';


@Component({
  selector: 'lc-add-edit-catalog-note',
  templateUrl: './add-edit-catalog-note.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class AddEditCatalogNoteComponent implements OnInit, OnChanges, OnDestroy {
  public note: CatalogNote = new CatalogNote();

  @Input() public selectedNote: CatalogNote;
  @Input() public pageDisplayMode: string = 'item';
  @Input() public isReadOnly: boolean;
  @Input() public associatedRecordId: string;
  @Output() public cancelButtonClicked: EventEmitter<string> = new EventEmitter<string>();
  public labels: any = {};
  public showEditButton: boolean = false;
  public showSaveCancelButtons: boolean = false;
  public hasEditPrivileges: boolean = false;
  public isABIItem: boolean = false;
  public isAdd: boolean = true;

  private destroy$: Subject<boolean> = new Subject<boolean>();


  constructor(
    protected permissionService: PermissionService,
    private utilService: UtilService,
    public catalogNotesService: CatalogNotesService,
    public itemNotesService: ItemNotesService,
    public expandCollapseEditService: ExpandCollapseEditService,
    public notificationService: NotificationService,
    public loginService: LoginService,
    private loggerService: LoggerService,
  ) {

  }

  public ngOnInit() {
    this.showEditButton = false;
    this.isABIItem = false;
    this.hasEditPrivileges = false;
  }


  public ngOnChanges(changes: SimpleChanges): void {
    if (changes['selectedNote']) {
      const change = changes['selectedNote'];
      if (change && !this.utilService.isNullOrUndefined(this.note)) {
        this.onNoteChanged();
        this.loggerService.debug('after catalog changed, showEditButton is ' + this.showEditButton);
      }
    }
  }

  private onNoteChanged(): void {
    this.showEditButton = this.determineShowEditButtonState();
    this.note =  this.utilService.deepCopy(this.selectedNote);
    if (this.note.id){
      this.isAdd = false;
    } else {
      this.isAdd = true;
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onEditButtonClicked(): void {
    this.enableEditMode();
  }

  private enableEditMode(): void {
    this.showEditButton = false;
    this.showSaveCancelButtons = true;
    if (this.hasEditPrivileges) {
      this.isReadOnly = false;
    }
  }

  public onSaveButtonClicked(): void {
    if (this.utilService.isStringNullOrEmpty(this.note.noteText.trim())) {
      this.notificationService.errorMsg("Note Text is required");
    } else {
      switch (this.pageDisplayMode) {
        case 'item':
          this.onSaveItem();
          break;
        case 'catalog':
          this.onSaveCatalog();
          break;
      }
    }
  }

  public onSaveItem(): void {
    this.generateNote();
    if (this.isAdd) {
      this.itemNotesService.addNote(this.note)
        .pipe(
          takeUntil(this.destroy$))
        .subscribe(result => {
            this.onCancelButtonClicked();
            this.notificationService.successMsg('Note added');
          },
          error => {
            this.notificationService.errorMsg('Error attempting to add note');
          });
    } else {
      this.itemNotesService.updateNote(this.note)
        .pipe(
          takeUntil(this.destroy$))
        .subscribe(result => {
            this.onCancelButtonClicked();
            this.notificationService.successMsg('Note updated');
          },
          error => {
            this.notificationService.errorMsg('Error attempting to update note');
          });
    }
  }

  public onSaveCatalog(): void {
    this.generateNote();
    if (this.isAdd) {
    this.catalogNotesService.addNote(this.note)
      .pipe(
        takeUntil(this.destroy$))
      .subscribe(result => {
          this.onCancelButtonClicked();
          this.notificationService.successMsg('Note added');
        },
        error => {
          this.notificationService.errorMsg('Error attempting to add note');
        });
    } else {
      this.catalogNotesService.updateNote(this.note)
        .pipe(
          takeUntil(this.destroy$))
        .subscribe(result => {
            this.onCancelButtonClicked();
            this.notificationService.successMsg('Note updated');
          },
          error => {
            this.notificationService.errorMsg('Error attempting to update note');
          });
    }
  }


  public onCancelButtonClicked(): void {
    this.cancelButtonClicked.emit();
  }

  private determineShowEditButtonState(): boolean {
    let showEditButton: boolean = false;
    if (this.isReadOnly) {
      showEditButton = this.hasEditPrivileges;
    }
    this.loggerService.debug('isReadonly is ' + this.isReadOnly + ' and hasEditPrivileges is ' + this.hasEditPrivileges);
    return showEditButton;
  }

  public generateNote(){
    this.note.noteText = this.note.noteText.trim();
    this.note.associatedRecordId = this.associatedRecordId;
    if (this.utilService.isNullOrEmpty(this.note.dateCreated)){
      this.note.dateCreated = new Date();
    }
    this.note.dateModified = new Date();
    this.note.firstName = this.loginService.getCurrentUser().profile.firstName;
    this.note.lastName = this.loginService.getCurrentUser().profile.lastName;
    this.note.userId = this.loginService.getCurrentUser().profile.id;

  }
}
