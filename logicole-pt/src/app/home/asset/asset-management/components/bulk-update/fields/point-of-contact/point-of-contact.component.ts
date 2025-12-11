import {Component, OnInit} from '@angular/core';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';

@Component({
  selector: 'equipment-record-bulk-update-point-of-contact',
  templateUrl: './point-of-contact.component.html',
  styles: []
})
export class PointOfContactComponent implements OnInit {

  constructor(public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) {
  }

  public ngOnInit() {
  }
}
