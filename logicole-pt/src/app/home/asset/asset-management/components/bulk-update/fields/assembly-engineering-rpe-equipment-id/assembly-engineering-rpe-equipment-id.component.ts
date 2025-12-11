import { Component, OnInit } from '@angular/core';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';

@Component({
  selector: 'equipment-record-bulk-update-assembly-engineering-rpe-equipment-id',
  templateUrl: './assembly-engineering-rpe-equipment-id.component.html',
  styles: []
})
export class AssemblyEngineeringRpeEquipmentIdComponent implements OnInit {

  constructor(public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
  }

}
