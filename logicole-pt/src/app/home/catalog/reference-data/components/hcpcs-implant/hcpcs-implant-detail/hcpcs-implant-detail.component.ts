import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {HcpcsImplant} from '../../../../models/hcpcs-implant.model';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';

@Component({
  selector: 'lc-hcpcs-implant-detail',
  templateUrl: './hcpcs-implant-detail.component.html'
})
export class HcpcsImplantDetailComponent implements OnInit {

  @ViewChild(NgForm) public hcpcsImplantForm: NgForm;

  private readonly NEW_HCPCS_IMPLANT = 'Add New Healthcare Common Procedure Coding System (HCPCS) Implant List Item';
  private readonly EXISTING_HCPCS_IMPLANT = 'Remove Healthcare Common Procedure Coding System (HCPCS) Implant List Item';

  @Input() public hcpcsImplant: HcpcsImplant;
  @Output() public canceled: EventEmitter<string> = new EventEmitter();
  @Output() public saved: EventEmitter<HcpcsImplant> = new EventEmitter();
  @Output() public deleted: EventEmitter<HcpcsImplant> = new EventEmitter();

  public title: string = this.EXISTING_HCPCS_IMPLANT;
  public isNewHcpcsImplant: boolean = true;
  public visibility: boolean;

  constructor(private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.visibility = false;
    if (!this.hcpcsImplant) {
      this.hcpcsImplant = new HcpcsImplant();
      this.title = this.NEW_HCPCS_IMPLANT;
    }
  }

  public setType(isNew: boolean) {
    this.isNewHcpcsImplant = isNew;
    this.title = this.isNewHcpcsImplant ? this.NEW_HCPCS_IMPLANT : this.EXISTING_HCPCS_IMPLANT;
  }

  public setVisibility(visibility: boolean) {
    this.visibility = visibility;
  }

  public cancel() {
    this.visibility = false;
    this.canceled.emit('canceled');
  }

  public submit() {
    if (this.hcpcsImplantForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.hcpcsImplantForm));
    } else {
      this.saved.emit(this.hcpcsImplant);
    }
  }

  public delete() {
    this.deleted.emit(this.hcpcsImplant);
  }
}
