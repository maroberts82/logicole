import {Component, Input} from '@angular/core';
import {LcDataWrapperSettings} from '@lc-common-components';
import {Requirement} from '../../models/requirement.model';
import {RequirementLegacyWorkflowHistory} from '../../models/requirement-legacy-worflow-history.model';

@Component({
  selector: 'lc-requirement-legacy-workflow',
  templateUrl: './requirement-legacy-workflow.component.html'
})
export class RequirementLegacyWorkflowComponent {
  public displayData: RequirementLegacyWorkflowHistory[] = [];

  @Input() public requirement: Requirement;
  public dataWrapperSettings: LcDataWrapperSettings = {
    id: 'legacyWorkflowDataWrapper',
    title: 'Legacy Workflow',
    headerButtons: [],
    dataFields: [
      {label: 'Status', name: 'status', filterable: true, sortable: false},
      {label: 'Comments', name: 'comments', filterable: true, sortable: false},
      {label: 'Status Changed By User', name: 'statusChangedByUser', filterable: true, sortable: false},
      {label: 'Status Date', name: 'statusDate', filterable: true, sortable: false, dataType: 'string'},
    ],
    exportSettings: {
      columns: [
        {header: 'Status', fieldName: 'status'},
        {header: 'Comments', fieldName: 'comments'},
        {header: 'Status Changed By User', fieldName: 'statusChangedByUser'},
        {header: 'Status Date', fieldName: 'statusDate', dataType: 'string'},
      ],
      generateHeaders: true,
      fileName: 'legacyWorkflowCriteria',
      exportAsExcelCsv: false
    },
    paginationSettings: {
      itemsPerPage: 10
    },
    showExport: false,
    isInnerObject: false,
  };

  public trackById(index: number, data: RequirementLegacyWorkflowHistory): string {
    return data.historyId;
  }
}
