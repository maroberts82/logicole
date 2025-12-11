import { Component, OnInit } from '@angular/core';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';

@Component({
  selector: 'equipment-record-bulk-update-install-date',
  templateUrl: './install-date.component.html',
  styles: []
})
export class InstallDateComponent implements OnInit {

  constructor(public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
  }

}
