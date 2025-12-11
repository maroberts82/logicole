import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {Subject} from 'rxjs';
import {WorkOrdersService} from '../../services/work-orders.service';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {takeUntil, tap} from 'rxjs/operators';
import {WorkflowActionName} from '../../constants/workflow-action-name.enum';
import {PriorityGroup} from '../../models/priority-group.model';
import {Comment} from '../../models/comment.model';
import {UtilService} from '../../../../services/util.service';
import {WorkOrder} from '../../models/work-order.model';

@Component({
  selector: 'lc-work-order-change-priority',
  templateUrl: './work-order-change-priority.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class WorkOrderChangePriorityComponent implements OnInit, OnChanges, OnDestroy {
  private destroy$: Subject<boolean> = new Subject<boolean>();

  @Input()
  public workOrder: WorkOrder;
  @Input()
  public action: string;

  public ELEVATE_PRIORITY: WorkflowActionName = WorkflowActionName.ELEVATE_PRIORITY;
  public DOWNGRADE_PRIORITY: WorkflowActionName = WorkflowActionName.DOWNGRADE_PRIORITY;

  public priorityGroupOptions: PriorityGroup[];
  public isPriorityGroupsLoading: boolean;

  constructor(public workOrdersService: WorkOrdersService,
              private workOrdersApiService: WorkOrdersApiService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.workOrder.newComment = new Comment();
    this.loadPriorityGroups();
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.workOrder) {
      this.workOrder.newComment = new Comment();
      this.loadPriorityGroups();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private loadPriorityGroups(): void {
    this.isPriorityGroupsLoading = true;

    if (this.action === this.ELEVATE_PRIORITY) {
      this.loadHigherPriorityOptions();
    } else {
      this.loadLowerPriorityOptions();
    }
  }

  private loadHigherPriorityOptions(): void {
    this.workOrdersApiService.getHigherPriorityGroups(this.workOrder.priorityGroupRef.priority).pipe(
      tap(() => this.isPriorityGroupsLoading = false),
      takeUntil(this.destroy$)
    ).subscribe(priorityGroupOptions => {
      this.priorityGroupOptions = this.utilService.sortResults(priorityGroupOptions, 'priority', true);
    });
  }

  private loadLowerPriorityOptions(): void {
    this.workOrdersApiService.getLowerPriorityGroups(this.workOrder.priorityGroupRef.priority).pipe(
      tap(() => this.isPriorityGroupsLoading = false),
      takeUntil(this.destroy$)
    ).subscribe(priorityGroupOptions => {
      this.priorityGroupOptions = this.utilService.sortResults(priorityGroupOptions, 'priority', true);
    });
  }
}
