import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {LcNotesComponent} from '@lc-common-components';
import {PermissionService} from '../../../../../../services/permission.service';
import {NotificationService} from '@lc-services/*';
import {MedicalEquipmentApiService} from '../../../services/medical-equipment-api.service';
import {MedicalEquipmentService} from '../../../services/medical-equipment.service';
import {ElementConstants} from '@lc-constants/*';
import {Note} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-medical-equipment-loan-notes',
  templateUrl: './medical-equipment-loan-notes.component.html',
  styleUrls: []
})
export class MedicalEquipmentLoanNotesComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public collapsed: boolean = false;
  public isMELoanNotesEditable: boolean = true;
  public isMELoanNotesLoading: boolean = false;

  @ViewChild('meLoanNotesComponent') public meLoanNotesComponent: LcNotesComponent;

  constructor(private permissionService: PermissionService,
              public notificationService: NotificationService,
              public medicalEquipmentApiService: MedicalEquipmentApiService,
              public medicalEquipmentService: MedicalEquipmentService) { }

  public ngOnInit() {
    this.isMELoanNotesEditable = this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT_EDIT_RPE);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addMedicalEquipmentAssetLoanNote(note: Note): void {
    this.medicalEquipmentApiService.addMedicalEquipmentAssetLoanNote(this.medicalEquipmentService.selectedMELoan.id, note).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.medicalEquipmentService.selectedMELoan.notes = response.notes;
      this.notificationService.successMsg('Note added successfully');
    });
  }

  public refreshNotes(): void {
    this.medicalEquipmentApiService.getMedicalEquipmentAssetLoanRecordById(this.medicalEquipmentService.selectedMELoan.id).pipe(
      takeUntil(this.destroy$))
      .subscribe((loan) => {
        this.medicalEquipmentService.selectedMELoan.notes = loan.notes;
      });
  }

  public removeMedicalEquipmentAssetLoanNote(noteToBeDeleted: Note): void {
    this.medicalEquipmentApiService.removeMedicalEquipmentAssetLoanNote(this.medicalEquipmentService.selectedMELoan.id, noteToBeDeleted).pipe(
      takeUntil(this.destroy$))
      .subscribe((equipment) => {
        this.meLoanNotesComponent.updateNotes(equipment.notes);
        this.notificationService.successMsg('Note removed successfully');
      });
  }

  public saveMedicalEquipmentAssetLoanNote(note: Note): void {
    this.medicalEquipmentApiService.saveMedicalEquipmentAssetLoanNote(this.medicalEquipmentService.selectedMELoan.id, note).pipe(
      takeUntil(this.destroy$))
      .subscribe((equipment) => {
        this.medicalEquipmentService.selectedMELoan.notes = equipment.notes;
        this.notificationService.successMsg('Note saved successfully');
      });
  }
}
