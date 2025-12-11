import {Component, OnInit} from '@angular/core';
import {PicklistManagementService} from '../../picklist-management/services/picklist-management.service';

@Component({
  selector: 'lc-picklist-multiple-reports',
  templateUrl: './picklist-multiple-reports.component.html'
})
export class PicklistMultipleReportsComponent implements OnInit {
  public picklistIds: string[] = [];

  constructor(private picklistManagementService: PicklistManagementService) {
  }

  public ngOnInit() {
    this.picklistIds = this.picklistManagementService.pickListIds;
  }
}
