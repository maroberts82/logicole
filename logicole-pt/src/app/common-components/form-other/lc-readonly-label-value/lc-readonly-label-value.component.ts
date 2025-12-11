import {Component, EventEmitter, Input, Output} from '@angular/core';

@Component({
  selector: 'lc-readonly-label-value',
  templateUrl: './lc-readonly-label-value.component.html'
})
export class LcReadonlyLabelValueComponent {

  @Input() public label: string;
  @Input() public value: string;
  @Input() public valueClasses: string;
  @Input() public isValueClickable: boolean = false;
  @Output() public click: EventEmitter<void> = new EventEmitter<void>();

  constructor() {
  }

  public onValueClicked() {
    this.click.emit();
  }
}
