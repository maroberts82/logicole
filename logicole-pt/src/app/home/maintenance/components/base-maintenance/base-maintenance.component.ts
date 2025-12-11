import {Directive, EventEmitter, Input, OnDestroy, Output} from '@angular/core';
import {Subject} from 'rxjs';

@Directive()
// tslint:disable-next-line:directive-class-suffix
export abstract class BaseMaintenanceComponent<T> implements OnDestroy {
  protected destroy$: Subject<boolean> = new Subject<boolean>();

  @Output()
  public isEditChange: EventEmitter<boolean> = new EventEmitter<boolean>();
  public _isEditDisabled: boolean;
  @Output()
  public isEditDisabledChange: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Input()
  public isChildInEdit: boolean;
  @Input()
  public isReadOnly: boolean;
  @Input()
  public element: string;
  @Output()
  public refresh: EventEmitter<void> = new EventEmitter<void>();
  @Output()
  public edit: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Input()
  public isInEdit: boolean;

  @Input('isEditDisabled')
  public set isEditDisabled(isEditDisabled: boolean) {
    this._isEditDisabled = isEditDisabled;
    this.editDisabledHasChanged();
  }

  public get isEditDisabled(): boolean {
    return this._isEditDisabled;
  }

  protected editDisabledHasChanged(): void {
    // Left empty to allow for implementations to override if needed
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onEdit(): void {
    this.updateEdit(true);
  }

  private updateEdit(isInEdit: boolean): void {
    this.isInEdit = isInEdit;
    this.isEditDisabled = isInEdit;
    this.edit.emit(this.isInEdit);
  }

  public onCancelEdit(): void {
    this.updateEdit(false);
  }

  public onUpdate(): void {
    this.updateChange(false);
  }

  public onSuccessRefresh(model: T): void {
    this.updateChange(true, model);
  }

  public onSuccess(): void {
    this.updateChange(false);
  }

  public updateChange(refresh: boolean, model?: T): void {
    this.updateModel(model);
    this.onCancelEdit();

    if (refresh) {
      this.refresh.emit();
    }
  }

  protected updateModel(model?: T): void {
    // Left empty to allow for implementations to override if needed
  }

  public onChildEditChange(isEdit: boolean) {
    this.isEditDisabled = isEdit;
    this.isEditDisabledChange.emit(this.isEditDisabled);
  }
}
