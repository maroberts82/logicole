import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Note} from '@lc-app-models';
import {LoggerService} from '@lc-logger-service';
import {PermissionService} from '../../../../../services/permission.service';
import {AssetService} from '../../services/asset.service';
import {LcNotesComponent} from '@lc-common-components';
import {takeUntil} from 'rxjs/operators';
import {NotificationService} from '../../../../../services/core';
import {Subject} from 'rxjs';
import {ElementConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-asset-notes',
  templateUrl: './asset-notes.component.html'
})
export class AssetNotesComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public notesLoading: boolean = false;
  public notesEditable: boolean = true;

  @ViewChild('notesComponent')
  public notesComponent: LcNotesComponent;

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              public assetService: AssetService,
              public notificationService: NotificationService) { }

  public ngOnInit() {
    this.notesEditable = this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT_EDIT_RPE);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addAssetNote(note: Note): void {
    this.assetService.addAssetNote(this.assetService.selectedAsset.id, note).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.assetService.selectedAsset.notes = response.notes;
      this.notificationService.successMsg('Note added successfully');
    });
  }

  public refreshNotes(): void {
    this.assetService.getAssetRecordById(this.assetService.selectedAsset.id).pipe(
      takeUntil(this.destroy$))
      .subscribe((asset) => {
        this.assetService.selectedAsset.notes = asset.notes;
      });
  }

  public saveAssetNote(note: Note): void {
    this.assetService.saveAssetNote(this.assetService.selectedAsset.id, note).pipe(
      takeUntil(this.destroy$))
      .subscribe((asset) => {
        this.assetService.selectedAsset.notes = asset.notes;
        this.notificationService.successMsg('Note saved successfully');
    });
  }

  public removeAssetNote(noteToBeDeleted: Note): void {
    this.assetService.removeAssetNote(this.assetService.selectedAsset.id, noteToBeDeleted).pipe(
      takeUntil(this.destroy$))
      .subscribe((asset) => {
      this.notesComponent.updateNotes(asset.notes);
      this.notificationService.successMsg('Note removed successfully');
    });
  }

}
