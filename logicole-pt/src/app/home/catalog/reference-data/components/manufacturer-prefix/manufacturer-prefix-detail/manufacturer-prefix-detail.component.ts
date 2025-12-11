import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {Business} from '../../../../models/business.model';

@Component({
  selector: 'lc-manufacturer-prefix-detail',
  templateUrl: './manufacturer-prefix-detail.component.html'
})
export class ManufacturerPrefixDetailComponent implements OnInit {

  @ViewChild(NgForm) public manufacturerPrefixForm: NgForm;

  private readonly NEW_MANUFACTURER_PREFIX = 'Add New Manufacturer Prefix';
  private readonly EXISTING_MANUFACTURER_PREFIX = 'Edit Manufacturer Prefix';

  @Input() public manufacturerPrefix: Business;
  @Output() public canceled: EventEmitter<string> = new EventEmitter();
  @Output() public saved: EventEmitter<Business> = new EventEmitter();

  public title: string = this.EXISTING_MANUFACTURER_PREFIX;
  public isNewManufacturerPrefix: boolean = true;
  public visibility: boolean;

  constructor(private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.visibility = false;
  }

  public setType(isNew: boolean) {
    this.isNewManufacturerPrefix = isNew;
    this.title = this.isNewManufacturerPrefix ? this.NEW_MANUFACTURER_PREFIX : this.EXISTING_MANUFACTURER_PREFIX;
  }

  public setVisibility(visibility: boolean) {
    this.visibility = visibility;
  }

  public cancel() {
    this.visibility = false;
    this.canceled.emit('canceled');
  }

  public submit() {
    if (this.manufacturerPrefixForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.manufacturerPrefixForm));
    } else {
      this.saved.emit(this.manufacturerPrefix);
    }
  }

  public manufacturerPrefixUpperCase() {
    this.manufacturerPrefix.prefix = this.manufacturerPrefix.prefix.toUpperCase();
    this.manufacturerPrefix.prefix = this.manufacturerPrefix.prefix.replace(/\s/g, '').trim().substring(0, 5);
  }
}
