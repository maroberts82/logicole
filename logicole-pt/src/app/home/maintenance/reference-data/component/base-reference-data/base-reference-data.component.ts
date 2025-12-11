import {Directive, EventEmitter, Input, OnDestroy, Output} from '@angular/core';
import {Subject} from 'rxjs';

@Directive()
export abstract class BaseReferenceDataComponent<T> implements OnDestroy {
  protected destroy$: Subject<boolean> = new Subject<boolean>();

  @Output()
  public edit: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Input()
  public isInEdit: boolean;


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

  public onCancelEdit(): void {
    this.updateEdit(false);
  }

  public onEditSave(): void {
    this.updateEdit(false);
  }

  public onRemoveConfirm(): void {
    this.updateEdit(false);
  }

  public onNew(): void {
    this.updateEdit(true);
  }

  public onCancelNew(): void {
    this.updateEdit(false);
  }

  public onSaveNew(): void {
    this.updateEdit(false);
  }
}
