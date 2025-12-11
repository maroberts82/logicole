import {Component, EventEmitter, Input, OnChanges, OnDestroy, Output, SimpleChanges, ViewChild} from '@angular/core';
import {Project} from '../../../models/project.model';
import {ProjectService} from '../../../../services/project.service';
import {Subject} from 'rxjs';
import {UtilService} from '../../../../../../services/util.service';
import {ProjectImpactDetailsComponent} from './project-impact-details/project-impact-details.component';
import {takeUntil} from 'rxjs/operators';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {FormControl, FormGroup, ValidationErrors} from '@angular/forms';
import {ProjectImpactZonesComponent} from './project-impact-zones/project-impact-zones.component';
import {ProjectImpactOccupantsComponent} from './project-impact-occupants/project-impact-occupants.component';
import {ElementConstants} from '@lc-constants/*';
import {PermissionService} from '../../../../../../services/permission.service';

@Component({
  selector: 'lc-project-impact',
  templateUrl: './project-impact.component.html'
})
export class ProjectImpactComponent implements OnChanges, OnDestroy {
  @Input() public project: Project;
  @Input() public isEditing: boolean;
  @Output() public isEditingChanged: EventEmitter<boolean> = new EventEmitter<boolean>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  @ViewChild('projectImpactDetails', {static: true}) public projectImpactDetails: ProjectImpactDetailsComponent;
  @ViewChild('projectImpactZones', {static: true}) public projectImpactZones: ProjectImpactZonesComponent;
  @ViewChild('projectImpactOccupants', {static: true}) public projectImpactOccupants: ProjectImpactOccupantsComponent;

  public hasEditPermissions = false;
  public editingImpacts: boolean = false;

  constructor(public projectService: ProjectService,
              private notificationService: NotificationService,
              private navigationService: StateNavigationService,
              private permissionService: PermissionService,
              public utilService: UtilService) {
    this.hasEditPermissions = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_PROJECT_IMPACT_UPDATE);
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.project && !changes.project.firstChange) {
      this.refreshProjectImpact();
    }
    if (changes && changes.isEditing) {
      this.setEditing(changes.isEditing.currentValue, false);
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public setEditing(value: boolean, doEmit: boolean) {
    this.editingImpacts = value;
//   this.projectService.editingChanged$.next(value);
    if (doEmit) {
      this.isEditingChanged.emit(value);
    }
  }

  private refreshProjectImpact() {
    if (!this.utilService.isNullOrEmpty(this.project.impactList) && !this.utilService.isNullOrEmpty(this.projectService.currentImpact)) {
      if (this.project.impactList.length > 0) {
        const i = this.project.impactList.findIndex(impact => impact.id === this.projectService.currentImpact.id);
        if (i >= 0) {
          this.projectService.setCurrentImpact(this.project.impactList[i]);
        }
      }
    }
  }

  public onEdit() {
    this.setEditing(true, true);
  }

  public onSave() {
    if (
      this.projectImpactDetails.impactEditDetailsForm.valid
      && this.projectImpactZones.impactEditZonesForm.valid
      && this.projectImpactOccupants.impactEditOccupantsForm.valid
      && this.utilService.calculateDatetimeDuration(this.projectService.currentImpact.impactStartDate, this.projectService.currentImpact.impactEndDate) >= 0
    ) {

      const impactOccupantsToSave = this.projectService.currentImpact.impactOccupantList.filter(occupant => !occupant.isMarkedForDelete);
      this.projectService.currentImpact.impactOccupantList = [];
      impactOccupantsToSave.forEach(occupant => {
        this.projectService.currentImpact.impactOccupantList.push(occupant);
      });

      const impactAreasToSave = this.projectService.currentImpact.impactAreaList.filter(area => !area.isMarkedForDelete);
      this.projectService.currentImpact.impactAreaList = [];
      impactAreasToSave.forEach(area => {
        this.projectService.currentImpact.impactAreaList.push(area);
      });

      this.projectService.saveProjectImpact(this.projectService.currentImpact, this.project.id).pipe(
        takeUntil(this.destroy$)
      ).subscribe(project => {
        this.notificationService.successMsg('Impact updated successfully');
        this.projectService.currentProjectChanged$.next(project);

        this.projectService.displayImpactDetails = false;
        this.setEditing(false, true);
        this.projectService.currentImpact = null;
      });
    } else {
      let errorMessages: string[] = [];
      if (this.utilService.calculateDatetimeDuration(this.projectService.currentImpact.impactStartDate, this.projectService.currentImpact.impactEndDate) < 0) {
        errorMessages = errorMessages.concat('End Date/Time must be after Start Date/Time.');
      }
      if (!this.projectImpactDetails.impactEditDetailsForm.valid) {
        errorMessages = errorMessages.concat(this.getValidationErrors(this.projectImpactDetails.impactEditDetailsForm.form));
      }
      if (!this.projectImpactZones.impactEditZonesForm.valid) {
        errorMessages = errorMessages.concat(this.getValidationErrors(this.projectImpactZones.impactEditZonesForm.form));
      }
      if (!this.projectImpactOccupants.impactEditOccupantsForm.valid) {
        errorMessages = errorMessages.concat(this.getValidationErrors(this.projectImpactOccupants.impactEditOccupantsForm.form));
      }
      if (errorMessages.length > 0) {
        let errorMessagesFormatted: string = '<ul>';
        errorMessages.forEach(error => {
          errorMessagesFormatted += '<li>' + error + '</li>';
        });
        errorMessagesFormatted += '</ul>';
        this.notificationService.errorMsgWithHtml(errorMessagesFormatted);
      }
    }
  }

  public onCancel() {
    this.setEditing(false, true);
  }

  public onRemove() {
    this.projectService.removeProjectImpact(this.projectService.currentImpact.id, this.project.id).pipe(
      takeUntil(this.destroy$)
    ).subscribe(project => {
      this.projectService.currentProjectChanged$.next(project);
      this.notificationService.successMsg('Impact removed successfully');
      this.setEditing(false, true);
      this.projectService.displayImpactDetails = false;
    });
  }

  private getValidationErrors(formGroup: FormGroup): string[] {
    const formControls = formGroup.controls;
    let validationError: ValidationErrors = null;
    const errorMessages: string[] = [];

    if (formControls != null) {
      for (const key in formControls) {
        if (formControls.hasOwnProperty(key)) {
          const control = formControls[key];
          control.markAsTouched();
          control.updateValueAndValidity();

          if (control instanceof FormControl && control.errors != null) {
            validationError = control.errors;
            // There may be many validations, loop thru each one and find the one that has the property 'errorMsg'
            for (const validationKey of Object.keys(validationError)) {
              const errorMessage: string = validationError[validationKey].errorMsg;
              if (errorMessage) {
                if (!errorMessages.includes(errorMessage)) {
                  errorMessages.push(errorMessage);
                }
              }
            }
          }
        }
      }
    }

    return errorMessages;
  }
}
