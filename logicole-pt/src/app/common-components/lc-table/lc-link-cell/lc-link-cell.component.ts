import {Component, ElementRef, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {LoggerService} from '../../../services/logger/logger.service';

@Component({
  selector: 'lc-link-cell',
  template: `<a href="javascript:void(0);" class="text-primary cursor-pointer" (click)="onClick()">{{ value }}</a>`
})
export class LcLinkCellComponent implements OnInit {
  @Input() public value: string | number;
  @Input() public rowData: any;
  @Output() public cellSelected = new EventEmitter<string>();

  constructor(private logger: LoggerService, private el: ElementRef) { }

  public ngOnInit() {}

  public onClick() {
    this.cellSelected.emit(this.rowData);
  }
}
