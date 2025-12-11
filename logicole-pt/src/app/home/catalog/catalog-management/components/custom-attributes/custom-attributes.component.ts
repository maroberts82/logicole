import {AfterContentChecked, ChangeDetectionStrategy, Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {ProductIdentifier} from '@lc-app-models';
import {NotificationService} from '@lc-services/*';
import {CustomAttribute} from '../../../models/custom-attribute.model';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-custom-attributes',
  templateUrl: './custom-attributes.component.html'
})
export class CustomAttributesComponent implements OnInit, AfterContentChecked {
  @Input() public inputId: string;
  @Input() public label: string;
  @Input() public customAttributes: Array<CustomAttribute>;
  @Input() public isDisabled: boolean;
  @Input() public isReadonly: boolean;

  public showPanel: boolean = false;
  public topRowMode: string = '';
  public valueToDelete: string = 'need to fill this in';
  public selectedListItem: any = '';
  public selectedCustomAttribute: CustomAttribute;

  public listSummary: string = '';

  public customAttribute: CustomAttribute;
  public labels: any = {};

  constructor(private utilService: UtilService,
              private notificationService: NotificationService) {
    this.labels = {
      name: 'Name',
      value: 'Value'
    };
  }

  public ngOnInit(): void {
  }

  public ngAfterContentChecked(): void {
    this.updateListSummary();
  }

  public onClick() {
    this.showPanel = !this.showPanel;
  }

  public onSelectedListItemChanged(): void {
    if (this.selectedListItem) {
      this.selectedCustomAttribute = this.customAttributes.find(customAttribute => customAttribute.name === this.selectedListItem);
    } else {
      this.selectedCustomAttribute = null;
    }
  }

  public onAddButtonClicked() {
    this.topRowMode = 'add';
    this.customAttribute = new CustomAttribute();
  }

  public onConfirmAddButtonClicked() {
    const newObj = new CustomAttribute({
      name: this.safeTrim(this.customAttribute.name),
      value: this.safeTrim(this.customAttribute.value)
    });

    if (this.utilService.isStringNullOrEmpty(newObj.name)) {
      this.notificationService.errorMsg('A name must be specified.');
    } else if (this.nameIsUnique(newObj)) {
      this.customAttributes.push(newObj);
      this.customAttribute = null;
      this.topRowMode = null;
    } else {
      this.notificationService.errorMsg('The name \'' + newObj.name + '\' already exists in the list.');
    }
  }

  public onCancelAddButtonClicked() {
    this.topRowMode = null;
  }

  public onEditButtonClicked() {
    const selectedItem = this.selectedCustomAttribute;
    this.customAttribute = new CustomAttribute({
      'name': selectedItem.name,
      'value': selectedItem.value,
    });
    this.topRowMode = 'update';
  }

  public onConfirmUpdateButtonClicked() {
    if (this.nameIsUnique(this.customAttribute)) {
      this.topRowMode = null;
      const selectedItem = this.selectedCustomAttribute;
      selectedItem.name = this.customAttribute.name;
      selectedItem.value = this.customAttribute.value;
      this.customAttribute = null;
      this.selectedListItem = null;
      this.selectedCustomAttribute = null;
    } else {
      this.notificationService.errorMsg('The name \'' + this.customAttribute.name + '\' already exists in the list.');
    }
  }

  public onCancelUpdateButtonClicked() {
    this.topRowMode = null;
    this.selectedListItem = null;
    this.selectedCustomAttribute = null;
  }

  public onDeleteButtonClicked() {
    this.valueToDelete = this.selectedCustomAttribute.name;
    this.topRowMode = 'delete';
  }

  public onDeleteYesButtonClicked() {
    this.topRowMode = null;
    const productIndex = this.customAttributes.findIndex(customAttribute => customAttribute.name === this.selectedListItem);
    this.customAttributes.splice(productIndex, 1);
    this.selectedCustomAttribute = null;
    this.selectedListItem = null;
  }

  public onDeleteNoButtonClicked() {
    this.topRowMode = null;
    this.selectedCustomAttribute = null;
    this.selectedListItem = null;
  }

  public onNameChanged() {
    this.customAttribute.name = this.customAttribute.name.trim();
  }

  public onValueChanged() {
    this.customAttribute.value = this.customAttribute.value.trim();
  }

  private updateListSummary() {
    if (!this.utilService.isNullOrUndefined(this.customAttributes)) {
      this.listSummary = this.customAttributes.length + ' items.';
    }
  }

  private safeTrim(value: string): string {
    if (!this.utilService.isNullOrEmpty(value)) {
      value = value.trim();
    }
    return value;
  }

  private nameIsUnique(newObj: CustomAttribute): boolean {
    let isUnique: boolean = true;
    const newIdentifier: string = newObj.name;
    if (this.utilService.isStringNullOrEmpty(newIdentifier)) {
      isUnique = false;
    } else {
      for (let i = 0; i < this.customAttributes.length; i++) {
        const item: any = this.customAttributes[i];
        const identifier: string = item.name;
        if (!this.utilService.isStringNullOrEmpty(identifier)) {
          if (identifier.toLowerCase() === newIdentifier.toLowerCase()) {
            isUnique = false;
            break;
          }
        }
      }
    }
    return isUnique;
  }
}
