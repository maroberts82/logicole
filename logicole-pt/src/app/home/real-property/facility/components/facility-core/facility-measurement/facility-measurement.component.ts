import {Component, Input, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {FacilityService} from '../../../../services/facility.service';
import {FacilityMeasurement} from '../../../../models/facility-measurement.model';
import {MeasurementTypeRef} from '../../../../models/measurement-type-ref.model';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {Subscription} from 'rxjs';
import {PermissionService} from '../../../../../../services/permission.service';
import {ElementConstants} from '@lc-constants/*';
import {MeasurementUnit} from '../../../../models/measurement-unit.model';
import {NgForm} from '@angular/forms';

@Component({
  selector: 'lc-facility-measurement',
  templateUrl: './facility-measurement.component.html',
  styles: []
})
export class FacilityMeasurementComponent implements OnInit, OnDestroy {

  @Input() public newFacility: boolean = false;

  @ViewChild('editFacilityMeasurementForm', {static: false}) public editFacilityMeasurementForm: NgForm;

  public collapsed: boolean = false;
  public editingMeasurement: boolean = false;

  public categoryCodeChanged: boolean = false;

  public editMeasurementsAfterCategoryCodeChangeSubscription: Subscription;
  public cancelMeasurementEditAfterCategoryCodeChangeSubscription: Subscription;
  public validateMeasurementsAfterCategoryCodeChangeSubscription: Subscription;
  public saveMeasurementsAfterCategoryCodeChangeSubscription: Subscription;

  public canEdit: boolean = false;

  constructor(public facilityService: FacilityService,
              public utilService: UtilService,
              private permissionService: PermissionService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.canEdit = this.permissionService.checkElements(ElementConstants.REAL_PROPERTY_FACILITY_MEASUREMENT_EDIT);
    this.editMeasurementsAfterCategoryCodeChangeSubscription = this.facilityService.editMeasurementsAfterCategoryCodeChange$.subscribe(nudge => {
      this.categoryCodeChanged = true;
      this.editFacilityMeasurements();
    });

    this.cancelMeasurementEditAfterCategoryCodeChangeSubscription = this.facilityService.cancelMeasurementEditAfterCategoryCodeChange$.subscribe(nudge => {
      // if a user is in the middle of a category code change in the classification component
      // and the user clicks the classification edit cancel button also cancel the
      // measurement edit session
      if (this.categoryCodeChanged) {
        this.cancelFacilityMeasurementEdit();
      }
    });

    this.validateMeasurementsAfterCategoryCodeChangeSubscription = this.facilityService.validateMeasurementsAfterCategoryCodeChange$.subscribe(nudge => {
      // if a user is in the middle of a category code change in the classification component
      // and the user clicks the classification edit save button, need to validate the
      // measurements before saving them
      if (this.categoryCodeChanged) {
        this.facilityService.measurementsValidatedAfterCategoryCodeChange = this.isValid();
      }
    });

    this.saveMeasurementsAfterCategoryCodeChangeSubscription = this.facilityService.saveMeasurementsAfterCategoryCodeChange$.subscribe(nudge => {
      // if a user is in the middle of a category code change in the classification component
      // and the user clicks the classification edit save button, need to validate the
      // measurements before saving them
      if (this.categoryCodeChanged) {
        this.save();
      }
    });

    this.categoryCodeChanged = false;
    this.facilityService.measurementsValidatedAfterCategoryCodeChange = false;

    this.setEditing(false);
    this.facilityService.loadMeasurementTypes();
    this.facilityService.loadMeasurementUnits();
    if (this.newFacility) {
      this.facilityService.checkForPrimaryMeasurement();
    }
  }

  public ngOnDestroy() {
    // prevent memory leak when component is destroyed
    this.editMeasurementsAfterCategoryCodeChangeSubscription.unsubscribe();
    this.cancelMeasurementEditAfterCategoryCodeChangeSubscription.unsubscribe();
    this.validateMeasurementsAfterCategoryCodeChangeSubscription.unsubscribe();
    this.saveMeasurementsAfterCategoryCodeChangeSubscription.unsubscribe();
  }

  public addFacilityMeasurement(): void {
    // DSE-4698 when New is clicked always make sure section is shown
    this.collapsed = false;

    if (!this.facilityService.facilityMeasurementEdit) {
      this.facilityService.facilityMeasurementEdit = [];
    }

    const facilityMeasurement: FacilityMeasurement = new FacilityMeasurement();
    facilityMeasurement.facilityRef.id = this.facilityService.selectedFacility.id;
    facilityMeasurement.facilityRef.name = this.facilityService.selectedFacility.name;
    facilityMeasurement.facilityRef.facilityNumber = this.facilityService.selectedFacility.facilityNumber;
    facilityMeasurement.facilityRef.siteDodaac =
      this.utilService.isNullOrEmpty(this.facilityService.selectedFacility.siteDodaac) ? '' : this.facilityService.selectedFacility.siteDodaac;

    if (this.newFacility) { // a new facility
      if (this.facilityService.fullCategoryCode.associatedMeasurementUnits.length > 0) {
        facilityMeasurement.uomCode = this.facilityService.fullCategoryCode.associatedMeasurementUnits[0].code;
      }
    } else {  // an existing facility
      if (this.categoryCodeChanged) {
        // the user has changed the category code in the classification component after selecting the facility from the management view
        if (this.facilityService.fullCategoryCode.associatedMeasurementUnits.length > 0) {
          facilityMeasurement.uomCode = this.facilityService.fullCategoryCode.associatedMeasurementUnits[0].code;
        }
      } else {
        // the user has not changed the category code since selecting the facility from the management view
        if (this.facilityService.selectedFacility.retrievedCategoryCode.associatedMeasurementUnits.length > 0) {
          facilityMeasurement.uomCode = this.facilityService.selectedFacility.retrievedCategoryCode.associatedMeasurementUnits[0].code;
        }
      }
    }

    this.facilityService.facilityMeasurementEdit.push(facilityMeasurement);
    this.facilityService.checkForPrimaryMeasurement();
  }

  public cancelFacilityMeasurementEdit(): void {
    this.setEditing(false);
    this.categoryCodeChanged = false;
    this.facilityService.facilityMeasurementEdit = [];
    this.facilityService.checkForPrimaryMeasurement();
  }

  public compareRefById(ref1: any, ref2: any) {
    return ref1 && ref2 ? ref1.id === ref2.id : ref1 === ref2;
  }

  public createFacilityMeasurement(facilityMeasurement: FacilityMeasurement) {
    delete facilityMeasurement.isMarkedForDelete;
    this.facilityService.addFacilityMeasurement(this.newFacility, facilityMeasurement).subscribe(updatedFacilityMeasurement => {
      this.refreshFacilityServiceFacilityMeasurements();
    });
  }

  public deleteFacilityMeasurement(id: string) {
    this.facilityService.deleteFacilityMeasurement(id).subscribe(result => {
      if (result === true) {
        this.refreshFacilityServiceFacilityMeasurements();
      }
    });
  }

  public editFacilityMeasurements(): void {
    // DSE-4698 when edit is clicked always make sure section is shown
    this.collapsed = false;

    this.facilityService.facilityMeasurementEdit = [];
    for (const measurement of this.facilityService.currentFacilityMeasurements) {
      this.facilityService.facilityMeasurementEdit.push(new FacilityMeasurement(measurement));
    }
    this.facilityService.checkForPrimaryMeasurement();
    this.setEditing(true);
  }

  public getFacilityMeasurementEdit() {
    return this.facilityService.facilityMeasurementEdit;
  }

  public isDifferencesWithRpim() {
    let isDifference = false;
    if (this.facilityService.rpimAsset) {
      if (this.isDifferenceWithRpimTotalUnitOfMeasure()) {
        isDifference = true;
      }
    }
    return isDifference;
  }

  public isDifferenceWithRpimTotalUnitOfMeasure() {
    let isDifference = false;
    if (this.facilityService.rpimAsset && this.facilityService.rpimAsset.rpaTotalUnitOfMeasureQuantity) {
      if (this.facilityService.doesRpirDataContainError(this.facilityService.rpimAsset.rpaTotalUnitOfMeasureQuantity) ||
        this.facilityService.doesRpirDataContainError(this.facilityService.rpimAsset.rpaTotalUnitOfMeasureCode)) {
        isDifference = true;
      } else {
        isDifference = true;
        for (let i = 0; i < this.facilityService.currentFacilityMeasurements.length; i++) {
          if (this.facilityService.currentFacilityMeasurements[i].value === Number(this.facilityService.rpimAsset.rpaTotalUnitOfMeasureQuantity) &&
            this.facilityService.currentFacilityMeasurements[i].uomCode === this.facilityService.rpimAsset.rpaTotalUnitOfMeasureCode) {
            isDifference = false;
            break;
          }
        }
      }
    }
    return isDifference;
  }

  public isValid(): boolean {
    if (this.editFacilityMeasurementForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.editFacilityMeasurementForm));
      return false;
    }
    let valid: boolean = true;

    this.facilityService.checkForPrimaryMeasurement();
    if (!this.facilityService.primaryMeasurementExists) {
      valid = false;
      this.notificationService.errorMsg('A Facility must have a Primary Measurement');
    }

    for (const facilityMeasurement of this.facilityService.facilityMeasurementEdit) {
      if (facilityMeasurement.isMarkedForDelete) {
        // record is marked for deletion - so no need to validate
      } else {
        if (this.utilService.isNullOrEmpty(facilityMeasurement.measurementTypeRef.id)) {
          valid = false;
          this.notificationService.errorMsg('Missing Measurement Type');
          break;
        } else if (this.utilService.isNullOrEmpty(facilityMeasurement.value) || facilityMeasurement.value < 0) {
          valid = false;
        } else if (this.utilService.isNullOrEmpty(facilityMeasurement.uomCode)) {
          valid = false;
          this.notificationService.errorMsg('Missing Measurement Unit of Measure');
          break;
        }
      }
    }
    return valid;
  }

  public measurementTypeChanged(facilityMeasurement: FacilityMeasurement): void {
    this.facilityService.checkForPrimaryMeasurement();
    if (this.utilService.isNullOrEmpty(facilityMeasurement.measurementTypeRef)) {
      facilityMeasurement.measurementTypeRef = new MeasurementTypeRef();
    }
  }

  public measurementUnitChanged(facilityMeasurement: FacilityMeasurement, uom: MeasurementUnit): void {
    if (uom) {
      facilityMeasurement.uomCode = uom.code;
    } else {
      facilityMeasurement.uomCode = null;
    }
  }

  private refreshFacilityServiceFacilityMeasurements() {
    this.facilityService.getFacilityMeasurement(this.facilityService.selectedFacility.id).subscribe(result => {
      this.facilityService.setCurrentFacilityMeasurements(result);
    });
  }

  public removeFacilityMeasurement(index: number) {
    if (!this.utilService.isNullOrEmpty(this.facilityService.facilityMeasurementEdit[index])) {
      this.facilityService.facilityMeasurementEdit.splice(index, 1);
      this.facilityService.checkForPrimaryMeasurement();
    }
  }

  public save() {
    if (this.isValid()) {
      for (let i = 0; i < this.facilityService.facilityMeasurementEdit.length; i++) {
        if (this.facilityService.facilityMeasurementEdit[i].isMarkedForDelete) {
          if (this.utilService.isNullOrEmpty(this.facilityService.facilityMeasurementEdit[i].id)) {
            // this is a new facility measurement that has been marked for delete - so no need for BT processing
          } else {
            // this is an existing measurement - delete via BT
            this.deleteFacilityMeasurement(this.facilityService.facilityMeasurementEdit[i].id);
          }
        } else { // record is not marked for delete
          // process any newly added facilityMeasurements
          if (this.utilService.isNullOrEmpty(this.facilityService.facilityMeasurementEdit[i].id)) {

            // fill in facilityRef fields with valid values
            this.facilityService.facilityMeasurementEdit[i].facilityRef.id = this.facilityService.selectedFacility.id;
            this.facilityService.facilityMeasurementEdit[i].facilityRef.name = this.facilityService.selectedFacility.name;
            this.facilityService.facilityMeasurementEdit[i].facilityRef.facilityNumber = this.facilityService.selectedFacility.facilityNumber;
            this.facilityService.facilityMeasurementEdit[i].facilityRef.siteDodaac =
              this.utilService.isNullOrEmpty(this.facilityService.selectedFacility.siteDodaac) ? '' : this.facilityService.selectedFacility.siteDodaac;

            this.createFacilityMeasurement(this.facilityService.facilityMeasurementEdit[i]);
          } else { // the edited facilityMeasurement has an id - thus do an update
            this.updateFacilityMeasurement(this.facilityService.facilityMeasurementEdit[i]);
          }
        }
      }
      this.notificationService.successMsg('Facility Measurements saved');
      this.setEditing(false);
      this.categoryCodeChanged = false;

      // refresh Facility Summaries list
      this.facilityService.refreshFacilityManagementDataRequired$.next(true);
    }
  }

  public shouldDeleteButtonBeDisabled(facilityMeasurement: FacilityMeasurement): boolean {
    let shouldDeleteButtonBeDisabled = false;

    // if a new (not saved in db yet) record - never disable delete
    if (this.utilService.isNullOrEmpty(facilityMeasurement.id)) {
      return shouldDeleteButtonBeDisabled;
    }

    // if a previously saved non-primary measurement - never disable delete
    if (!this.utilService.isNullOrEmpty(facilityMeasurement.measurementTypeRef.name) &&
      !facilityMeasurement.measurementTypeRef.name.toLowerCase().includes('primary')) {
      return shouldDeleteButtonBeDisabled;
    }

    // dealing with the delete button associated with a previously saved primary measurement
    let primaryMeasurementCount: number = 0;
    for (let i = 0; i < this.facilityService.facilityMeasurementEdit.length; i++) {
      if (this.utilService.isNullOrEmpty(this.facilityService.facilityMeasurementEdit[i].id)) {
        // don't count new (non-saved) records
      } else if (!this.facilityService.facilityMeasurementEdit[i].isMarkedForDelete) {
        if (!this.utilService.isNullOrEmpty(this.facilityService.facilityMeasurementEdit[i].measurementTypeRef.name) &&
          this.facilityService.facilityMeasurementEdit[i].measurementTypeRef.name.toLowerCase().includes('primary')) {
          primaryMeasurementCount++;
        }
      }
    }
    if (primaryMeasurementCount < 2) {
      shouldDeleteButtonBeDisabled = true;
    }
    return shouldDeleteButtonBeDisabled;
  }

  public updateFacilityMeasurement(facilityMeasurement: FacilityMeasurement) {
    delete facilityMeasurement.isMarkedForDelete;
    this.facilityService.updateFacilityMeasurement(facilityMeasurement).subscribe(updatedFacilityMeasurement => {
      this.refreshFacilityServiceFacilityMeasurements();
    });
  }

  private setEditing(isEditing: boolean): void {
    this.editingMeasurement = isEditing;
    this.facilityService.editingAnyFacilitySection = isEditing;
  }
}
