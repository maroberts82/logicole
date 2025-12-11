import {Component, Input, OnChanges, OnInit, SimpleChanges, ViewChild} from '@angular/core';
import {WorkflowStep} from '../models/workflow-step.model';
import {LcDataWrapperSettings} from '../../lc-data-wrapper/model/lc-data-wrapper-settings';
import {LcDataWrapperComponent} from '../../lc-data-wrapper/lc-data-wrapper.component';
import {DmlesDatePipe} from '../../../pipes/dmles-date.pipe';

@Component({
  selector: 'lc-workflow-history',
  templateUrl: './lc-workflow-history.component.html'
})
export class LcWorkflowHistoryComponent implements OnInit, OnChanges {

  @Input()
  public workflowStepHistories: WorkflowStep[];
  @Input()
  public currentStep: WorkflowStep;
  @Input()
  public isInnerObject: boolean = true;

  @ViewChild(LcDataWrapperComponent)
  public historyDataWrapper: LcDataWrapperComponent;
  public displaySteps: Array<WorkflowStep>;

  public historyDataWrapperSettings: LcDataWrapperSettings = {
    id: 'historyDataWrapper',
    title: 'Workflow History',
    titleIcon: 'fas fa-history',
    headerButtons: [],
    dataFields: [
      {name: 'actionDateDisplay', label: 'Action Date', sortable: true, filterable: true, exportable: false},
      {name: 'workflowActionName', label: 'Action Name', sortable: true, filterable: true, exportable: false},
      {name: 'currentUserBtRef.fullName', label: 'Action By', sortable: true, filterable: true, exportable: false},
      {name: 'workflowStepDefinition.name', label: 'Step', sortable: true, filterable: true, exportable: false},
      {name: 'stepEntryDateDisplay', label: 'Entry Date', sortable: true, filterable: true, exportable: false},
      {name: 'message', label: 'Message', sortable: true, filterable: true, exportable: false}
    ],
    sortSettings: {
      sortFields: [
        {name: 'workflowStepDefinition.name', label: 'Step'},
        {name: 'actionDate', label: 'Action Date'},
        {name: 'currentUserBtRef.fullName', label: 'Action By'},
        {name: 'stepEntryDate', label: 'Entry Date'},
        {name: 'workflowActionName', label: 'Action Name'},
        {name: 'message', label: 'Message'},
      ],
      sortDirection: '-',
      defaultSortField: 'actionDate'
    },
    isInnerObject: true,
    paginationSettings: {
      itemsPerPage: 10
    }
  };

  constructor(private datePipe: DmlesDatePipe) {
  }

  public ngOnInit(): void {
    this.historyDataWrapperSettings.isInnerObject = this.isInnerObject;
    if (this.workflowStepHistories) {
      this.workflowStepHistories = this.formatDatesForSort(this.workflowStepHistories);
    }
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.workflowStepHistories && !changes.workflowStepHistories.firstChange) {
      this.updateHistory();
    }
  }

  public updateHistory(): void {
    this.workflowStepHistories = this.formatDatesForSort(this.workflowStepHistories);

    if (this.historyDataWrapper) {
      this.historyDataWrapper.populateDataList(this.workflowStepHistories);
    }
  }

  private formatDatesForSort(workflowSteps: WorkflowStep[]): WorkflowStep[] {
    return workflowSteps.map(workflowStep => {
      const actionDate = this.addIndexAsSecondsToDate(workflowStep.actionDate, workflowSteps.indexOf(workflowStep));
      const stepEntryDate = this.addIndexAsSecondsToDate(workflowStep.stepEntryDate, workflowSteps.indexOf(workflowStep));

      return {
        ...workflowStep,
        actionDate: actionDate,
        actionDateDisplay: this.datePipe.transform(actionDate),
        stepEntryDate: stepEntryDate,
        stepEntryDateDisplay: this.datePipe.transform(stepEntryDate)
      };
    });
  }

  private addIndexAsSecondsToDate(date: Date, index: number): Date {
    const newDate = new Date(date);
    newDate.setSeconds(newDate.getSeconds() + index);
    return newDate;
  }

  public onHistoryDisplayUpdated(data: WorkflowStep[]): void {
    if (data) {
      this.displaySteps = data.length ? data : [];
    }
  }
}
