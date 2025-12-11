import {Component, Input, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from '@angular/forms';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {SystemNotification} from '../../models/system-notification';
import {SystemNotificationService} from '../../services/system-notification.service';
import {ContentConstants, RouteConstants} from '@lc-constants/*';

@Component({
  selector: 'app-create-notification',
  templateUrl: './create-notification.component.html'
})
export class CreateNotificationComponent implements OnInit {

  public createNotificationForm: FormGroup;

  public bsValue: Date = new Date();
  private nextDate = new Date();
  public bsRangeValue: any;
  public constantDateFormat: string = ContentConstants.STANDARD_DATE_FORMAT;

  @Input()
  public systemNotification: SystemNotification = new SystemNotification();

  constructor(private logger: LoggerService,
              private formBuilder: FormBuilder,
              public systemNotificationService: SystemNotificationService,
              private navigationService: StateNavigationService) {

    this.nextDate.setDate(this.nextDate.getDate() + 14);
    this.bsRangeValue = [this.bsValue, this.nextDate];


  }

  public ngOnInit() {
    this.createForm();
  }

  private createForm() {
    this.createNotificationForm = this.formBuilder.group({
      systemNotificationNameControl: ['', Validators.required],
      systemNotificationTypeControl: ['', Validators.required],
      systemNotificationContentControl: ['', Validators.required],
      editSystemNotificationStartEndDateControl: ['', Validators.required],
      enabledCheckboxControl: ['']
    });
    this.systemNotification = new SystemNotification();


    this.createNotificationForm.setValue({
      systemNotificationNameControl: '',
      systemNotificationTypeControl: '',
      systemNotificationContentControl: '',
      editSystemNotificationStartEndDateControl: this.bsRangeValue,
      enabledCheckboxControl: false
    });


  }

  public saveSystemNotification() {
    if (!this.createNotificationForm.invalid) {
      this.systemNotification.displayType = this.createNotificationForm.controls['systemNotificationTypeControl'].value;
      this.systemNotification.content = this.createNotificationForm.controls['systemNotificationContentControl'].value;
      this.systemNotification.isActive = this.createNotificationForm.controls['enabledCheckboxControl'].value;
      this.systemNotification.name = this.createNotificationForm.controls['systemNotificationNameControl'].value;
      this.bsRangeValue = this.createNotificationForm.controls['editSystemNotificationStartEndDateControl'].value;
      this.systemNotification.startDate = this.bsRangeValue[0];
      this.systemNotification.endDate = this.bsRangeValue[1];
      this.systemNotificationService.createSystemNotification(this.systemNotification).subscribe((data) => {
        this.goToViewNotifications(true);
      });

    }
  }

  public goToViewNotifications(reload?: boolean) {
    this.navigationService.navigateToState(RouteConstants.NOTIFICATIONS_VIEW, reload);
  }

  public disallowSave(): boolean {
    return this.createNotificationForm.invalid;
  }

}
