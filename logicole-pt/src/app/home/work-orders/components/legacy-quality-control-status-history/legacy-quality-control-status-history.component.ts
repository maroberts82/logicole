import {Component, Input} from '@angular/core';
import {LcDataWrapperSettings} from '@lc-common-components';
import {LegacyQualityStatusHistory} from '../../models/legacy-quality-status-history.model';

@Component({
  selector: 'lc-legacy-quality-control-status-history',
  templateUrl: './legacy-quality-control-status-history.component.html'
})
export class LegacyQualityControlStatusHistoryComponent {

  @Input()
  public legacyQualityControlStatusHistory: LegacyQualityStatusHistory[] = [];
  public legacyQualityControlStatusHistoryWrapperSettings: LcDataWrapperSettings = {
    id: 'legacyQualityControlStatusHistoryWrapper',
    title: 'Legacy Quality Control History',
    isCollapsible: true,
    isCollapsed: false,
    isInnerObject: true,
    dataFields: [
      {name: 'inspectorOrganization', label: 'Inspector Organization', sortable: false, filterable: true},
      {name: 'inspectorName', label: 'Inspector', sortable: false, filterable: true},
      {name: 'evaluationDate', label: 'Evaluation Date', sortable: true, filterable: true, dataType: 'date'},
      {name: 'evaluationHours', label: 'Hours', sortable: false, filterable: true},
      {name: 'statusName', label: 'Status', sortable: false, filterable: true}
    ],
    sortSettings: {
      sortDirection: '-', defaultSortField: 'evaluationDate'
    },
    paginationSettings: {
      itemsPerPage: 10
    }
  };

  constructor() {
  }

}
