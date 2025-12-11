import {Component, OnInit} from '@angular/core';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';

@Component({
  selector: 'equipment-record-bulk-update-assembly-pm-performed-with-prime-component',
  templateUrl: './pm-performed-with-prime-component.component.html',
  styles: []
})
export class PmPerformedWithPrimeComponentComponent implements OnInit {

  constructor(public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
  }

}
