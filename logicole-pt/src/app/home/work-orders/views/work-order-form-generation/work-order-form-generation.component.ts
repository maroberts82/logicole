import {Component, OnInit} from '@angular/core';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrder} from '../../models/work-order.model';
import {Transition} from '@uirouter/core';

@Component({
  selector: 'lc-work-order-form-generation',
  templateUrl: './work-order-form-generation.component.html'
})
export class WorkOrderFormGenerationComponent implements OnInit {
  public workOrders: WorkOrder[];

  constructor(public workOrderService: WorkOrdersService,
              private transition: Transition) {
  }

  public ngOnInit() {
    if (this.transition.params() && this.transition.params().id) {
      this.workOrderService.findByIds(this.transition.params().id).subscribe(workOrders => {
        this.workOrders = workOrders;
      });
    }
  }
}
