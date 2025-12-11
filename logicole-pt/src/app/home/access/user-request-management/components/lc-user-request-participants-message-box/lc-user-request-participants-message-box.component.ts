import {Component, EventEmitter, Input, Output, ViewChild} from '@angular/core';
import {UserRequirement} from '../../../models/user-requirement.model';
import {BsModalRef, ModalOptions} from 'ngx-bootstrap/modal';

@Component({
  selector: 'lc-user-request-participants-message-box',
  templateUrl: './lc-user-request-participants-message-box.component.html'
})
export class LcUserRequestParticipantsMessageBoxComponent {

  private isVisible: boolean = false;
  private bsModalRef: BsModalRef;

  @Input() public requirementsAddedByParticipant: UserRequirement[];
  @Output() public reassignButtonClicked: EventEmitter<string> = new EventEmitter();
  @Output() public deleteButtonClicked: EventEmitter<string> = new EventEmitter();

  @ViewChild('msgBoxDiv', { static: true }) public msgBoxModalRef: any;

  constructor() {
  }

  public showDialog(): void {
    this.isVisible = true;
    this.changeMessageBoxVisibility();
  }

  public onReassignButtonClicked(): void {
    setTimeout(() => {
      this.reassignButtonClicked.emit();
    });
    this.msgBoxModalRef.hide();
  }

  public onDeleteButtonClicked(): void {
    setTimeout(() => {
      this.deleteButtonClicked.emit();
    });
    this.msgBoxModalRef.hide();
  }

  public onCancelButtonClicked(): void {
    this.msgBoxModalRef.hide();
  }

  private changeMessageBoxVisibility(): void {
    if (this.isVisible) {
      const modalOptions: ModalOptions = new ModalOptions();
      modalOptions.backdrop = true;
      modalOptions.keyboard = true;
      this.msgBoxModalRef.config = modalOptions;
      this.bsModalRef = this.msgBoxModalRef.show();
    } else {
      this.msgBoxModalRef.hide();
    }
  }

}
