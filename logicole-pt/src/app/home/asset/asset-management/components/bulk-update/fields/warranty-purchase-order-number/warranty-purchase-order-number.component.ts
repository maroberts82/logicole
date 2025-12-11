import { Component, OnInit } from '@angular/core';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';

@Component({
  selector: 'equipment-record-bulk-update-warranty-purchase-order-number',
  templateUrl: './warranty-purchase-order-number.component.html',
  styles: []
})
export class WarrantyPurchaseOrderNumberComponent implements OnInit {

  constructor(public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
  }

}
