import {Component, Input, OnChanges, OnDestroy, OnInit, SimpleChanges} from '@angular/core';
import {ControlContainer, NgForm} from '@angular/forms';
import {WorkOrdersApiService} from '../../services/work-orders-api.service';
import {WorkOrdersService} from '../../services/work-orders.service';
import {Comment} from '../../models/comment.model';
import {Subject} from 'rxjs';
import {takeUntil, tap} from 'rxjs/operators';
import {Project} from '../../../real-property/project/models/project.model';
import {WorkOrder} from '../../models/work-order.model';

@Component({
  selector: 'lc-work-order-project',
  templateUrl: './work-order-project.component.html',
  viewProviders: [{provide: ControlContainer, useExisting: NgForm}]
})
export class WorkOrderProjectComponent implements OnInit, OnChanges, OnDestroy {

  @Input()
  public workOrder: WorkOrder;
  private destroy$: Subject<boolean> = new Subject<boolean>();
  public projectOptions: Project[];
  public isProjectLoading: boolean;

  constructor(public workOrdersService: WorkOrdersService,
              private workOrdersApiService: WorkOrdersApiService) {
  }

  public ngOnInit(): void {
    this.prepare();
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.workOrder) {
      this.prepare();
    }
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  private prepare(): void {
    this.workOrder.newComment = new Comment();

    this.isProjectLoading = true;
    this.workOrdersApiService.getProjectsByFacility(this.workOrder.facilityRef.id)
      .pipe(tap(() => this.isProjectLoading = false),
        takeUntil(this.destroy$))
      .subscribe(projectOptions => {
        this.projectOptions = this.mapProjectNumberAndTitle(projectOptions);
      });
  }

  public onProjectChanged(project: Project): void {
    if (project) {
      this.workOrder.newComment.text = `Assign to Project. Number: ${project.projectNumber}; Title: ${project.title}`;
    } else {
      this.workOrder.newComment.text = '';
    }
  }

  private mapProjectNumberAndTitle(projectOptions: Project[]): Project[] {
    return projectOptions.map(projectOption => {
      projectOption.description = projectOption.projectNumber + ' - ' + projectOption.title;
      return projectOption;
    });
  }
}
