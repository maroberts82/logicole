import {Component, Input, OnInit, ViewChild} from '@angular/core';
import {FacilityAllocationsComponent} from './facility-allocations/facility-allocations.component';
import {FacilityConfigurationsComponent} from './facility-configurations/facility-configurations.component';
import {FacilityFunctionsComponent} from './facility-functions/facility-functions.component';

@Component({
  selector: 'lc-facility-space',
  templateUrl: './facility-space.component.html',
  styles: []
})
export class FacilitySpaceComponent implements OnInit {

  @Input() public newFacility: boolean = false;

  @ViewChild('facilityAllocation', { static: true }) public facilityAllocation: FacilityAllocationsComponent;
  @ViewChild('facilityConfiguration', {static: true}) public facilityConfiguration: FacilityConfigurationsComponent;
  @ViewChild('facilityFunction') public facilityFunction: FacilityFunctionsComponent;

  constructor() {
  }

  public ngOnInit() {
  }

}
