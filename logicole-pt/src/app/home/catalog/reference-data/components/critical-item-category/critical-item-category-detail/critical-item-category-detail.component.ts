import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {CriticalItemCategory} from '../../../../models/critical-item-category.model';
import {NgForm} from '@angular/forms';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';

@Component({
  selector: 'lc-critical-item-category-detail',
  templateUrl: './critical-item-category-detail.component.html'
})
export class CriticalItemCategoryDetailComponent implements OnInit {

  @ViewChild(NgForm) public criticalItemCategoryForm: NgForm;

  private readonly NEW_CRITICAL_ITEM_CATEGORY = 'Add New Critical Item Category';
  private readonly EXISTING_CRITICAL_ITEM_CATEGORY = 'Edit Critical Item Category';

  @Input() public criticalItemCategory: CriticalItemCategory;
  @Output() public canceled: EventEmitter<string> = new EventEmitter();
  @Output() public saved: EventEmitter<CriticalItemCategory> = new EventEmitter();
  @Output() public deleted: EventEmitter<CriticalItemCategory> = new EventEmitter();

  public title: string = this.EXISTING_CRITICAL_ITEM_CATEGORY;
  public isNewCriticalItemCategory: boolean = true;
  public visibility: boolean;

  constructor(private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit() {
    this.visibility = false;
    if (!this.criticalItemCategory) {
      this.criticalItemCategory = new CriticalItemCategory();
      this.title = this.NEW_CRITICAL_ITEM_CATEGORY;
    }
  }

  public setType(isNew: boolean) {
    this.isNewCriticalItemCategory = isNew;
    this.title = this.isNewCriticalItemCategory ? this.NEW_CRITICAL_ITEM_CATEGORY : this.EXISTING_CRITICAL_ITEM_CATEGORY;
  }

  public setVisibility(visibility: boolean) {
    this.visibility = visibility;
  }

  public cancel() {
    this.visibility = false;
    this.canceled.emit('canceled');
  }

  public submit() {
    if (this.criticalItemCategoryForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.criticalItemCategoryForm));
    } else {
      this.saved.emit(this.criticalItemCategory);
    }
  }

  public delete() {
    this.deleted.emit(this.criticalItemCategory);
  }
}
