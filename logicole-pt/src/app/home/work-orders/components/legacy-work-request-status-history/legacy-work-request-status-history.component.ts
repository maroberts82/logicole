import {Component, Input} from '@angular/core';
import {LcDataWrapperSettings} from '@lc-common-components';
import {LegacyWorkRequestStatusHistory} from '../../models/legacy-work-request-status-history.model';

@Component({
  selector: 'lc-legacy-work-request-status-history',
  templateUrl: './legacy-work-request-status-history.component.html'
})
export class LegacyWorkRequestStatusHistoryComponent {

  @Input()
  public legacyWorkRequestStatusHistory: LegacyWorkRequestStatusHistory[] = [];
  public legacyWorkRequestStatusHistoryWrapperSettings: LcDataWrapperSettings = {
    id: 'legacyWorkRequestStatusHistoryWrapper',
    title: 'Legacy Workflow',
    isCollapsible: true,
    isCollapsed: false,
    isInnerObject: true,
    dataFields: [
      {name: 'statusName', label: 'Status', sortable: false, filterable: true},
      {name: 'engineeringStatus', label: 'Engineer Status', sortable: false, filterable: true},
      {name: 'changedBy', label: 'Changed By', sortable: false, filterable: true},
      {name: 'userChangedDate', label: 'User Changed Date', sortable: false, filterable: true, dataType: 'date'},
      {name: 'systemChangedDate', label: 'System Changed Date', sortable: true, filterable: true, dataType: 'date'},
      {name: 'calendarDaysFormatted', label: 'Calendar Days', sortable: false, filterable: true},
      {name: 'businessDays', label: 'Business Days', sortable: false, filterable: true}
    ],
    sortSettings: {
      sortDirection: '-', defaultSortField: 'systemChangedDate'
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };

  constructor() {
  }

}
