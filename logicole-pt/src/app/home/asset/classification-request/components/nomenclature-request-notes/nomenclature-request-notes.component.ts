import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {PermissionService} from '../../../../../services/permission.service';
import {Note} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {LcNotes2Component} from '@lc-common-components';
import {NotificationService} from '@lc-services/*';
import {ClassificationRequestApiService} from '../../services/classification-request-api.service';
import {NomenclatureRequest} from '../../models/nomenclature-request.model';
import {ClassificationRequestService} from '../../services/classification-request.service';

@Component({
  selector: 'lc-nomenclature-request-notes',
  templateUrl: './nomenclature-request-notes.component.html'
})
export class NomenclatureRequestNotesComponent implements OnInit , OnDestroy {
  @Input() public isEditDisabled: boolean = false;
  @Output() public editing: EventEmitter<string> = new EventEmitter<string>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('nomenclatureRequestNotesComponent')
  public nomenclatureRequestNotesComponent: LcNotes2Component;

  public isNotesLoading: boolean = false;

  constructor(private permissionService: PermissionService,
              public assetClassificationApiService: ClassificationRequestApiService,
              public classificationRequestService: ClassificationRequestService,
              private notificationService: NotificationService) { }

  public ngOnInit(): void {
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public refreshNotes(): void {
    this.assetClassificationApiService.getNomenclatureRequestById(this.classificationRequestService.selectedNomenclatureRequest.id).pipe(
      takeUntil(this.destroy$))
      .subscribe((response: NomenclatureRequest) => {
        this.classificationRequestService.selectedNomenclatureRequest.notes = response.notes;
      });
  }

  public editingNote(isEditing: boolean): void {
    const editNotes: string = isEditing ? 'notes' : null;
    this.editing.emit(editNotes);
  }

  public removeNomenclatureRequestNote(noteToBeDeleted: Note): void {
    this.assetClassificationApiService.removeNomenclatureRequestNote(this.classificationRequestService.selectedNomenclatureRequest.id, noteToBeDeleted).pipe(
      takeUntil(this.destroy$))
      .subscribe((response: NomenclatureRequest) => {
        this.nomenclatureRequestNotesComponent.updateNotes(response.notes);
        this.notificationService.successMsg('Note removed successfully');
      });
  }

  public saveNomenclatureRequestNote(note: Note): void {
    this.assetClassificationApiService.saveNomenclatureRequestNote(this.classificationRequestService.selectedNomenclatureRequest.id, note).pipe(
      takeUntil(this.destroy$))
      .subscribe((response) => {
        this.classificationRequestService.selectedNomenclatureRequest.notes = response.notes;
        this.notificationService.successMsg('Note saved successfully');
      });
  }
}
