import { Component, OnInit } from '@angular/core';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';

@Component({
  selector: 'equipment-record-bulk-update-warranty-labor-duration',
  templateUrl: './warranty-labor-duration.component.html',
  styles: []
})
export class WarrantyLaborDurationComponent implements OnInit {

  public durationTypes: Array<string> = ['Days', 'Months', 'Years'];

  constructor(public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
  }

}
