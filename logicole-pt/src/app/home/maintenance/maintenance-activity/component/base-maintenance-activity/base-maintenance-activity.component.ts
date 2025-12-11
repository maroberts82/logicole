import {Directive, EventEmitter, Input, OnDestroy, Output} from '@angular/core';
import {Subject} from 'rxjs';

@Directive()
export abstract class BaseMaintenanceActivityComponent<T> implements OnDestroy {
  protected destroy$: Subject<boolean> = new Subject<boolean>();

  private _maintenanceActivity: T;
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

  @Input('maintenanceActivity')
  public set maintenanceActivity(maintenanceActivity: T) {
    this._maintenanceActivity = maintenanceActivity;
    this.isChildInEdit = false;
  }

  public get maintenancePlan(): T {
    return this._maintenanceActivity;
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

  public updateChange(refresh: boolean, maintenanceActivity?: T): void {
    if (maintenanceActivity) {
      this.maintenanceActivity = maintenanceActivity;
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
