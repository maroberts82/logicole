import { Component, OnInit } from '@angular/core';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';

@Component({
  selector: 'equipment-record-bulk-update-condition-date',
  templateUrl: './condition-date.component.html',
  styles: []
})
export class ConditionDateComponent implements OnInit {

  constructor(public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) {
  }

  public ngOnInit() {
  }

}
