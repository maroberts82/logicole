import {AfterContentChecked, Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../../services/util.service';
import {CatalogService} from '../../../../catalog-management/services/catalog.service';

@Component({
  selector: 'lc-string-list-builder',
  templateUrl: './string-list-builder.component.html'
})
export class StringListBuilderComponent implements OnInit, AfterContentChecked {

  @Input() public slId: string;
  @Input() public slLabel: string;
  @Input() public slModel: Array<string>;
  @Input() public slDisabled: boolean;
  @Input() public slPreventDuplicates: boolean;
  @Input() public slValueMaxLength: number;
  @Input() public slPattern: string;
  @Input() public slPatternMessage: string;
  @Input() public slTooltip: string;
  @Input() public applyCasingWithExceptions: boolean = false;
  @Input() public uppercaseInput: boolean = false;
  @Input() public isReadOnly: boolean = false;
  @Output()
  public slModelUpdated: EventEmitter<any[]> = new EventEmitter<any[]>();

  public stringListSummary: string = '0 items.';
  public showPanel: boolean = false;
  public newValueText: string = '';
  public editValueText: string = '';
  public topRowMode: string = null;
  public selectedValues: Array<string> = [];
  public addValueButtonIsDisabled: boolean = true;
  public updateValueButtonIsDisabled: boolean = true;

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private catalogService: CatalogService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.resetValues();
  }

  public ngAfterContentChecked(): void {
    this.updateStringListSummary();
  }

  public onClick() {
    this.showPanel = !this.showPanel;
  }

  public onAddValueButtonClicked() {
    if (this.uppercaseInput) {
      this.newValueText = this.newValueText.toUpperCase();
      this.addNewValueToList(this.newValueText);
    } else if (this.applyCasingWithExceptions) {
      this.catalogService.applyCasingAndSubstitutionRules(this.newValueText).subscribe((response) => {
        this.addNewValueToList(response);
      });
    } else {
      this.addNewValueToList(this.newValueText);
    }
    this.newValueText = null;
    this.setAddValueButtonIsDisabled(this.newValueText);

    this.slModelUpdated.emit(this.slModel);
  }

  public onCancelAddValueButtonClicked() {
    this.newValueText = null;
    this.topRowMode = null;
    this.setAddValueButtonIsDisabled(this.newValueText);
  }

  public onAddButtonClicked() {
    this.newValueText = null;
    this.topRowMode = 'add';
    this.setAddValueButtonIsDisabled(this.newValueText);
  }

  public onEditButtonClicked() {
    this.editValueText = this.selectedValues[0];
    this.topRowMode = 'update';
  }

  public onDeleteButtonClicked() {
    this.topRowMode = 'delete';
  }

  public onUpdateValueButtonClicked() {
    if (this.uppercaseInput) {
      this.editValueText = this.editValueText.toUpperCase();
      this.updateValueToList(this.editValueText);
    } else if (this.applyCasingWithExceptions) {
      this.catalogService.applyCasingAndSubstitutionRules(this.editValueText).subscribe((response) => {
        this.updateValueToList(response);
        this.selectedValues = [];
      });
    } else {
      this.updateValueToList(this.editValueText);
      this.selectedValues = [];
    }
    this.editValueText = null;
    this.setUpdateValueButtonIsDisabled(this.editValueText);

  }

  public onCancelUpdateValueButtonClicked() {
    this.topRowMode = null;
    this.editValueText = null;
    this.selectedValues = [];
    this.setUpdateValueButtonIsDisabled(this.editValueText);
  }

  public onDeleteYesButtonClicked() {
    this.topRowMode = null;
    this.selectedValues.forEach(value => {
      const indexOf = this.slModel.indexOf(value);
      this.slModel.splice(indexOf, 1);
    });
    this.selectedValues = [];
    this.updateStringListSummary();
  }

  public onDeleteNoButtonClicked() {
    this.topRowMode = null;
  }

  public onPasteToAddValue(event: ClipboardEvent): void {
    const pastedData: string = event.clipboardData.getData('text');
    this.setAddValueButtonIsDisabled(pastedData);
  }

  public onPasteToEditValue(event: ClipboardEvent): void {
    const pastedData: string = event.clipboardData.getData('text');
    this.setUpdateValueButtonIsDisabled(pastedData);
  }

  public onAddTextValueCallback(): void {
    this.setAddValueButtonIsDisabled(this.newValueText)
  }

  public onEditTextValueCallback(): void {
    this.setUpdateValueButtonIsDisabled(this.editValueText);
  }

  private setAddValueButtonIsDisabled(value: string): void {
    this.addValueButtonIsDisabled = true;
    if (!this.utilService.isNullOrEmpty(value)) {
      this.addValueButtonIsDisabled = false;
    }
  }

  private setUpdateValueButtonIsDisabled(value: string): void {
    this.updateValueButtonIsDisabled = true;
    if (!this.utilService.isNullOrEmpty(value)) {
      this.updateValueButtonIsDisabled = false;
    }
  }

  private resetValues(): void {
    this.newValueText = '';
    this.editValueText = '';
    this.setAddValueButtonIsDisabled(this.newValueText);
    this.setUpdateValueButtonIsDisabled(this.editValueText);
  }

  private updateStringListSummary() {
    if (this.slModel !== null && typeof this.slModel !== 'undefined') {
      this.stringListSummary = this.slModel.length + ' items.';
    }
    if (this.slModel === null || typeof this.slModel === 'undefined'){
      this.stringListSummary = '0 items.';
    }
  }

  public onSelectionChanged(): void {
    this.topRowMode = null;
    this.newValueText = null;
    this.editValueText = null;
    this.setAddValueButtonIsDisabled(this.newValueText);
    this.setUpdateValueButtonIsDisabled(this.editValueText);
  }

  private addNewValueToList(newValue: string): void {
    if (this.utilService.isNullOrUndefined(this.slModel)){
      this.slModel = [];
    }
    let okayToAdd = true;
    if (this.slPreventDuplicates) {
      if (this.utilService.listContainsString(this.slModel, newValue)) {
        this.notificationService.errorMsg('The value \'' + newValue + '\' already exists in the list.');
        okayToAdd = false;
      }
    }
    if (okayToAdd) {
      this.slModel.push(newValue);
      this.newValueText = null;
      this.topRowMode = null;
    }
    this.updateStringListSummary();
  }

  private updateValueToList(updatedValue: string) {
    let okayToUpdate = true;
    if (this.slPreventDuplicates) {
      if (this.utilService.listContainsString(this.slModel, updatedValue)) {
        this.notificationService.errorMsgWithHtml('The value \'' + updatedValue + '\' already exists in the list.');
        okayToUpdate = false;
      }
    }
    if (okayToUpdate) {
      const selectedValue = this.selectedValues[0];
      const index = this.slModel.indexOf(selectedValue);
      this.slModel.splice(index, 1, updatedValue);
      this.topRowMode = null;
      this.editValueText = null;
    }
  }
}
