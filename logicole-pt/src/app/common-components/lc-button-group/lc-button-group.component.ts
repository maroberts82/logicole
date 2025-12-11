import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {InputConfiguration} from '../../models/input-configuration.model';

@Component({
  selector: 'lc-button-group',
  templateUrl: './lc-button-group.component.html',
  styles: []
})
export class LcButtonGroupComponent implements OnInit {

  public changeValue: string;

  private selectedValues: Array<string>;

  @Input() public buttonGroupId: string;

  @Input() public buttonId: string;

  @Input() public containerClasses: string;

  @Input() public showLabel: boolean = false;

  @Input() public buttonGroupLabel: string;

  @Input() public buttonGroupTitle: string;

  @Input() public buttonGroupData: Array<InputConfiguration>;

  @Input() public preSelectedButtons: Array<string>;

  @Input() public titleAsTooltip: boolean;

  @Input() public tooltipPlacement: string = 'auto';

  @Output() public groupValuesChanged: EventEmitter<Array<string>> = new EventEmitter<Array<string>>();


  constructor() {
  }

  public ngOnInit() {
    this.selectedValues = new Array<string>();
    this.preSelectButtons();
  }

  public setSelectedValue(value: string) {
    this.changeValue = value;
    const index = this.selectedValues.indexOf(value);
    if (index > -1) {
      this.selectedValues.splice(index, 1);
    } else {
      this.selectedValues.push(value);
    }
    this.emitSelectedValues();
  }

  public itemSelected(value: string): boolean {
    const index = this.selectedValues.indexOf(value);
    return index > -1;
  }

  private preSelectButtons() {
    if (this.preSelectedButtons && this.preSelectedButtons.length > 0) {
      this.preSelectedButtons.forEach((button: string) => {
        this.setSelectedValue(button);
      });
    }
  }

  private emitSelectedValues() {
    this.groupValuesChanged.emit(this.selectedValues);
  }

}
