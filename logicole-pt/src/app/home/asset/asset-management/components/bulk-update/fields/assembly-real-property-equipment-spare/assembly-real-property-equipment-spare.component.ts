import { Component, OnInit } from '@angular/core';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';

@Component({
  selector: 'equipment-record-bulk-update-assembly-real-property-equipment-spare',
  templateUrl: './assembly-real-property-equipment-spare.component.html',
  styles: []
})
export class AssemblyRealPropertyEquipmentSpareComponent implements OnInit {

  constructor(public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
  }

}
