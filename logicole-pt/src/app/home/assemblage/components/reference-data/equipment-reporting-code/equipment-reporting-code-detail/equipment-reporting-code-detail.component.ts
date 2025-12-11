import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {EquipmentReportingCode} from '../../../../models/equipment-reporting-code.model';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';

@Component({
  selector: 'lc-equipment-reporting-code-detail',
  templateUrl: './equipment-reporting-code-detail.component.html'
})
export class EquipmentReportingCodeDetailComponent implements OnInit {

  @ViewChild('equipmentReportingCodeForm') public equipmentReportingCodeForm: NgForm;

  private readonly NEW_EQUIPMENT_READINESS_CODE_TITLE = 'Add New Equipment Readiness Code';
  private readonly EXISTING_EQUIPMENT_READINESS_TITLE = 'Edit Equipment Readiness Code';

  @Input() public equipmentReportingCode: EquipmentReportingCode;
  @Input() public equipmentReportingCodes: EquipmentReportingCode[] = [];
  @Output() public canceled: EventEmitter<string> = new EventEmitter();
  @Output() public saved: EventEmitter<EquipmentReportingCode> = new EventEmitter();
  @Output() public deleted: EventEmitter<EquipmentReportingCode> = new EventEmitter();

  public title: string = this.EXISTING_EQUIPMENT_READINESS_TITLE;
  public isNewEquipmentReportingCode: boolean = true;
  public visibility: boolean;



  constructor(private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.visibility = false;
    if (!this.equipmentReportingCode) {
      this.equipmentReportingCode = new EquipmentReportingCode();
      this.title = this.NEW_EQUIPMENT_READINESS_CODE_TITLE;
    }
  }

  public setType(isNew: boolean) {
    this.isNewEquipmentReportingCode = isNew;
    this.title = this.isNewEquipmentReportingCode ? this.NEW_EQUIPMENT_READINESS_CODE_TITLE : this.EXISTING_EQUIPMENT_READINESS_TITLE;
  }

  public setVisibility(visibility: boolean) {
    this.visibility = visibility;
  }

  public cancel() {
    this.visibility = false;
    this.canceled.emit('canceled');
  }

  public submit() {
    if (this.equipmentReportingCodeForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.equipmentReportingCodeForm));
    }else{
      this.saved.emit(this.equipmentReportingCode);
    }
  }

  public delete() {
    this.deleted.emit(this.equipmentReportingCode);
  }

}
