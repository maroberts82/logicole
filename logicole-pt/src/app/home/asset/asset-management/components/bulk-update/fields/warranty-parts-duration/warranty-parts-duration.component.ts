import { Component, OnInit } from '@angular/core';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';

@Component({
  selector: 'equipment-record-bulk-update-warranty-parts-duration',
  templateUrl: './warranty-parts-duration.component.html',
  styles: []
})
export class WarrantyPartsDurationComponent implements OnInit {

  public durationTypes: Array<string> = ['Days', 'Months', 'Years'];

  constructor(public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
  }

}
