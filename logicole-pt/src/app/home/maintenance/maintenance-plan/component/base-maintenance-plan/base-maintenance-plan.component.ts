import {Directive, EventEmitter, Input, OnDestroy, Output} from '@angular/core';
import {Subject} from 'rxjs';

@Directive()
export abstract class BaseMaintenancePlanComponent<T> implements OnDestroy {
  protected destroy$: Subject<boolean> = new Subject<boolean>();

  private _maintenancePlan: T;
  @Output()
  public isEditChange: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Input()
  public isEditDisabled: boolean;
  @Output()
  public isEditDisabledChange: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Input()
  public isChildInEdit: boolean;
  @Input()
  public isReadOnly: boolean;
  @Input()
  public element: string;
  @Output()
  public update: EventEmitter<T> = new EventEmitter<T>();
  @Output()
  public refresh: EventEmitter<void> = new EventEmitter<void>();
  @Output()
  public edit: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Input()
  public isInEdit: boolean;

  @Input('maintenancePlan')
  public set maintenancePlan(maintenancePlan: T) {
    this._maintenancePlan = maintenancePlan;
    this.isChildInEdit = false;
  }

  public get maintenancePlan(): T {
    return this._maintenancePlan;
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

  public updateChange(refresh: boolean, maintenancePlan?: T): void {
    if (maintenancePlan) {
      this.maintenancePlan = maintenancePlan;
    }

    this.isInEdit = false;
    this.update.emit(this.maintenancePlan);

    if (refresh) {
      this.refresh.emit();
    }
  }

  public onCancelEdit(): void {
    this.updateEdit(false);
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
