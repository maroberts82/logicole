import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';

/*
 Description:  This component displays three mutually exclusive buttons (Delete, Marked for Delete/Undo and Remove) that are used
 in the real-property facility code when dealing with records that have a many-to-one relationship to a facility. (e.g. measurements, occupancies,
 asset reviews, permits, allocations, configurations and functions).  The Delete button is shown associated with a databased record.
 The Delete button can be disabled via a boolean input.  The Marked for Delete text and Undo button is shown when the Delete button is clicked.
 This is an intermediate step.  The record isn't actually deleted until the user clicks Save.  The Undo button allows the user to change their
 mind about the delete.  The Remove button is displayed for new (not yet databased) records.  When the Remove button is clicked the record is
 immediately removed.

 Usage: Include this component in your page, with the possible following attributes:
 <lc-delete-button-set
    [uniqueIdPrefix]="'facilityMeasurement'"
    [uniqueTextDescription]="'Facility Measurement'"
    [recordIndex]="i"
    [showMarkedForDeleteAndUndoButton]="facilityMeasurement.isMarkedForDelete"
    (undoCallback)="facilityMeasurement.isMarkedForDelete = false;checkForPrimaryMeasurement()"
    [showDeleteButton]="!facilityMeasurement.isMarkedForDelete && !utilService.isNullOrEmpty(facilityMeasurement.id)"
    [shouldDeleteButtonBeDisabled]="shouldDeleteButtonBeDisabled(facilityMeasurement)"
    (deleteCallback)="facilityMeasurement.isMarkedForDelete = true;checkForPrimaryMeasurement()"
    [showRemoveButton]="!facilityMeasurement.isMarkedForDelete && utilService.isNullOrEmpty(facilityMeasurement.id)"
    (removeCallback)="removeFacilityMeasurement(i)"
  >
  </lc-delete-button-set>

 Explained:
 <lc-delete-button-set
 [uniqueIdPrefix]                   ==> unique string used as a prefix for buttonId
 [uniqueTextDescription]            ==> unique string used in name
 [recordIndex]                      ==> the index array of the record
 [showMarkedForDeleteAndUndoButton] ==> boolean expression that indicates whether the Marked for Delete text and Undo button will be displayed
 (undoCallback)                     ==> function to be called when the user clicks the Undo button
 [showDeleteButton]                 ==> boolean expression that indicates whether the Delete button will be displayed
 [shouldDeleteButtonBeDisabled]     ==> boolean expression that indicates whether the Delete button will be disabled
 (deleteCallback)                   ==> function to be called when the user clicks the Delete button
 [showRemoveButton]                 ==> boolean expression that indicates whether the Remove button will be displayed
 (removeCallback)                   ==> function to be called when the user clicks the Remove button
 >
 </lc-delete-button-set>

 See the real-property facility code for examples of actual usage.

 */

@Component({
  selector: 'lc-delete-button-set',
  templateUrl: './lc-delete-button-set.component.html'
})
export class LcDeleteButtonSetComponent implements OnInit {

  @Input() public uniqueIdPrefix: string;
  @Input() public uniqueTextDescription: string;
  @Input() public recordIndex: number;

  @Input() public showMarkedForDeleteAndUndoButton: boolean;
  @Input() public showDeleteButton: boolean;
  @Input() public shouldDeleteButtonBeDisabled: boolean;
  @Input() public showRemoveButton: boolean;

  @Output() public undoCallback = new EventEmitter<any>();
  @Output() public deleteCallback = new EventEmitter<any>();
  @Output() public removeCallback = new EventEmitter<any>();

  constructor() {
  }

  public ngOnInit(): void {
  }

  public undoButtonClicked() {
    this.undoCallback.emit();
  }

  public deleteButtonClicked() {
    this.deleteCallback.emit();
  }

  public removeButtonClicked() {
    this.removeCallback.emit(this.recordIndex);
  }
}
