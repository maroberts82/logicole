import {Component, Input} from '@angular/core';
import {LcDataWrapperSettings} from '@lc-common-components';
import {LegacyQualityStatusHistory} from '../../models/legacy-quality-status-history.model';

@Component({
  selector: 'lc-legacy-quality-assurance-status-history',
  templateUrl: './legacy-quality-assurance-status-history.component.html'
})
export class LegacyQualityAssuranceStatusHistoryComponent {

  @Input()
  public legacyQualityAssuranceStatusHistory: LegacyQualityStatusHistory[] = [];
  public legacyQualityAssuranceStatusHistoryWrapperSettings: LcDataWrapperSettings = {
    id: 'legacyQualityAssuranceStatusHistoryWrapper',
    title: 'Legacy Quality Assurance History',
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
