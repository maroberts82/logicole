import {Component, DoCheck, ElementRef, EventEmitter, forwardRef, Injector, Input, OnChanges, OnInit, Output, Renderer2, SimpleChanges, ViewChild} from '@angular/core';
import {AbstractControl, ControlValueAccessor, FormControl, NG_VALIDATORS, NG_VALUE_ACCESSOR, NgControl, ValidationErrors, Validators} from '@angular/forms';
import {LoggerService} from '@lc-services/*';

@Component({
  selector: 'lc-number-input',
  templateUrl: 'lc-number-input.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcNumberInputComponent),
      multi: true
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => LcNumberInputComponent),
      multi: true
    }
  ]
})
export class LcNumberInputComponent implements ControlValueAccessor, OnChanges, OnInit, DoCheck {

  private defaultMaxChar: number = 120;
  @Input() public inputId: string;
  @Input() public charLimit: number;
  @Input() public label: string;
  @Input() public hideLabel: boolean;
  @Input() public isRequired: boolean;
  @Input() public isReadOnly: boolean;
  @Input() public title: string = '';
  @Input() public placeholder: string = '';
  @Input() public lcValue: number;
  @Input() public minimumValue: number;
  @Input() public maximumValue: number;
  @Input() public step: number;
  @Input() public horizontalRow: boolean = false;
  @Output() public callback = new EventEmitter<number>();
  @Output() public quantityChange = new EventEmitter();
  @Output() public quantityValid = new EventEmitter<boolean>();
  @Output() public inFocus = new EventEmitter<number>()
  public rangeCheckInvalid: boolean;

  @ViewChild('numberValue', { static: true }) public numberValue;
  @ViewChild('numberValue', { read: ElementRef, static: true }) public element: ElementRef;
  private parentControl: FormControl;

  public errorDisplayMsg: string = '';

  public onTouched: any = () => {};
  public onChange: any = () => {};

  constructor(private injector: Injector,
              private logger: LoggerService,
              private renderer: Renderer2) {
  }

  public get validator() {
    return Validators.compose([Validators.required, Validators.min(this.minimumValue), Validators.max(this.maximumValue)]);
  }

  public ngOnInit() {
    this.validateRequiredAttributes();
    if (this.charLimit == null) {
      this.charLimit = this.defaultMaxChar;
    }
    if (this.minimumValue === null || this.minimumValue === undefined) {
      this.minimumValue = 0;
    }
    if (this.maximumValue === null || this.maximumValue === undefined) {
      this.maximumValue = 1000;
    }
    if (this.step === null || this.step === undefined) {
      this.step = 1;
    }

    // Get an instance of the parent control
    // We can delete this injector logic and the updateFormControlStateFromParent() function
    // if Angular ever implements this feature request: https://github.com/angular/angular/issues/17736
    const ngControl: NgControl = this.injector.get(NgControl, null);
    if (ngControl) {
      this.parentControl = ngControl.control as FormControl;
    } else {
      this.logger.warn('lc-number-input component is missing form control binding for \'' + this.label + '\' field. Please use [(ngModel)].');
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
    if ((isRequiredChanges != null && isRequiredChanges.currentValue !== isRequiredChanges.previousValue)
      || (isReadOnlyChanges != null && isReadOnlyChanges.currentValue !== isReadOnlyChanges.previousValue)) {
      this.onChange(this.lcValue);
    }
  }

  private validateRequiredAttributes(): void {
    if (!this.inputId) {
      this.logger.warn('lc-number-input requires an inputId');
    }
    if (!this.label) {
      this.logger.warn('lc-number-input requires a label. Set "hideLabel" to true, if needed');
    }
  }

  public emitUpdate() {
    this.onChange(this.lcValue);
    this.validateNumberInRange();
    this.callback.emit(this.lcValue);
    this.quantityChange.emit();
  }

  public emitFocus() {
    this.inFocus.emit(this.lcValue);
  }

  public emitChange() {
    this.onChange(this.lcValue);
    this.callback.emit(this.lcValue);
    this.quantityChange.emit();
  }

  private validateNumberInRange(): void {
    this.rangeCheckInvalid = (this.lcValue != null) && (this.lcValue < this.minimumValue || this.lcValue > this.maximumValue);
    this.quantityValid.emit(!this.rangeCheckInvalid);
  }

  public writeValue(newValue: any): void {
    this.lcValue = newValue;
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

    if (error != null) {
      if ((this.isRequired && (this.isReadOnly == null || this.isReadOnly === false)  && this.lcValue == null) && error.required != null) {
        // This is the message we display under the input field
        this.errorDisplayMsg = 'Field is required.';

        // This is the message inside this.numberValue.errors that developers can display when the user submits the form, etc if they want
        err = {
          requiredFieldError: {
            errorMsg: this.label + ' is a required field.'
          }
        };
      } else if (error.max != null || error.min != null) {
        this.errorDisplayMsg = (this.minimumValue === Number.MIN_VALUE) ?
              'Invalid number. Value must be greater than 0 and less than ' + this.maximumValue.toLocaleString()
            : 'Invalid number. Value must be between ' + this.minimumValue.toLocaleString() + ' and ' + this.maximumValue.toLocaleString();

        err = {
          invalidNumberError: {
            errorMsg: this.label + ' is an invalid number. Value must be between ' + this.minimumValue.toLocaleString() + ' and ' + this.maximumValue.toLocaleString()
          }
        };
      }
    }

    return err;
  }

  public updateFormControlStateFromParent(): void {
    if (this.parentControl != null) {
      if (this.parentControl.pristine) {
        this.numberValue.control.markAsPristine();
      } else if (this.parentControl.dirty) {
        this.numberValue.control.markAsDirty();
      }

      if (this.parentControl.touched) {
        this.numberValue.control.markAsTouched();
      } else if (this.parentControl.untouched) {
        this.numberValue.control.markAsUntouched();
      }
    }
  }
}
