import {AfterContentChecked, Component, Input, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-string-list',
  templateUrl: './string-list.component.html'
})
export class StringListComponent implements OnInit, AfterContentChecked {

  @Input()
  public slId: string;
  @Input()
  public slLabel: string;
  @Input()
  public slModel: Array<string>;
  @Input()
  public slDisabled: boolean;
  @Input()
  public slPreventDuplicates: boolean;
  @Input()
  public slValueMaxLength: number;
  @Input()
  public slPattern: string;
  @Input()
  public slPatternMessage: string;
  @Input()
  public slTooltip: string;
  public stringListSummary: string = '0 items.';
  public showPanel: boolean = false;
  public newValueText: string = '';
  public editValueText: string = '';
  public topRowMode: string = null;
  public selectedValues: Array<string> = [];

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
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
    let okayToAdd = true;
    if (this.slPreventDuplicates) {
      if (this.utilService.listContainsString(this.slModel, this.newValueText)) {
        this.notificationService.errorMsg('The value already exists in the list.');
        okayToAdd = false;
      }
    }
    if (okayToAdd) {
      this.slModel.push(this.newValueText);
      this.newValueText = null;
      this.topRowMode = null;
    }
    this.updateStringListSummary();
  }

  public onCancelAddValueButtonClicked() {
    this.newValueText = null;
    this.topRowMode = null;
  }

  public onAddButtonClicked() {
    this.newValueText = null;
    this.topRowMode = 'add';
  }

  public onEditButtonClicked() {
    this.editValueText = this.selectedValues[0];
    this.topRowMode = 'update';
  }

  public onDeleteButtonClicked() {
    this.topRowMode = 'delete';
  }

  public onUpdateValueButtonClicked() {
    const selectedValue = this.selectedValues[0];
    const index = this.slModel.indexOf(selectedValue);
    this.slModel.splice(index, 1, this.editValueText);
    this.topRowMode = null;
    this.editValueText = null;
  }

  public onCancelUpdateValueButtonClicked() {
    this.topRowMode = null;
    this.editValueText = null;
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

  private resetValues(): void {
    this.newValueText = '';
    this.editValueText = '';
  }

  private updateStringListSummary() {
    if (this.slModel !== null && typeof this.slModel !== 'undefined') {
      this.stringListSummary = this.slModel.length + ' items.';
    }
  }

  public onSelectionChanged(): void {
    this.topRowMode = null;
    this.newValueText = null;
    this.editValueText = null;
  }

}
