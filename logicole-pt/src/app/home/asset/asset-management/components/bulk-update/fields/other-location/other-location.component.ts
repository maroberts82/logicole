import { Component, OnInit } from '@angular/core';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';

@Component({
  selector: 'equipment-record-bulk-update-other-location',
  templateUrl: './other-location.component.html',
  styles: []
})
export class OtherLocationComponent implements OnInit {

  constructor(public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
  }

  public initializeOtherLocationField(): void {
    this.assetManagementBulkUpdateService.otherLocationUpdatedValue = null;
    this.assetManagementBulkUpdateService.refreshTypeSelections();
  }

}
