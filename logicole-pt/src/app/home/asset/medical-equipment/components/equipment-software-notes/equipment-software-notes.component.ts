import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {Subject} from 'rxjs';
import {LcNotesComponent} from '@lc-common-components';
import {PermissionService} from '../../../../../services/permission.service';
import {NotificationService} from '@lc-services/*';
import {MedicalEquipmentService} from '../../services/medical-equipment.service';
import {ElementMedicalEquipmentConstants} from '../../constants/element-medical-equipment.constants';
import {Note} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-equipment-software-notes',
  templateUrl: './equipment-software-notes.component.html',
  styleUrls: []
})
export class EquipmentSoftwareNotesComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public collapsed: boolean = false;
  public isNotesEditable: boolean = true;
  public isNotesLoading: boolean = false;

  @ViewChild('equipmentSoftwareNotesComponent')
  public equipmentSoftwareNotesComponent: LcNotesComponent;

  constructor(private permissionService: PermissionService,
              public notificationService: NotificationService,
              public medicalEquipmentService: MedicalEquipmentService) { }

  public ngOnInit() {
    this.isNotesEditable = this.permissionService.checkElements(ElementMedicalEquipmentConstants.MEDICAL_EQUIPMENT_SOFTWARE_EDIT);
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public addEquipmentSoftwareNote(note: Note): void {
    this.medicalEquipmentService.addEquipmentSoftwareNote(this.medicalEquipmentService.selectedSoftware.id, note).pipe(
      takeUntil(this.destroy$)
    ).subscribe((record) => {
      this.medicalEquipmentService.selectedSoftware.notes = record.notes;
      this.equipmentSoftwareNotesComponent.updateNotes(record.notes);
      this.notificationService.successMsg('Note added successfully');
    });
  }

  public refreshNotes(): void {
    this.medicalEquipmentService.getEquipmentSoftwareById(this.medicalEquipmentService.selectedSoftware.id).pipe(
      takeUntil(this.destroy$))
      .subscribe((record) => {
        this.medicalEquipmentService.selectedSoftware.notes = record.notes;
        this.equipmentSoftwareNotesComponent.updateNotes(record.notes);
      });
  }

  public removeEquipmentSoftwareNote(noteToBeDeleted: Note): void {
    this.medicalEquipmentService.removeEquipmentSoftwareNote(this.medicalEquipmentService.selectedSoftware.id, noteToBeDeleted).pipe(
      takeUntil(this.destroy$))
      .subscribe((record) => {
        this.medicalEquipmentService.selectedSoftware.notes = record.notes;
        this.equipmentSoftwareNotesComponent.updateNotes(record.notes);
        this.notificationService.successMsg('Note removed successfully');
      });
  }

  public saveEquipmentSoftwareNote(note: Note): void {
    this.medicalEquipmentService.saveEquipmentSoftwareNote(this.medicalEquipmentService.selectedSoftware.id, note).pipe(
      takeUntil(this.destroy$))
      .subscribe((record) => {
        this.medicalEquipmentService.selectedSoftware.notes = record.notes;
        this.equipmentSoftwareNotesComponent.updateNotes(record.notes);
        this.notificationService.successMsg('Note saved successfully');
      });
  }

}
