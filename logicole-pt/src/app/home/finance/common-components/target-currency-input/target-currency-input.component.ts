import {Component, OnInit, Input, Output, EventEmitter} from '@angular/core';
import {CurrencyPipe} from '@angular/common';

@Component({
  selector: 'lc-target-currency-input',
  templateUrl: './target-currency-input.component.html'
})
export class TargetCurrencyInputComponent implements OnInit {

  @Input() public data: number = 0;
  @Input() public inputId: string;
  @Input() public label: string = 'Target';
  @Input() public isRequired: boolean;
  @Input() public isReadOnly: boolean;
  @Input() public title: string;
  @Input() public showLabel: boolean = true;
  @Input() public showParent: boolean = false;
  @Input() public hasParentTarget: boolean = false;
  @Input() public hasParentAvailableBalance: boolean = false;
  @Input() public parentDisplay: string = 'Parent';
  @Input() public parentTarget: number = 0;
  @Input() public parentAvailableBalance: number = 0;
  @Input() public totalUsage: number = 0;
  @Output() public callback = new EventEmitter<number>();
  @Output() public isValueValid = new EventEmitter<boolean>();

  public originalTarget: number = 0;
  public targetValid: boolean = true;
  public valueValid: boolean = true;
  public output: number = 0;
  public errorMessage: string;

  constructor(private currencyPipe: CurrencyPipe) { }

  public ngOnInit() {
    this.originalTarget = this.data;
  }

  public emitOutput(){
    this.callback.emit(this.output);
    this.isValueValid.emit(this.targetValid);
  }

  public isValid(){
    this.targetValid = this.valueValid;

    if (this.valueValid) {
      let amountToValidate = this.output;
      if (this.originalTarget > 0) {
        amountToValidate = this.output - this.originalTarget;
      }

      if (this.output < this.totalUsage) {
        this.targetValid = false;
        this.errorMessage = 'New target amount is less than the amount already spent.';
      } else if (this.hasParentAvailableBalance && amountToValidate > this.parentAvailableBalance) {
          this.targetValid = false;
          this.errorMessage = 'New target amount exceeds ' + this.parentDisplay + ' available balance.';
      } else if (this.hasParentTarget && this.output > this.parentTarget) {
          this.targetValid = false;
          this.errorMessage = 'New target amount exceeds ' + this.parentDisplay + ' target.';
      } else {
        this.errorMessage = '';
      }
    } else {
      this.errorMessage = '';
    }
    // Send the data back to the object
    this.emitOutput();
  }

  public onCallBack(event: number) {
    this.output = event;
  }

  public onValueValid(event: boolean) {
    if (this.output !== undefined) {
      this.valueValid = event;
      this.isValid();
    }
  }
}
