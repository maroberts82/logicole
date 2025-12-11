import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {ManufacturerDetailsService} from '../../services/manufacturer-details.service';
import {UtilService} from '../../../../../../services/util.service';
import {ManufacturerContact} from '../../models/manufacturer-contact.model';
import {finalize, takeUntil, tap} from 'rxjs/operators';
import {Subject} from 'rxjs';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {Note} from '@lc-app-models';
import {LcNotesComponent} from '@lc-common-components';
import {AssetClassificationApiService} from '../../../services/asset-classification-api.service';
import {AssetClassificationService} from '../../../services/asset-classification.service';

@Component({
  selector: 'lc-manufacturer-poc',
  templateUrl: './manufacturer-poc.component.html'
})
export class ManufacturerPocComponent implements OnInit , OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public canEditPOC: boolean = false;
  public editIndex: number = null;
  public contactEdit: ManufacturerContact = null;

  public manufacturerContacts: Array<ManufacturerContact> = [];
  public contactTypes: Array<string> = [];
  public isLoadingContactTypes: boolean = false;

  public isEditingPoc: boolean = false;
  public editingNoteIndex: number | null = null;

  @ViewChild('notesEdit')
  public notesComponent: LcNotesComponent;

  @ViewChild('editPocInformationForm', { static: false }) public editPocInformationForm: NgForm;

  constructor(public assetClassificationApiService: AssetClassificationApiService,
              public assetClassificationService: AssetClassificationService,
              public manufacturerDetailsService: ManufacturerDetailsService,
              public utilService: UtilService,
              private notificationService: NotificationService,
              private permissionService: PermissionService) { }

  public ngOnInit(): void {
    this.getManufacturerContacts();
    this.getContactTypes();
    this.setCanEditPoc();
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private setCanEditPoc(): void {
    this.canEditPOC = this.permissionService.checkElements(ElementConstants.ASSET_MANUFACTURER_POC_EDIT)
      && this.manufacturerDetailsService.currentManufacturerRecord.isActive === true;
  }

  public getContactTypes(): void {
    this.isLoadingContactTypes = true;
    this.assetClassificationApiService.getManufacturerContactTypes().pipe(
      takeUntil(this.destroy$),
      finalize(() => this.isLoadingContactTypes = false)).subscribe(types => {
        this.contactTypes = types;
    });
  }

  public getManufacturerContacts(): void {
    this.assetClassificationApiService.getManufacturerContacts(
      this.manufacturerDetailsService.currentManufacturerRecord.id).pipe(
      takeUntil(this.destroy$)
    ).subscribe(contacts => {
      if (contacts) {
        this.manufacturerContacts = contacts;
      } else {
        this.manufacturerContacts = [];
      }
    });
  }

  public onCancelPocEdit(index: number) {
    this.isEditingPoc = false;
    this.assetClassificationService.editingAnyComponent = false;
    if (this.editIndex != null) {
      this.manufacturerContacts[index] = this.contactEdit;
      this.editIndex = null;
    } else {
      this.manufacturerContacts =
        this.manufacturerContacts.filter(contact => contact.newContact !== true);
    }
  }

  public onEditPocInformation(contact: ManufacturerContact, index: number) {
    this.assetClassificationService.editingAnyComponent = true;
    this.isEditingPoc = true;
    this.contactEdit = this.utilService.deepCopy(contact);
    this.editIndex = index;
  }

  public onSavePocInformation(index: number): void {
    if (this.editPocInformationForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editPocInformationForm));
    } else {
      this.saveManufacturerContact(index);
    }
  }

  private saveManufacturerContact(index: number): void {
    this.assetClassificationApiService.saveManufacturerContact(this.manufacturerDetailsService.currentManufacturerRecord.id, this.manufacturerContacts[index]).pipe(
      takeUntil(this.destroy$),
      finalize(() => {
        this.assetClassificationService.editingAnyComponent = false;
        this.isEditingPoc = false;
      })).subscribe(contact => {
        this.notificationService.successMsg('POC Information saved');
        this.manufacturerContacts[index] = contact;
        this.editIndex = null;
      });
  }

  public onRemoveContact(contact: ManufacturerContact): void {
    this.assetClassificationService.editingAnyComponent = true;
    this.isEditingPoc = true;
    contact.markedForDelete = true;
  }

  public onCancelRemove(contact: ManufacturerContact): void {
    this.assetClassificationService.editingAnyComponent = false;
    this.isEditingPoc = false;
    contact.markedForDelete = false;
  }

  public removeManufacturerContact(index: number): void {
    this.assetClassificationApiService.removeManufacturerContact(this.manufacturerContacts[index].id)
      .pipe(
        tap(_ => {
          this.assetClassificationService.editingAnyComponent = false;
          this.isEditingPoc = false;
        }),
        takeUntil(this.destroy$)
      )
      .subscribe(result => {
        if (result) {
          this.notificationService.successMsg('POC removed');
          this.manufacturerContacts =
            this.manufacturerContacts.filter(contact => contact.markedForDelete !== true);
        }
      });
  }

  public saveNote(contact: ManufacturerContact, noteToSave: Note): void {
    if (contact.newContact) {
      contact.notes.push(noteToSave);
      this.notesComponent.updateNotes(contact.notes);
    } else {
      this.assetClassificationApiService.saveManufacturerContactNote(contact.id, noteToSave).pipe(
        takeUntil(this.destroy$)
      ).subscribe((response) => {
        contact.notes = response.notes;
        this.notificationService.successMsg('Note saved successfully');
      });
    }
  }

  public removeNote(contact: ManufacturerContact, noteToRemove: Note): void {
    if (contact.newContact) {
      const index = contact.notes.indexOf(noteToRemove);
      contact.notes.splice(index, 1);
      this.notesComponent.updateNotes(contact.notes);
    } else {
      this.assetClassificationApiService.removeManufacturerContactNote(contact.id, noteToRemove).pipe(
        takeUntil(this.destroy$)
      ).subscribe((response) => {
        contact.notes = response.notes;
        this.notificationService.successMsg('Note removed successfully');
      });
    }
  }

  public editingNote(index: number, isEditing: boolean): void {
    this.editingNoteIndex = isEditing ? index : null;
    this.assetClassificationService.editingAnyComponent = isEditing;
  }

  public onAddContact(): void {
    const contact: ManufacturerContact = new ManufacturerContact();
    contact.newContact = true;
    this.manufacturerContacts.unshift(contact);
    this.assetClassificationService.editingAnyComponent = true;
    this.isEditingPoc = true;
  }
}
