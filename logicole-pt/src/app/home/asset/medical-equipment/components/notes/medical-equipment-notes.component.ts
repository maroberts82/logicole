import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {ElementConstants} from '@lc-constants/*';
import {MedicalEquipmentService} from '../../services/medical-equipment.service';
import {Note} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {PermissionService} from '../../../../../services/permission.service';
import {NotificationService} from '@lc-services/*';
import {Subject} from 'rxjs';
import {MedicalEquipmentApiService} from '../../services/medical-equipment-api.service';
import {LcNotesComponent} from '@lc-common-components';

@Component({
  selector: 'lc-medical-equipment-notes',
  templateUrl: './medical-equipment-notes.component.html'
})
export class MedicalEquipmentNotesComponent implements OnInit, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  public collapsed: boolean = false;
  public isMENotesEditable: boolean = true;
  public isMENotesLoading: boolean = false;

  @ViewChild('medicalEquipmentNotesComponent')
  public medicalEquipmentNotesComponent: LcNotesComponent;

  constructor(private permissionService: PermissionService,
              public notificationService: NotificationService,
              public medicalEquipmentApiService: MedicalEquipmentApiService,
              public medicalEquipmentService: MedicalEquipmentService) { }

  public ngOnInit() {
    this.isMENotesEditable = this.permissionService.checkElements(ElementConstants.ASSET_MANAGEMENT_EDIT_RPE);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addEquipmentNote(note: Note): void {
    this.medicalEquipmentApiService.addEquipmentNote(this.medicalEquipmentService.selectedEquipment.id, note).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.medicalEquipmentService.selectedEquipment.notes = response.notes;
      this.notificationService.successMsg('Note added successfully');
    });
  }

  public refreshNotes(): void {
    this.medicalEquipmentApiService.getEquipmentRecordById(this.medicalEquipmentService.selectedEquipment.id).pipe(
      takeUntil(this.destroy$))
      .subscribe((equipment) => {
        this.medicalEquipmentService.selectedEquipment.notes = equipment.notes;
      });
  }

  public removeEquipmentNote(noteToBeDeleted: Note): void {
    this.medicalEquipmentApiService.removeEquipmentNote(this.medicalEquipmentService.selectedEquipment.id, noteToBeDeleted).pipe(
      takeUntil(this.destroy$))
      .subscribe((equipment) => {
        this.medicalEquipmentNotesComponent.updateNotes(equipment.notes);
        this.notificationService.successMsg('Note removed successfully');
      });
  }

  public saveEquipmentNote(note: Note): void {
    this.medicalEquipmentApiService.saveEquipmentNote(this.medicalEquipmentService.selectedEquipment.id, note).pipe(
      takeUntil(this.destroy$))
      .subscribe((equipment) => {
        this.medicalEquipmentService.selectedEquipment.notes = equipment.notes;
        this.notificationService.successMsg('Note saved successfully');
      });
  }
}
