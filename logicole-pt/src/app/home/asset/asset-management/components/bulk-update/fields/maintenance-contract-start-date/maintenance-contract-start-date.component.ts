import { Component, OnInit } from '@angular/core';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';

@Component({
  selector: 'equipment-record-bulk-update-maintenance-contract-start-date',
  templateUrl: './maintenance-contract-start-date.component.html',
  styles: []
})
export class MaintenanceContractStartDateComponent implements OnInit {

  constructor(public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
  }

}
