import {Component, EventEmitter, Input, Output} from '@angular/core';
import {UtilService} from '../../services/util.service';

@Component({
  selector: 'lc-inline-edit-delete-buttons',
  templateUrl: './lc-inline-edit-delete-buttons.component.html'
})
export class LcInlineEditDeleteButtonsComponent {
  @Input()
  public buttonId: string;
  @Input()
  public isInlineForm: boolean = true;
  @Input()
  public message;
  @Input()
  public label;
  @Input()
  public record: any;
  @Input()
  public isAllowedToEdit: boolean = true;
  @Input()
  public isAllowedToDelete: boolean = true;
  @Input()
  public isEditDisabled: boolean;
  @Output()
  public edit: EventEmitter<any> = new EventEmitter<any>();
  @Output()
  public cancelEdit: EventEmitter<any> = new EventEmitter<any>();
  @Output()
  public remove: EventEmitter<any> = new EventEmitter<any>();
  @Output()
  public cancelRemove: EventEmitter<any> = new EventEmitter<any>();
  @Output()
  public confirmRemove: EventEmitter<any> = new EventEmitter<any>();
  @Output()
  public save: EventEmitter<any> = new EventEmitter<any>();

  private recordCopy: any;

  constructor(private utilService: UtilService) {
  }

  public onEdit(): void {
    this.recordCopy = this.utilService.deepCopy(this.record);
    this.record.isMarkedForEdit = true;
    this.edit.emit(this.record);
  }

  public onSaveEdit(): void {
    this.save.emit(this.record);
  }

  public onCancelEdit(): void {
    this.record = Object.assign(this.record, this.recordCopy);
    this.record.isMarkedForEdit = false;
    this.recordCopy = null;
    this.cancelEdit.emit(this.record);
  }

  public onRemove(): void {
    this.record.isMarkedForDelete = true;
    this.remove.emit(this.record);
  }

  public onCancelRemove(): void {
    this.record.isMarkedForDelete = false;
    this.cancelRemove.emit(this.record);
  }

  public onConfirmRemove(): void {
    this.confirmRemove.emit(this.record);
  }
}
