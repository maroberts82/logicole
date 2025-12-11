import { Component, OnInit } from '@angular/core';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';

@Component({
  selector: 'equipment-record-bulk-update-maintenance-contractor',
  templateUrl: './maintenance-contractor.component.html',
  styles: []
})
export class MaintenanceContractorComponent implements OnInit {

  constructor(public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
  }

}
