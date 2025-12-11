import { Component, OnInit } from '@angular/core';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';

@Component({
  selector: 'equipment-record-bulk-update-assembly-pm-schedule-required',
  templateUrl: './assembly-pm-schedule-required.component.html',
  styles: []
})
export class AssemblyPmScheduleRequiredComponent implements OnInit {

  constructor(public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
  }

}
