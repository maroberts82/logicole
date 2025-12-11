import { Component, OnInit } from '@angular/core';
import {AssetService} from '../../../../services/asset.service';
import {AssetManagementBulkUpdateService} from '../../../../services/asset-management-bulk-update.service';

@Component({
  selector: 'equipment-record-bulk-update-condition-assessment',
  templateUrl: './condition-assessment.component.html',
  styles: []
})
export class ConditionAssessmentComponent implements OnInit {

  constructor(public assetService: AssetService,
              public assetManagementBulkUpdateService: AssetManagementBulkUpdateService) { }

  public ngOnInit() {
  }

}
