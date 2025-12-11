import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {AttributeCasing} from '../../../../models/attribute-casing.model';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';

@Component({
  selector: 'lc-attribute-casing-detail',
  templateUrl: './attribute-casing-detail.component.html'
})
export class AttributeCasingDetailComponent implements OnInit {

  @ViewChild(NgForm) public attributeCasingForm: NgForm;

  private readonly NEW_ATTRIBUTE_CASING = 'Add New Attribute Casing';
  private readonly EXISTING_ATTRIBUTE_CASING = 'Edit Attribute Casing';

  @Input() public attributeCasing: AttributeCasing;
  @Output() public canceled: EventEmitter<string> = new EventEmitter();
  @Output() public saved: EventEmitter<AttributeCasing> = new EventEmitter();
  @Output() public deleted: EventEmitter<AttributeCasing> = new EventEmitter();

  public title: string = this.EXISTING_ATTRIBUTE_CASING;
  public isNewAttributeCasing: boolean = true;
  public visibility: boolean;

  constructor(private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.visibility = false;
    if (!this.attributeCasing) {
      this.attributeCasing = new AttributeCasing();
      this.title = this.NEW_ATTRIBUTE_CASING;
    }
  }

  public setType(isNew: boolean) {
    this.isNewAttributeCasing = isNew;
    this.title = this.isNewAttributeCasing ? this.NEW_ATTRIBUTE_CASING : this.EXISTING_ATTRIBUTE_CASING;
  }

  public setVisibility(visibility: boolean) {
    this.visibility = visibility;
  }

  public cancel() {
    this.visibility = false;
    this.canceled.emit('canceled');
  }

  public submit() {
    if (this.attributeCasingForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.attributeCasingForm));
    } else {
      this.saved.emit(this.attributeCasing);
    }
  }

  public delete() {
    this.deleted.emit(this.attributeCasing);
  }

  public searchWordUpperCase() {
    this.attributeCasing.searchWord = this.attributeCasing.searchWord.toUpperCase();
  }
}
