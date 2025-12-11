import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {ElementCustodianConstants} from '../../constants/element-custodian.constants';
import {PermissionService} from '../../../../../services/permission.service';
import {CustodianService} from '../../services/custodian.service';
import {Note} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {LcNotes2Component} from '@lc-common-components';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-custodian-notes',
  templateUrl: './custodian-notes.component.html',
  styleUrls: []
})
export class CustodianNotesComponent implements OnInit , OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('custodianNotesComponent')
  public custodianNotesComponent: LcNotes2Component;

  public isNotesEditable: boolean = true;
  public isNotesLoading: boolean = false;

  constructor(private permissionService: PermissionService,
              public custodianService: CustodianService,
              private notificationService: NotificationService) { }

  public ngOnInit(): void {
    this.isNotesEditable = this.permissionService.checkElements(ElementCustodianConstants.ASSET_CUSTODIAN_EDIT);
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public refreshNotes(): void {
    this.custodianService.getCustodianRecordById(this.custodianService.currentCustodianRecord.id).pipe(
      takeUntil(this.destroy$))
      .subscribe((response) => {
        this.custodianService.currentCustodianRecord.notes = response.notes;
      });
  }

  public removeCustodianNote(noteToBeDeleted: Note): void {
    this.custodianService.removeCustodianNote(this.custodianService.currentCustodianRecord.id, noteToBeDeleted).pipe(
      takeUntil(this.destroy$))
      .subscribe((response) => {
        this.custodianNotesComponent.updateNotes(response.notes);
        this.notificationService.successMsg('Note removed successfully');
      });
  }

  public saveCustodianNote(note: Note): void {
    this.custodianService.saveCustodianNote(this.custodianService.currentCustodianRecord.id, note).pipe(
      takeUntil(this.destroy$))
      .subscribe((response) => {
        this.custodianService.currentCustodianRecord.notes = response.notes;
        this.notificationService.successMsg('Note saved successfully');
      });
  }
}
