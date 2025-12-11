import {Component, DoCheck, ElementRef, EventEmitter, forwardRef, Injector, Input, OnChanges, OnInit, Output, Renderer2, SimpleChanges, ViewChild} from '@angular/core';
import {AbstractControl, ControlValueAccessor, FormControl, NG_VALIDATORS, NG_VALUE_ACCESSOR, NgControl, ValidationErrors, Validators} from '@angular/forms';
import {LoggerService} from '@lc-services/*';

/*
 Description:  This component provides an input for accepting formatted number values.

 Usage: Include this component in your page, with the possible following attributes:
 <lc-number-formatted-input
 [(ngModel)]="account.maxPrice"
 [inputId]="'maxOrderPrice'"
 [label]="'Maximum Order Limit'"
 [isRequired]="true"
 (callback)="account.maxPrice = $event"
 (isValueValid)="isMaxOrderLimitValid = $event"
 [isReadOnly]="false"
 [name]="'The maximum amount of the order'"
 [hideLabel]="false"
 [max]="9999999.99"
 [min]="10"
 [maxDecimalPlaces]="6"
 [typeRightToLeft]="true"
 #maxOrderPrice="ngModel" name="maxOrderPrice"
 >
 </lc-number-formatted-input>


 Explained:
 <lc-number-formatted-input
 [(ngModel)]="account.maxPrice"                   ==> your local variable with the initial value
 [inputId]="'maxOrderPrice'"                      ==> id/name (html attributes) that you want to associate with this input
 [label]="'Maximum Order Limit'"                  ==> name to display above the entry or empty string to hide tht name
 [isRequired]="true"                              ==> if true, displays a red asterisk next to the field
 (callback)="account.maxPrice = $event"           ==> your local variable will receive updates via this event
 (isValueValid)="isMaxOrderLimitValid = $event"   ==> boolean variable that accepts if the value entered is valid: true(valid) or false(not valid)
 [isReadOnly]="false"                             ==> if true, the field is disabled
 [name]="'The maximum amount of the order'"      ==> mouse-over text
 [hideLabel]="false"                              ==> OPTIONAL - default is true, the label will appear above the input
 [max]="1000"                                     ==> OPTIONAL - default is 999999999.99
 [min]="10"                                       ==> OPTIONAL - default is 0
 [maxDecimalPlaces]="6"                           ==> OPTIONAL - default is 3
 [typeRightToLeft]="true"                         ==> OPTIONAL - default is false
 #maxOrderPrice="ngModel" name="maxOrderPrice"    ==> OPTIONAL (but recommended) access the input in your controller via @ViewChild('maxOrderPrice') maxOrderPrice: NgControl
 >
 </lc-number-formatted-input>

 */

@Component({
  selector: 'lc-number-formatted-input',
  templateUrl: './lc-number-formatted-input.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcNumberFormattedInputComponent),
      multi: true
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => LcNumberFormattedInputComponent),
      multi: true
    }
  ]
})
export class LcNumberFormattedInputComponent implements ControlValueAccessor, OnInit, OnChanges, DoCheck {

  // TODO: Is lcValue really necessary. It looks like it is only used for null checks.
  @Input() public lcValue: number = 0;
  @Input() public inputId: string;
  @Input() public label: string;
  @Input() public max: number = 99999999999999.99;
  @Input() public min: number = 0;
  @Input() public maxDecimalPlaces: number = 3;
  @Input() public typeRightToLeft: boolean = false;
  public inputValid: boolean = true;
  public output: number;
  public stringValue: string;
  @Input() public isRequired: boolean;
  @Input() public isReadOnly: boolean;
  @Input() public title: string = '';
  @Input() public hideLabel: boolean;
  @Output() public callback = new EventEmitter<number>();
  @Output() public isValueValid = new EventEmitter<boolean>();

  @ViewChild('numberFormattedValue', {static: true}) public numberFormattedValue;
  @ViewChild('numberFormattedValue', {read: ElementRef, static: true}) public element: ElementRef;
  private parentControl: FormControl;

  public errorDisplayMsg: string = '';

  public onTouched: any = () => {};
  public onChange: any = () => {};

  constructor(private injector: Injector,
              private logger: LoggerService,
              private renderer: Renderer2) {
  }

  public get validator() {
    return Validators.compose([Validators.required]);
  }

  public ngOnInit(): void {
    this.validateRequiredAttributes();

    // Get an instance of the parent control
    // We can delete this injector logic and the updateFormControlStateFromParent() function
    // if Angular ever implements this feature request: https://github.com/angular/angular/issues/17736
    const ngControl: NgControl = this.injector.get(NgControl, null);
    if (ngControl) {
      this.parentControl = ngControl.control as FormControl;
    } else {
      this.logger.warn('lc-number-formatted-input component is missing form control binding for \'' + this.label + '\' field. Please use [(ngModel)].');
    }

    if (this.lcValue != null) {
      this.stringValue = this.lcValue.toString();
      this.initFormat();
    }
  }

  public ngDoCheck(): void {
    // If you set a control's validity state via the parent's controller using this.myForm.form.controls['myControl'].markAsPristine(), markAsDirty(), markAsTouched(), or markAsUntouched(),
    // this function will automatically set the same state here in the child, which keeps parent and child synchronized
    this.updateFormControlStateFromParent();
  }

  private validateRequiredAttributes(): void {
    if (!this.inputId) {
      this.logger.warn('lc-number-formatted-input requires an inputId');
    }
    if (!this.label) {
      this.logger.warn('lc-number-formatted-input requires a label. Set "hideLabel" to true, if needed');
    }
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (this.lcValue !== null && changes.lcValue && !changes.lcValue.firstChange && this.lcValue !== this.output) {
      this.stringValue = this.lcValue.toString();
      this.formatString();
    }
    this.emitOutput();

    const isRequiredChanges = changes['isRequired'];
    const isReadOnlyChanges = changes['isReadOnly'];
    if ((isRequiredChanges != null && isRequiredChanges.currentValue !== isRequiredChanges.previousValue)
      || (isReadOnlyChanges != null && isReadOnlyChanges.currentValue !== isReadOnlyChanges.previousValue)) {
      this.onChange(this.lcValue);
    }
  }

  public initFormat(): void {
    if (!(this.stringValue === null || this.stringValue === '' || this.stringValue === undefined)) {
      // Have to remove the ',' to format
      const noCommas = this.stringValue.replace(/\,/g, '');
    }
  }

  // If the value is null, we want to show '0.00' on the input to the user as they start typing
  // This is called when the user clicks the input and it receives focus
  public initValue(): void {
    if (this.typeRightToLeft) {
      if (this.stringValue === null || this.lcValue === null) {
        this.stringValue = '0.00';
      }
    }
  }

  public emitOutput(): void {
    this.onChange(this.output);
    this.callback.emit(this.output);
    this.isValueValid.emit(this.inputValid);
  }

  public formatString(): void {
    // Have to remove the ',' to format
    const noCommas = this.stringValue.replace(/\,/g, '');
  }

  public formatStringFromRight(inputToFormat): void {
    this.stringValue = (parseInt(inputToFormat.replace(/[^0-9]/g, ''), 10) / 100).toLocaleString('en-US', {minimumFractionDigits: 2});
    // This is here because can't check limits from the right until the user has stopped typing
    if (!this.isInLimits(+this.stringValue.replace(/\,/g, ''))) {
      this.inputValid = false;
    }
    if (this.inputValid) {
      // We have to do this again because the line before adds ','
      this.output = +this.stringValue.replace(/\,/g, '');
    } else {
      this.output = null;
    }

  }

  public isInLimits(input): boolean {
    let good = true;
    if (input < this.min || this.max < input) {
      good = false;
    }
    return good;
  }

  // We can remove this function after we convert all inputs to use [(ngModel)] instead of [lcValue]
  public isValid(): void {
    this.inputValid = true;

    if (!(this.stringValue === null || this.stringValue === '' || this.stringValue === undefined)) {
      // Have to remove the ',' to check to see if there's any letters or special characters which are invalid
      const noCommasToValidate = this.stringValue.replace(/\,/g, '');

      if (!this.typeRightToLeft) {
        // check if there's too many decimal places
        if (this.stringValue.indexOf('.') > -1 && (this.stringValue.indexOf('.') < this.stringValue.length - (this.maxDecimalPlaces + 1))) {
          this.inputValid = false;
        }
        // The + converts a string to a number, check if it's outside the limits
        if (!this.isInLimits(+noCommasToValidate)) {
          this.inputValid = false;
        }
      }

      // If the value contains chars it can't be parsed
      if (Number.isNaN(Number(noCommasToValidate))) {
        this.inputValid = false;
      }

      if (this.inputValid && !this.typeRightToLeft) {
        this.output = +noCommasToValidate;
      }
      if (this.inputValid && this.typeRightToLeft) {
        this.formatStringFromRight(noCommasToValidate);
      }
    } else {
      if (this.isRequired) {
        this.inputValid = false;
      } else {
        this.output = null;
      }
    }

    if (!this.inputValid) {
      this.output = null;
    }
    // Send the lcValue back to the object
    this.emitOutput();
  }

  public getClasses(): string {
    let returnClasses = '';
    if (this.typeRightToLeft) {
      returnClasses = returnClasses + ' text-right';
    }
    return returnClasses;
  }

  // This keeps the cursor to the right of the input
  public setCursor(): void {
    if (this.typeRightToLeft && this.stringValue) {
      const input = this.element.nativeElement;
      input.selectionStart = this.stringValue.length;
      input.selectionEnd = this.stringValue.length;
    }
  }

  public writeValue(newValue: any): void {
    if (newValue != null) {
      this.stringValue = newValue.toString();
      this.formatString();
    } else {
      this.stringValue = '';
    }
  }

  public registerOnChange(fn: () => void): void {
    this.onChange = fn;
  }

  public registerOnTouched(fn: () => void): void {
    this.onTouched = fn;
  }

  public setDisabledState(isDisabled: boolean): void {
    this.renderer.setProperty(this.element.nativeElement, 'disabled', isDisabled);
  }

  public validate(ctrl: AbstractControl): ValidationErrors | null {
    return this.checkValidation(ctrl);
  }

  public checkValidation(ctrl: AbstractControl) {
    const error: ValidationErrors = this.validator(ctrl);
    let err = null;

    if (this.isRequired && !this.isReadOnly && (this.stringValue == null || this.stringValue === '')) {
      if (error != null) {
        if (error.required != null) {
          // This is the message we display under the input field
          this.errorDisplayMsg = 'Field is required.';

          // This is the message inside this.numberFormattedValue.errors that developers can display when the user submits the form, etc if they want
          err = {
            requiredFieldError: {
              errorMsg: this.label + ' is a required field.'
            }
          };
        }
      }
    } else if (!(this.stringValue === null || this.stringValue === '' || this.stringValue === undefined)) {
      let valid = true;
      // Have to remove the ',' to check to see if there's any letters or special characters which are invalid
      const noCommasToValidate = this.stringValue.replace(/\,/g, '');

      if (!this.typeRightToLeft) {
        // check if there's too many decimal places
        if (this.stringValue.indexOf('.') > -1 && (this.stringValue.indexOf('.') < this.stringValue.length - (this.maxDecimalPlaces + 1))) {
          valid = false;
        }
        // The + converts a string to a number, check if it's outside the limits
        if (!this.isInLimits(+noCommasToValidate)) {
          valid = false;
        }
      }

      // If the value contains chars it can't be parsed
      if (Number.isNaN(Number(noCommasToValidate))) {
        valid = false;
      }

      if (!valid) {
        this.errorDisplayMsg = 'Invalid number. Value must be a number between ' + this.min + ' - ' + this.max
          + ' and use a maximum of ' + this.maxDecimalPlaces + ' decimal places.';

        err = {
          invalidFormattedNumberError: {
            errorMsg: this.label + ' is invalid. Value must be a number between ' + this.min + ' - ' + this.max
              + ' and use a maximum of ' + this.maxDecimalPlaces + ' decimal places.'
          }
        };
      } else {
        if (this.typeRightToLeft) {
          this.formatStringFromRight(noCommasToValidate);
        } else {
          this.output = +noCommasToValidate;
        }
      }
    }

    return err;
  }

  public updateFormControlStateFromParent(): void {
    if (this.parentControl != null) {
      if (this.parentControl.pristine) {
        this.numberFormattedValue.control.markAsPristine();
      } else if (this.parentControl.dirty) {
        this.numberFormattedValue.control.markAsDirty();
      }

      if (this.parentControl.touched) {
        this.numberFormattedValue.control.markAsTouched();
      } else if (this.parentControl.untouched) {
        this.numberFormattedValue.control.markAsUntouched();
      }
    }
  }
}
