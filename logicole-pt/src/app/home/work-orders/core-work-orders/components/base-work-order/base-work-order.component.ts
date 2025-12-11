import {Directive, EventEmitter, Input, OnDestroy, Output} from '@angular/core';
import {Subject} from 'rxjs';
import {WorkOrderDomainElementConstants} from '../../constants/work-order-domain-element.constants';


@Directive()
export abstract class BaseWorkOrderComponent<T> implements OnDestroy {
  protected destroy$: Subject<boolean> = new Subject<boolean>();

  private _workOrder: T;
  @Output()
  public isEditChange: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Input()
  public isEditDisabled: boolean;
  @Output()
  public isEditDisabledChange: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Input()
  public isChildInEdit: boolean;
  @Input()
  public isEditable: boolean;
  @Output()
  public isEditableChange: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Input()
  public isReadOnly: boolean;
  @Output()
  public update: EventEmitter<T> = new EventEmitter<T>();
  @Output()
  public refresh: EventEmitter<void> = new EventEmitter<void>();
  @Output()
  public edit: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Input()
  public isInEdit: boolean;

  public readonly WorkOrderDomainElementConstants = WorkOrderDomainElementConstants;

  @Input('workOrder')
  public set workOrder(workOrder: T) {
    this._workOrder = workOrder;
    this.isInEdit = false;
    this.isChildInEdit = false;
  }

  public get workOrder(): T {
    return this._workOrder;
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onEdit(): void {
    this.updateEdit(true);
  }

  public updateEdit(isInEdit: boolean): void {
    this.isInEdit = isInEdit;
    this.edit.emit(this.isInEdit);
  }

  public onUpdate(): void {
    this.updateChange(false);
  }

  public updateChange(refresh: boolean, workOrder?: T): void {
    if (workOrder) {
      this.workOrder = workOrder;
    }

    this.isInEdit = false;
    this.update.emit(this.workOrder);

    if (refresh) {
      this.refresh.emit();
    }
  }

  public onCancelEdit(): void {
    this.updateEdit(false);
  }

  public updateEditable(isEditable: boolean) {
    this.isEditable = isEditable;
  }

  public onEditChange(isEdit: boolean) {
    this.isInEdit = isEdit;
    this.isEditDisabled = isEdit;
    this.updateEdit(isEdit);
  }

  public onChildEditChange(isEdit: boolean) {
    this.isEditDisabled = isEdit;
    this.isEditDisabledChange.emit(this.isEditDisabled);
  }
}
