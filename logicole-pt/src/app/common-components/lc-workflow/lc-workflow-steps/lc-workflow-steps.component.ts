import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges} from '@angular/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {WorkflowItem} from '../models/workflow-item';
import {WorkflowApiService} from '../models/workflow-api.service';
import {WorkflowService} from '../../../services/workflow.service';

@Component({
  selector: 'lc-workflow-steps',
  templateUrl: './lc-workflow-steps.component.html'
})
export class LcWorkflowStepsComponent implements OnInit, OnChanges, OnDestroy {
  @Input() public workflowItem: WorkflowItem;
  @Input() public workflowApiService: WorkflowApiService;
  @Input() public workflowItemName: string;
  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(public workflowService: WorkflowService) {
  }

  public ngOnInit(): void {
    this.initializeWorkflow();
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes.hasOwnProperty('workflowItem') && !changes['workflowItem'].firstChange) {
      this.initializeWorkflow();
    }
  }

  public ngOnDestroy(): void {
    this.workflowService.workflowItem = null;
    this.workflowService.workflowState = null;
    this.workflowService.workflowSteps = [];
    this.workflowService.workflowItemName = null;
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private initializeWorkflow(): void {
    this.workflowService.workflowItem = this.workflowItem;
    this.workflowService.workflowState = this.workflowItem.getWorkflowState();
    this.workflowService.workflowItemName = this.workflowItemName;

    this.workflowService.workflowApiService = this.workflowApiService;
    this.workflowService.buildWorkflowStepSummary().pipe(takeUntil(this.destroy$)).subscribe();
  }

  public getWidth(): any {
    if (this.workflowService.workflowSteps) {
      return {'width': 100 / this.workflowService.workflowSteps.length + '%'};
    }

    return {'width': '25%;'};
  }
}
