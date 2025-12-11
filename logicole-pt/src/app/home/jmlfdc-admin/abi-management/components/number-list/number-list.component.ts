import {AfterContentChecked, Component, Input, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {UtilService} from '../../../../../services/util.service';

@Component({
  selector: 'lc-number-list',
  templateUrl: './number-list.component.html'
})
export class NumberListComponent implements OnInit, AfterContentChecked {

  @Input()
  public slId: string;
  @Input()
  public slLabel: string;
  @Input()
  public slModel: Array<number>;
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
  public numberListSummary: string = '0 items.';
  public showPanel: boolean = false;
  public newValue: number = 0;
  public editValue: number = 0;
  public topRowMode: string = null;
  public selectedValues: Array<number> = [];

  constructor(private logger: LoggerService,
              private notificationService: NotificationService,
              private utilService: UtilService) {
  }

  public ngOnInit(): void {
    this.resetValues();
  }

  public ngAfterContentChecked(): void {
    this.updateNumberListSummary();
  }

  public onClick() {
    this.showPanel = !this.showPanel;
  }

  public onAddValueButtonClicked() {
    let okayToAdd = true;
    if (this.slPreventDuplicates) {
      if (this.utilService.listContainsNumber(this.slModel, this.newValue)) {
        this.notificationService.errorMsg('The value already exists in the list.');
        okayToAdd = false;
      }
    }
    if (okayToAdd) {
      this.slModel.push(this.newValue);
      this.newValue = null;
      this.topRowMode = null;
    }
    this.updateNumberListSummary();
  }

  public onCancelAddValueButtonClicked() {
    this.newValue = null;
    this.topRowMode = null;
  }

  public onAddButtonClicked() {
    this.newValue = null;
    this.topRowMode = 'add';
  }

  public onEditButtonClicked() {
    this.editValue = this.selectedValues[0];
    this.topRowMode = 'update';
  }

  public onDeleteButtonClicked() {
    this.topRowMode = 'delete';
  }

  public onUpdateValueButtonClicked() {
    const selectedValue = this.selectedValues[0];
    const index = this.slModel.indexOf(selectedValue);
    this.slModel.splice(index, 1, this.editValue);
    this.topRowMode = null;
    this.editValue = null;
  }

  public onCancelUpdateValueButtonClicked() {
    this.topRowMode = null;
    this.editValue = null;
  }

  public onDeleteYesButtonClicked() {
    this.topRowMode = null;
    this.selectedValues.forEach(value => {
      const indexOf = this.slModel.indexOf(value);
      this.slModel.splice(indexOf, 1);
    });
    this.selectedValues = [];
    this.updateNumberListSummary();
  }

  public onDeleteNoButtonClicked() {
    this.topRowMode = null;
  }

  private resetValues(): void {
    this.newValue = 0;
    this.editValue = 0;
  }

  private updateNumberListSummary() {
    if (this.slModel !== null && typeof this.slModel !== 'undefined') {
      this.numberListSummary = this.slModel.length + ' items.';
    }
  }

  public onSelectionChanged(): void {
    this.topRowMode = null;
    this.newValue = null;
    this.editValue = null;
  }

}
