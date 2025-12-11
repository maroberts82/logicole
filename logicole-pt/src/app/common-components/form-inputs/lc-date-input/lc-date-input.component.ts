import {Component, DoCheck, ElementRef, EventEmitter, forwardRef, Injector, Input, OnChanges, OnInit, Output, Renderer2, SimpleChanges, ViewChild} from '@angular/core';
import {AbstractControl, ControlValueAccessor, FormControl, NG_VALIDATORS, NG_VALUE_ACCESSOR, NgControl, ValidationErrors, Validators} from '@angular/forms';
import {LoggerService} from '@lc-services/*';
import {ContentConstants} from '../../../constants';
import {formatDate, isAfter, isBefore, isDate, isDateValid} from 'ngx-bootstrap/chronos';

@Component({
  selector: 'lc-date-input',
  templateUrl: './lc-date-input.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcDateInputComponent),
      multi: true
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => LcDateInputComponent),
      multi: true
    }
  ]
})
export class LcDateInputComponent implements ControlValueAccessor, OnChanges, OnInit, DoCheck {

  @Input() public inputId: string;
  @Input() public label: string;
  @Input() public hideLabel: boolean;
  @Input() public isRequired: boolean;
  @Input() public isReadOnly: boolean;
  @Input() public lcValue: Date;
  @Input() public minDate: Date;
  @Input() public maxDate: Date;
  @Input() public placeholder: string = ContentConstants.STANDARD_DATE_PLACEHOLDER;
  @Input() public dateFormat: string = ContentConstants.STANDARD_DATE_FORMAT;
  @Input() public title: string = '';
  @Input() public placement: string = 'bottom';
  @Input() public labelBold: boolean = true;
  @Input() public showDefault: boolean = false;
  @Input() public defaultDate: Date;
  @Input() public dateFormatAsAriaLabel: boolean = true;

  @Output() public callback = new EventEmitter<Date>();

  @ViewChild('datePickerValue', { static: true }) public datePicker;
  @ViewChild('datePickerValue', { read: ElementRef, static: true }) public element: ElementRef;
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
      this.logger.warn('lc-date-input component is missing form control binding for \'' + this.label + '\' field. Please use [(ngModel)].');
    }
  }

  public ngDoCheck(): void {
    // If you set a control's validity state via the parent's controller using this.myForm.form.controls['myControl'].markAsPristine(), markAsDirty(), markAsTouched(), or markAsUntouched(),
    // this function will automatically set the same state here in the child, which keeps parent and child synchronized
    this.updateFormControlStateFromParent();
  }

  public ngOnChanges(changes: SimpleChanges) {
    const isRequiredChanges = changes['isRequired'];
    const isReadOnlyChanges = changes['isReadOnly'];
    const minDateChanges = changes['minDate'];
    const maxDateChanges = changes['maxDate'];
    if ((isRequiredChanges != null && isRequiredChanges.currentValue !== isRequiredChanges.previousValue)
      || (isReadOnlyChanges != null && isReadOnlyChanges.currentValue !== isReadOnlyChanges.previousValue)) {
      this.onTouched();
      this.emitUpdate(this.lcValue);
    }
    if (minDateChanges != null) {
      this.minDate = new Date(minDateChanges.currentValue);
      this.lcValue = null;
      this.onTouched();
      this.emitUpdate(this.lcValue);
    }
    if (maxDateChanges != null) {
      this.maxDate = new Date(maxDateChanges.currentValue);
      this.lcValue = null;
      this.onTouched();
      this.emitUpdate(this.lcValue);
    }
  }

  private validateRequiredAttributes(): void {
    if (!this.inputId) {
      this.logger.warn('lc-date-input requires an inputId');
    }
    if (!this.label) {
      this.logger.warn('lc-date-input requires a label. Set "hideLabel" to true, if needed');
    }
  }

  public emitUpdate(date: Date): void {
    this.onChange(this.lcValue);
    this.callback.emit(date);
  }

  public writeValue(newValue: any): void {
    if (newValue instanceof Date) {
      this.lcValue = newValue;
    } else if (newValue) {
      this.lcValue = new Date(newValue);
    } else {
      this.lcValue = null;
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
    this.errorDisplayMsg = '';

    if (this.isRequired && !this.isReadOnly && this.lcValue == null) {
      if (error != null) {
        if (error.required != null) {
          // This is the message we display under the input field
          this.errorDisplayMsg = 'Field is required.';

          // This is the message inside this.datePicker.errors that developers can display when the user submits the form, etc if they want
          err = {
            requiredFieldError: {
              errorMsg: this.label + ' is a required field.'
            }
          };
        }
      }
    } else if (isDate(this.lcValue)) {
      const _isDateValid = isDateValid(this.lcValue);
      if (!_isDateValid) {
        this.errorDisplayMsg = 'Invalid date. Date must be in the format yyyy-mm-dd.';

        err = {
          invalidDateError: {
            errorMsg: this.label + ' is invalid. Date must be in the format yyyy-mm-dd.'
          }
        };
      }
      if (this.minDate && this.minDate && isBefore(this.lcValue, this.minDate, 'date')) {
        this.errorDisplayMsg = 'Invalid date. Date must be equal to or after ' + formatDate(this.minDate, this.dateFormat);

        err = {
          minDateError: {
            errorMsg: this.label + ' is invalid. Date must be equal to or after ' + formatDate(this.minDate, this.dateFormat)
          }
        };
      }

      if (this.maxDate && this.maxDate && isAfter(this.lcValue, this.maxDate, 'date')) {
        this.errorDisplayMsg = 'Invalid date. Date must be equal to or before ' + formatDate(this.maxDate, this.dateFormat);

        err = {
          maxDateError: {
            errorMsg: this.label + ' is invalid. Date must be equal to or before ' + formatDate(this.maxDate, this.dateFormat)
          }
        };
      }
    }

    return err;
  }

  public updateFormControlStateFromParent(): void {
    if (this.parentControl != null) {
      if (this.parentControl.pristine) {
        this.datePicker.control.markAsPristine();
      } else if (this.parentControl.dirty) {
        this.datePicker.control.markAsDirty();
      }

      if (this.parentControl.touched) {
        this.datePicker.control.markAsTouched();
      } else if (this.parentControl.untouched) {
        this.datePicker.control.markAsUntouched();
      }
    }
  }

  public checkDefault(): void {
    if (this.showDefault) {
      this.lcValue = this.defaultDate;
    }
  }
}
