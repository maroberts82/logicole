import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {CriticalCode} from '../../../../models/critical-code.model';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';

@Component({
  selector: 'lc-critical-code-detail',
  templateUrl: './critical-code-detail.component.html'
})
export class CriticalCodeDetailComponent implements OnInit {

  @ViewChild('criticalCodeForm') public criticalCodeForm: NgForm;

  private readonly NEW_CRITICAL_CODE_TITLE = 'Add New Critical Code';
  private readonly EXISTING_CRITICAL_CODE_TITLE = 'Edit Critical Code';

  @Input() public criticalCode: CriticalCode;
  @Output() public canceled: EventEmitter<string> = new EventEmitter();
  @Output() public saved: EventEmitter<CriticalCode> = new EventEmitter();
  @Output() public deleted: EventEmitter<CriticalCode> = new EventEmitter();

  public title: string = this.EXISTING_CRITICAL_CODE_TITLE;
  public isNewCriticalCode: boolean = true;
  public visibility: boolean;

  constructor(private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.visibility = false;
    if (!this.criticalCode) {
      this.criticalCode = new CriticalCode();
      this.title = this.NEW_CRITICAL_CODE_TITLE;
    }
  }

  public setType(isNew: boolean) {
    this.isNewCriticalCode = isNew;
    this.title = this.isNewCriticalCode ? this.NEW_CRITICAL_CODE_TITLE : this.EXISTING_CRITICAL_CODE_TITLE;
  }

  public setVisibility(visibility: boolean) {
    this.visibility = visibility;
  }

  public cancel() {
    this.visibility = false;
    this.canceled.emit('canceled');
  }

  public submit() {
    if (this.criticalCodeForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.criticalCodeForm));
    } else {
      this.saved.emit(this.criticalCode);
    }
  }

  public delete() {
    this.deleted.emit(this.criticalCode);
  }

}
