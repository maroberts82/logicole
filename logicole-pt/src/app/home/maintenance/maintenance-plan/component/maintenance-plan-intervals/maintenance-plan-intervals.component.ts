import {Component, Optional} from '@angular/core';
import {MaintenancePlan} from '@lc-asset-maintenance-models';
import {BaseMaintenancePlanComponent} from '../base-maintenance-plan/base-maintenance-plan.component';
import {ControlContainer, NgForm} from '@angular/forms';

@Component({
  selector: 'lc-maintenance-plan-intervals',
  templateUrl: './maintenance-plan-intervals.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class MaintenancePlanIntervalsComponent extends BaseMaintenancePlanComponent<MaintenancePlan> {

  constructor(@Optional() public maintenancePlanForm: NgForm) {
    super();
  }

  public trackByIndex(index: number) {
    return index;
  }
}
