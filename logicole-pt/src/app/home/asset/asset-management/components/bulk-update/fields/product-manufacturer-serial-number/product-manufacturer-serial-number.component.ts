import { Component, OnInit } from '@angular/core';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';

@Component({
  selector: 'equipment-record-bulk-update-product-manufacturer-serial-number',
  templateUrl: './product-manufacturer-serial-number.component.html',
  styles: []
})
export class ProductManufacturerSerialNumberComponent implements OnInit {

  constructor(public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
  }

}
