import {Component, ElementRef, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {LoggerService} from '../../../services/logger/logger.service';

@Component({
  selector: 'lc-checkbox-cell',
  template: `<input type="checkbox" [checked]= selected (click)="onClick()" />`
  })
export class LcCheckboxCellComponent implements OnInit {

  @Input() public value: string | number;
  @Input() public selected: boolean;
  @Input() public rowData: any;
  @Output() public cellSelected = new EventEmitter<string>();
  @Output() public valueChange = new EventEmitter<boolean>();

  constructor(private logger: LoggerService, private el: ElementRef) { }

  public ngOnInit() {}

  public onClick() {
    this.cellSelected.emit(this.rowData);
    this.selected = !this.selected;
    this.valueChange.emit(this.selected);
  }
}
