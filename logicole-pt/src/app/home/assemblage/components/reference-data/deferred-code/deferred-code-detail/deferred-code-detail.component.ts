import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {DeferredCode} from '../../../../models/deferred-code.model';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';

@Component({
  selector: 'lc-deferred-code-detail',
  templateUrl: './deferred-code-detail.component.html'
})
export class DeferredCodeDetailComponent implements OnInit {

  @ViewChild('deferredCodeForm') public deferredCodeForm: NgForm;

  private readonly NEW_DEFERRED_CODE_TITLE = 'Add New Deferred Code';
  private readonly EXISTING_DEFERRED_CODE_TITLE = 'Edit Deferred Code';

  @Input() public deferredCode: DeferredCode;
  @Input() public deferredCodes: DeferredCode[] = [];
  @Output() public canceled: EventEmitter<string> = new EventEmitter();
  @Output() public saved: EventEmitter<DeferredCode> = new EventEmitter();
  @Output() public deleted: EventEmitter<DeferredCode> = new EventEmitter();

  public title: string = this.EXISTING_DEFERRED_CODE_TITLE;
  public isNewDeferredCode: boolean = true;
  public visibility: boolean;



  constructor(private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.visibility = false;
    if (!this.deferredCode) {
      this.deferredCode = new DeferredCode();
      this.title = this.NEW_DEFERRED_CODE_TITLE;
    }
  }

  public setType(isNew: boolean) {
    this.isNewDeferredCode = isNew;
    this.title = this.isNewDeferredCode ? this.NEW_DEFERRED_CODE_TITLE : this.EXISTING_DEFERRED_CODE_TITLE;
  }

  public setVisibility(visibility: boolean) {
    this.visibility = visibility;
  }

  public cancel() {
    this.visibility = false;
    this.canceled.emit('canceled');
  }

  public submit() {
    if (this.deferredCodeForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.deferredCodeForm));
    }else{
      this.saved.emit(this.deferredCode);
    }
  }

  public delete() {
    this.deleted.emit(this.deferredCode);
  }

}
