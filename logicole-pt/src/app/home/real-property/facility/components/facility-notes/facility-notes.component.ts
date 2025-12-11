import {Component, OnInit, ViewChild} from '@angular/core';
import {FacilityService} from '../../../services/facility.service';
import {LoggerService} from '@lc-services/*';
import {Note} from '@lc-app-models';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../services/permission.service';
import {LcNotesComponent} from '@lc-common-components';

@Component({
  selector: 'lc-facility-notes',
  templateUrl: './facility-notes.component.html',
  styles: []
})
export class FacilityNotesComponent implements OnInit {

  public collapsed: boolean = false;
  public myNotesAreLoading: boolean = false;
  public hasFacilityNotesEditPermission: boolean;
  @ViewChild('notesComponent', { static: true })
  public notesComponent: LcNotesComponent;

  constructor(private logger: LoggerService,
              private permissionService: PermissionService,
              public facilityService: FacilityService) {
  }

  public ngOnInit() {
    this.hasFacilityNotesEditPermission = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_NOTES_EDIT);
  }

  public saveNote(note: Note): void {
    this.facilityService.saveFacilityNote(this.facilityService.selectedFacility.id, note).subscribe((facility) => {
      this.facilityService.setSelectedFacility(facility);
      this.notesComponent.updateNotes(facility.notes);
      // show the category code in classification details.
      this.facilityService.determineRetrievedCategoryCode(this.facilityService.selectedFacility.categoryCodeId);
      this.facilityService.determineRetrievedRpaDesignCategoryCode(this.facilityService.selectedFacility.rpaDesignCategoryId);

    });
  }

  public removeNote(noteToBeDeleted: Note): void {
    this.facilityService.deleteFacilityNote(this.facilityService.selectedFacility.id, noteToBeDeleted.noteId).subscribe((facility) => {
      this.facilityService.setSelectedFacility(facility);
      this.notesComponent.updateNotes(facility.notes);
      // show the category code in classification details.
      this.facilityService.determineRetrievedCategoryCode(this.facilityService.selectedFacility.categoryCodeId);
      this.facilityService.determineRetrievedRpaDesignCategoryCode(this.facilityService.selectedFacility.rpaDesignCategoryId);

    });
  }
}

