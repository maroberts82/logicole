import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';

import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {Business} from "../../../../models/business.model";
import {BusinessMergeComponent} from "../business-merge/business-merge.component";

@Component({
  selector: 'lc-business-detail',
  templateUrl: './business-detail.component.html'
})
export class BusinessDetailComponent implements OnInit {

  @ViewChild(NgForm) public businessNameForm: NgForm;

  private readonly NEW_BUSINESS_NAME = 'Add New Business';
  private readonly EXISTING_BUSINESS_NAME = 'Edit Business';

  @Input() public business: Business;
  @Output() public canceled: EventEmitter<string> = new EventEmitter();
  @Output() public saved: EventEmitter<Business> = new EventEmitter();
  @Output() public deleted: EventEmitter<Business> = new EventEmitter();
  @Output() public setManufacturerModeCallBack = new EventEmitter();

  public title: string = this.EXISTING_BUSINESS_NAME;
  public isNewBusinessName: boolean = true;
  public visibility: boolean;

  constructor(private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.visibility = false;
    if (this.utilService.isNullOrUndefined(this.business?.associatedBusinessNames)){
      this.business.associatedBusinessNames = [];
    }

  }

  public setType(isNew: boolean) {
    this.isNewBusinessName = isNew;
    this.title = this.isNewBusinessName ? this.NEW_BUSINESS_NAME : this.EXISTING_BUSINESS_NAME;
    }

  public setVisibility(visibility: boolean) {
    this.visibility = visibility;
  }

  public cancel() {
    this.visibility = false;
    this.canceled.emit('canceled');
  }

  public submit() {
    if (this.businessNameForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.businessNameForm));
    } else {
      this.saved.emit(this.business);
    }
  }

  public delete() {
    this.deleted.emit(this.business);
  }
}
