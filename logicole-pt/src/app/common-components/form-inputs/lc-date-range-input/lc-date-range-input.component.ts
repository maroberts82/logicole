import {Component, DoCheck, ElementRef, forwardRef, Injector, Input, OnChanges, OnInit, Renderer2, SimpleChanges, ViewChild} from '@angular/core';
import {AbstractControl, ControlValueAccessor, FormControl, NG_VALIDATORS, NG_VALUE_ACCESSOR, NgControl, ValidationErrors, Validators} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {ContentConstants} from '@lc-constants/*';

@Component({
  selector: 'lc-date-range-input',
  templateUrl: './lc-date-range-input.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcDateRangeInputComponent),
      multi: true
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => LcDateRangeInputComponent),
      multi: true
    }
  ]
})
export class LcDateRangeInputComponent implements ControlValueAccessor, OnChanges, OnInit, DoCheck {

  @Input() public inputId: string;
  @Input() public label: string;
  @Input() public name: string;
  @Input() public placement: string = 'bottom';
  @Input() public hideLabel: boolean;
  @Input() public isRequired: boolean;
  @Input() public isReadOnly: boolean;
  @Input() public minDate: Date;
  @Input() public maxDate: Date;
  @Input() public placeholder: 'yyyy mmm dd';
  @Input() public title: string = '';
  @Input() public dateFormat: string = ContentConstants.STANDARD_DATE_FORMAT;

  @ViewChild('dateRangePickerValue', {static: true}) public dateRangePicker;
  @ViewChild('dateRangePickerValue', {read: ElementRef, static: true}) public element: ElementRef;

  public lcValue: Date[];
  public errorDisplayMsg: string;
  public placementOptions: string[] = ['top', 'bottom', 'left', 'right'];

  private parentControl: FormControl;

  public onTouched: any = () => {};
  public onChange: any = () => {};

  constructor(private injector: Injector, private logger: LoggerService, private renderer: Renderer2) {
  }

  public get validator() {
    return Validators.compose([Validators.required]);
  }

  public ngOnInit() {
    this.validateRequiredAttributes();

    const ngControl: NgControl = this.injector.get(NgControl, null);
    if (ngControl) {
      this.parentControl = ngControl.control as FormControl;
    } else {
      this.logger.warn('Component is missing form control binding');
    }
  }

  public ngOnChanges(changes: SimpleChanges) {
    const isRequiredChanges = changes['isRequired'];
    const isReadOnlyChanges = changes['isReadOnly'];
    if ((isRequiredChanges != null && isRequiredChanges.currentValue !== isRequiredChanges.previousValue)
      || (isReadOnlyChanges != null && isReadOnlyChanges.currentValue !== isReadOnlyChanges.previousValue)) {
      this.onChange(this.lcValue);
    }
  }

  private validateRequiredAttributes(): void {
    if (!this.inputId) {
      this.logger.error('lc-date-range-input requires an inputId');
    }
    if (!this.label) {
      this.logger.error('lc-date-range-input requires a label. Set "hideLabel" to true, if needed');
    }
    if (!this.placementOptions.find(placement => placement === this.placement)) {
      this.logger.error('lc-date-range-input placement is invalid. Defaulting placement to bottom');
      this.placement = 'bottom';
    }
  }

  public writeValue(newValue: any): void {
    this.lcValue = newValue;
  }

  public registerOnChange(fn: any): void {
    this.onChange = fn;
  }

  public registerOnTouched(fn: any): void {
    this.onTouched = fn;
  }

  public emitUpdate(dates: Date[]): void {
    if (dates) {
      dates[0]?.setHours(0, 0, 0, 0);
      dates[1]?.setHours(23, 59, 59, 0);
      this.onChange(dates);
    } else {
      this.onChange(dates);
    }
  }

  public validate(ctrl: AbstractControl): ValidationErrors | null {
    return this.checkValidation(ctrl);
  }

  public checkValidation(ctrl: AbstractControl) {
    const error: ValidationErrors = this.validator(ctrl);
    let err = null;

    if (error != null) {
      if ((this.isRequired && !this.isReadOnly && this.lcValue == null) && error.required != null) {
        // This is the message we display under the input field
        this.errorDisplayMsg = 'Field is required.';

        // This is the message inside this.dateRangePickerValue.errors that developers can display when the user submits the form, etc if they want
        err = {
          requiredFieldError: {
            errorMsg: this.label + ' is a required field.'
          }
        };
      }
    }

    return err;
  }

  public ngDoCheck(): void {
    this.updateFormControlStateFromParent();
  }

  public setDisabledState(isDisabled: boolean): void {
    this.renderer.setProperty(this.element.nativeElement, 'disabled', isDisabled);
  }

  public updateFormControlStateFromParent(): void {
    if (this.parentControl != null) {
      if (this.parentControl.pristine) {
        this.dateRangePicker.control.markAsPristine();
      } else if (this.parentControl.dirty) {
        this.dateRangePicker.control.markAsDirty();
      }

      if (this.parentControl.touched) {
        this.dateRangePicker.control.markAsTouched();
      } else if (this.parentControl.untouched) {
        this.dateRangePicker.control.markAsUntouched();
      }
    }
  }
}
