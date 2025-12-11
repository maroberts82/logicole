import {Component, Input, OnInit, ViewChild} from '@angular/core';
import {FacilityClassificationComponent} from './facility-classification/facility-classification.component';
import {FacilityMeasurementComponent} from './facility-measurement/facility-measurement.component';
import {FacilityOccupancyComponent} from './facility-occupancy/facility-occupancy.component';
import {FacilityStructuralComponent} from './facility-structural/facility-structural.component';
import {FacilityAdditionalComponent} from './facility-additional/facility-additional.component';
import {FacilityConditionComponent} from './facility-condition/facility-condition.component';
import {Facility} from '../../../models/facility.model';
import {CategoryCode} from '../../../models/category-code.model';

@Component({
  selector: 'lc-facility-core',
  templateUrl: './facility-core.component.html',
  styles: []
})
export class FacilityCoreComponent implements OnInit {

  @Input() public newFacility: boolean = false;
  @Input() public facility: Facility;
  @Input() public designCategoryCode: CategoryCode;
  @Input() public facilityCategoryCode: CategoryCode;

  @ViewChild('facilityClassification', {static: true}) public facilityClassification: FacilityClassificationComponent;
  @ViewChild('facilityMeasurement', {static: true}) public facilityMeasurement: FacilityMeasurementComponent;
  @ViewChild('facilityOccupancy', {static: true}) public facilityOccupancy: FacilityOccupancyComponent;
  @ViewChild('facilityStructural', {static: true}) public facilityStructural: FacilityStructuralComponent;
  @ViewChild('facilityAdditional') public facilityAdditional: FacilityAdditionalComponent;
  @ViewChild('facilityCondition') public facilityCondition: FacilityConditionComponent;

  constructor() {
  }

  public ngOnInit() {
  }
}
