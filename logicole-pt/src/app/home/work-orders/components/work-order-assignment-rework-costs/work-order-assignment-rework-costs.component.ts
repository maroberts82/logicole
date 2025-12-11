import {Component, Input} from '@angular/core';
import {Assignment} from '../../models/assignment.model';

@Component({
  selector: 'lc-work-order-assignment-rework-costs',
  templateUrl: './work-order-assignment-rework-costs.component.html'
})
export class WorkOrderAssignmentReworkCostsComponent {
  @Input()
  public assignment: Assignment;
  public reworkCostCollapsed: boolean;

  constructor() {
  }
}
