import {Component, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {LcNotes2Component} from '@lc-common-components';
import {PermissionService} from '../../../../../services/permission.service';
import {ClassificationRequestApiService} from '../../services/classification-request-api.service';
import {ClassificationRequestService} from '../../services/classification-request.service';
import {NotificationService} from '@lc-services/*';
import {takeUntil} from 'rxjs/operators';
import {Note} from '@lc-app-models';
import {ManufacturerRequest} from '../../models/manufacturer-request.model';

@Component({
  selector: 'lc-manufacturer-request-notes',
  templateUrl: './manufacturer-request-notes.component.html'
})
export class ManufacturerRequestNotesComponent implements OnInit, OnDestroy {
  @Input() public editingCard: string = null;
  @Output() public editCardChange: EventEmitter<string> = new EventEmitter<string>();

  private destroy$: Subject<boolean> = new Subject<boolean>();


  @ViewChild('manufacturerRequestNotesComponent')
  public manufacturerRequestNotesComponent: LcNotes2Component;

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
    this.assetClassificationApiService.getManufacturerRequestById(this.classificationRequestService.selectedManufacturerRequest.id).pipe(
      takeUntil(this.destroy$))
      .subscribe((response: ManufacturerRequest) => {
        this.classificationRequestService.selectedManufacturerRequest.notes = response.notes;
      });
  }

  public editingNote(isEditing: boolean): void {
    const editNotes: string = isEditing ? 'notes' : null;
    this.editCardChange.emit(editNotes);
  }

  public removeManufacturerRequestNote(noteToBeDeleted: Note): void {
    this.assetClassificationApiService.removeManufacturerRequestNote(this.classificationRequestService.selectedManufacturerRequest.id, noteToBeDeleted).pipe(
      takeUntil(this.destroy$))
      .subscribe((response: ManufacturerRequest) => {
        this.manufacturerRequestNotesComponent.updateNotes(response.notes);
        this.notificationService.successMsg('Note removed successfully');
      });
  }

  public saveManufacturerRequestNote(note: Note): void {
    this.assetClassificationApiService.saveManufacturerRequestNote(this.classificationRequestService.selectedManufacturerRequest.id, note).pipe(
      takeUntil(this.destroy$))
      .subscribe((response) => {
        this.classificationRequestService.selectedManufacturerRequest.notes = response.notes;
        this.notificationService.successMsg('Note saved successfully');
      });
  }
}

