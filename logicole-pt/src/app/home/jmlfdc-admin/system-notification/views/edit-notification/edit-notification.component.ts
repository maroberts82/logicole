import {Component, Input, OnInit} from '@angular/core';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {SystemNotificationService} from '../../services/system-notification.service';
import {SystemNotification} from '../../models/system-notification';
import {ContentConstants, RouteConstants} from '@lc-constants/*';
import {JmlfdcAdminService} from '../../../jmlfdc-admin-service.service';

@Component({
  selector: 'app-edit-notification',
  templateUrl: './edit-notification.component.html'
})
export class EditNotificationComponent implements OnInit {

  public editNotificationForm: FormGroup;

  public systemNotification: SystemNotification;

  public bsRangeValue: any;
  public constantDateFormat: string = ContentConstants.STANDARD_DATE_FORMAT;

  constructor(private logger: LoggerService,
              private formBuilder: FormBuilder,
              public systemNotificationService: SystemNotificationService,
              private navigationService: StateNavigationService,
              private jmlfdcAdminService: JmlfdcAdminService) {

  }


  public ngOnInit() {
    this.createForm();
    this.setFormData();
  }


  private createForm() {
    this.editNotificationForm = this.formBuilder.group({
      systemNotificationNameControl: ['', Validators.required],
      systemNotificationTypeControl: ['', Validators.required],
      systemNotificationContentControl: ['', Validators.required],
      editSystemNotificationStartEndDateControl: ['', Validators.required],
      enabledCheckboxControl: ['']
    });
  }

  private setFormData() {
    this.systemNotification = this.jmlfdcAdminService.systemNotification;
    if (this.systemNotification) {
      this.bsRangeValue = [new Date(this.systemNotification.startDate),
        new Date(this.systemNotification.endDate)];
      this.editNotificationForm.setValue({
        systemNotificationNameControl: this.systemNotification.name,
        systemNotificationTypeControl: this.systemNotification.displayType,
        systemNotificationContentControl: this.systemNotification.content,
        editSystemNotificationStartEndDateControl: this.bsRangeValue,
        enabledCheckboxControl: this.systemNotification.isActive
      });
    } else {
      this.logger.error('Notification not found');
    }

  }

  public saveChanges() {
    this.logger.debug(`saving changes ${this.systemNotification}`);
    this.systemNotification.displayType = this.editNotificationForm.controls['systemNotificationTypeControl'].value;
    this.systemNotification.content = this.editNotificationForm.controls['systemNotificationContentControl'].value;
    this.systemNotification.isActive = this.editNotificationForm.controls['enabledCheckboxControl'].value;
    this.systemNotification.name = this.editNotificationForm.controls['systemNotificationNameControl'].value;
    this.bsRangeValue = this.editNotificationForm.controls['editSystemNotificationStartEndDateControl'].value;
    this.systemNotification.startDate = this.bsRangeValue[0];
    this.systemNotification.endDate = this.bsRangeValue[1];
    this.systemNotificationService.saveSystemNotification(this.systemNotification).subscribe(() => {
      this.goToViewNotifications(true);
      this.jmlfdcAdminService.systemNotification = null;
    });
  }

  public disallowSave() {
    return this.editNotificationForm.invalid || this.editNotificationForm.pristine;
  }

  public goToViewNotifications(reload?: boolean) {
    this.navigationService.navigateToState(RouteConstants.NOTIFICATIONS_VIEW, reload);
  }

}
