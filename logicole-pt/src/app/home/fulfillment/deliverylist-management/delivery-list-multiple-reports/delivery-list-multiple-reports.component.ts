import {Component, OnInit} from '@angular/core';
import {DeliverylistManagementService} from '../services/deliverylist-management.service';

@Component({
  selector: 'lc-delivery-list-multiple-reports',
  templateUrl: './delivery-list-multiple-reports.component.html'
})
export class DeliveryListMultipleReportsComponent implements OnInit {
  public deliveryListIds: string[] = [];

  constructor(private deliverylistManagementService: DeliverylistManagementService) {
  }

  public ngOnInit() {
    this.deliveryListIds = this.deliverylistManagementService.deliveryListIds;
  }
}
