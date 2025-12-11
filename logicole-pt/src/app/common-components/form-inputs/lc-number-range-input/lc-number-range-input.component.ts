import {Component, ElementRef, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {StepType} from './step-type.enum';

@Component({
  selector: 'lc-number-range-input',
  templateUrl: './lc-number-range-input.component.html'
})
export class LcNumberRangeInputComponent implements OnInit {

  @Input() public stepType: number = StepType.Integer;

  @Input() public fromInputId: string = 'fromInput';
  @Input() public toInputId: string = 'toInput';

  @Input() public fromInputTitle: string = 'Lower number';
  @Input() public toInputTitle: string = 'Higher number';

  @Input() public fromInputPlaceholder: string = '';
  @Input() public toInputPlaceholder: string = '';

  @Input() public fromInputMin: number = 0;
  @Input() public toInputMin: number = 0;

  @Input() public fromInputMax: number = 1000000;
  @Input() public toInputMax: number = 1000000;

  @Input() public fromInputIsRequired: boolean = false;
  @Input() public toInputIsRequired: boolean = false;

  @Output() public fromInputCallback = new EventEmitter<number>();
  @Output() public toInputCallback = new EventEmitter<number>();

  @ViewChild('fromInputElement') public fromInputElement: ElementRef;
  @ViewChild('toInputElement') public toInputElement: ElementRef;

  public minimum: number;
  public maximum: number;
  public userSpecifiedMin: number;
  public userSpecifiedMax: number;
  public selectedValue: number;

  constructor() {
  }

  public ngOnInit(): void {
    this.userSpecifiedMin = null;
    this.userSpecifiedMax = null;
  }

  public reset(): void {
    this.ngOnInit();
  }

  public updateFromNumber($event: any) {
    this.fromInputCallback.emit($event);
  }

  public updateToNumber($event: any) {
    this.toInputCallback.emit($event);
  }
}
