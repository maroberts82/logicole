import {Component, EventEmitter, Input, OnChanges, OnDestroy, OnInit, Output, SimpleChanges} from '@angular/core';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';
import {ElementConstants} from '@lc-constants/*';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../services/util.service';
import {WorkOrdersService} from '../../services/work-orders.service';
import {TagRef} from '../../../../models/tag-ref.model';
import {WorkOrder} from '../../models/work-order.model';
import {PermissionService} from '../../../../services/permission.service';

@Component({
  selector: 'lc-work-order-tags',
  templateUrl: './work-order-tags.component.html'
})
export class WorkOrderTagsComponent implements OnInit, OnChanges, OnDestroy {
  @Input()
  public workOrder: WorkOrder;
  @Input()
  public isEditDisabled: boolean;
  @Output()
  public editTriggered: EventEmitter<boolean> = new EventEmitter<boolean>();

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public isAllowedToUpdateTagsElement: boolean;

  public workOrderTags: TagRef[] = [];
  public workOrderCopy: WorkOrder = new WorkOrder();

  public collapsed: boolean = false;
  public loadingTags: boolean = false;
  public isTagsEditing: boolean = false;

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              public utilService: UtilService,
              public workOrdersService: WorkOrdersService,
              private permissionService: PermissionService) {
  }

  public ngOnInit() {
    this.workOrderCopy = this.utilService.deepCopy(this.workOrder);
    this.loadTags();
    this.updatePermissions();

    this.utilService.subscribeToRefresh(this.destroy$,
      this.workOrdersService.updatePermissions$,
      this.updatePermissions.bind(this));
  }

  public ngOnChanges(changes: SimpleChanges) {
    if (changes && changes.workOrder) {
      this.workOrderCopy = this.utilService.deepCopy(this.workOrder);
    }
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public loadTags(): void {
    this.loadingTags = true;
    this.workOrdersService.getWorkOrderTags()
      .pipe(takeUntil(this.destroy$), finalize(() => {
        this.loadingTags = false;
      }))
      .subscribe((tags) => {
        if (tags && tags.length > 0) {
          this.workOrderTags = this.utilService.sortByName(tags, 'name');
        }
      });
  }

  public onCancelTagsEdit() {
    this.isTagsEditing = false;
    this.workOrdersService.cancelWorkOrderEdit();
    this.editTriggered.emit(false);
  }

  public onEditTags() {
    this.workOrderCopy = this.utilService.deepCopy(this.workOrder);
    this.isTagsEditing = true;
    this.workOrdersService.startWorkOrderEdit(this.workOrder);
    this.editTriggered.emit(true);
  }

  public onSaveTags() {
    this.workOrdersService.saveWorkOrderTags(this.workOrder.id, this.workOrderCopy.tagRefList)
      .pipe(takeUntil(this.destroy$)).subscribe((tagRefs) => {
      this.workOrder.tagRefList = tagRefs;
      this.loadTags();
      this.isTagsEditing = false;
      this.workOrdersService.cancelWorkOrderEdit();
      this.notificationService.successMsg('Tag(s) saved.');
      this.editTriggered.emit(false);
    });
  }

  private updatePermissions(): void {
    this.isAllowedToUpdateTagsElement = this.permissionService.checkElements(ElementConstants.WORK_ORDERS_TAGS_EDIT)
      && this.workOrdersService.isAllowedToEditWorkOrder;
  }

  private resetComponent(): void {
    this.isTagsEditing = false;
  }
}
