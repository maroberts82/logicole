import {Component, OnInit} from '@angular/core';
import {Note} from '@lc-app-models';
import {takeUntil} from 'rxjs/operators';
import {NotificationService} from '@lc-services/*';
import {PermissionService} from '../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {BaseTechnicianComponent} from '../base-technician/base-technician.component';
import {Technician} from '@lc-maintenance-technician-models';
import {TechnicianApiService} from '../../services/technician-api.service';

@Component({
  selector: 'lc-technician-notes-tab-content',
  templateUrl: './technician-notes-tab-content.component.html'
})
export class TechnicianNotesTabContentComponent extends BaseTechnicianComponent<Technician> implements OnInit {
  public hasNotesAddPermission: boolean = false;

  constructor(private notificationService: NotificationService,
              private permissionService: PermissionService,
              private technicianApiService: TechnicianApiService) {
    super();
  }

  public ngOnInit(): void {
    this.hasNotesAddPermission = this.permissionService.checkElements(ElementConstants.MAINTENANCE_TECHNICIAN_NOTES_ADD);
  }

  public onAddNote(note: Note): void {
    this.technicianApiService.addNote(this.technician.id, note).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.technician.notes = response.notes;
      this.notificationService.successMsg('Note added successfully');
    });
  }

  public onSaveNote(note: Note): void {
    this.technicianApiService.saveNote(this.technician.id, note).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.technician.notes = response.notes;
      this.notificationService.successMsg('Note saved successfully');
    });
  }

  public onRemoveNote(note: Note): void {
    this.technicianApiService.removeNote(this.technician.id, note).pipe(
      takeUntil(this.destroy$)
    ).subscribe((response) => {
      this.technician.notes = response.notes;
      this.notificationService.successMsg('Note removed successfully');
    });
  }

}
