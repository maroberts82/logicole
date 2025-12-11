import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {CommingledCode} from '../../../../models/commingled-code.model';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';

@Component({
  selector: 'lc-commingled-code-detail',
  templateUrl: './commingled-code-detail.component.html'
})
export class CommingledCodeDetailComponent implements OnInit {

  @ViewChild('commingledCodeForm', {static: false}) public commingledCodeForm: NgForm;

  private readonly NEW_COMMINGLED_CODE_TITLE = 'Add New Commingled Code';
  private readonly EXISTING_COMMINGLED_CODE_TITLE = 'Edit Commingled Code';

  @Input() public commingledCode: CommingledCode;
  @Output() public canceled: EventEmitter<string> = new EventEmitter();
  @Output() public saved: EventEmitter<CommingledCode> = new EventEmitter();
  @Output() public deleted: EventEmitter<CommingledCode> = new EventEmitter();

  public title: string = this.EXISTING_COMMINGLED_CODE_TITLE;
  public isNewCommingledCode: boolean = true;
  public visibility: boolean;

  constructor(private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.visibility = false;
    if (!this.commingledCode) {
      this.commingledCode = new CommingledCode();
      this.title = this.NEW_COMMINGLED_CODE_TITLE;
    }
  }

  public setType(isNew: boolean) {
    this.isNewCommingledCode = isNew;
    this.title = this.isNewCommingledCode ? this.NEW_COMMINGLED_CODE_TITLE : this.EXISTING_COMMINGLED_CODE_TITLE;
  }

  public setVisibility(visibility: boolean) {
    this.visibility = visibility;
  }

  public cancel() {
    this.visibility = false;
    this.canceled.emit('canceled');
  }

  public submit() {
    if (this.commingledCodeForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.commingledCodeForm));
    } else {
      this.saved.emit(this.commingledCode);
    }
  }

  public delete() {
    this.deleted.emit(this.commingledCode);
  }

}
