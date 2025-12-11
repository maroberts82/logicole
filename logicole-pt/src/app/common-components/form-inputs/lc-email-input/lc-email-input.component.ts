import {Component, DoCheck, ElementRef, EventEmitter, forwardRef, Injector, Input, OnChanges, OnInit, Output, Renderer2, SimpleChanges, ViewChild} from '@angular/core';
import {AbstractControl, ControlValueAccessor, FormControl, NG_VALIDATORS, NG_VALUE_ACCESSOR, NgControl, ValidationErrors, Validators} from '@angular/forms';
import {LoggerService} from '@lc-services/*';

@Component({
  selector: 'lc-email-input',
  templateUrl: './lc-email-input.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcEmailInputComponent),
      multi: true
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => LcEmailInputComponent),
      multi: true
    }
  ]
})
export class LcEmailInputComponent implements ControlValueAccessor, OnChanges, OnInit, DoCheck {

  private defaultMaxChar: number = 120;
  @Input() public inputId: string;
  @Input() public charLimit: number;
  @Input() public classes: string = '';
  @Input() public label: string;
  @Input() public hideLabel: boolean;
  @Input() public isRequired: boolean;
  @Input() public isReadOnly: boolean;
  @Input() public title: string = '';
  @Input() public placeholder: string = '';
  @Input() public lcValue: string;
  @Input() public trim: boolean = true;
  @Output() public callback = new EventEmitter<string>();
  @Output() public quantityChange = new EventEmitter();
  @Output() public isValueValid = new EventEmitter<boolean>();

  @ViewChild('emailInput', { static: true }) public emailInput;
  @ViewChild('emailInput', { read: ElementRef, static: true }) public element: ElementRef;
  private parentControl: FormControl;

  public errorDisplayMsg: string = '';

  public onTouched: any = () => {};
  public onChange: any = () => {};

  constructor(private injector: Injector,
              private logger: LoggerService,
              private renderer: Renderer2) {
  }

  public get validator() {
    return Validators.compose([Validators.required, Validators.email]);
  }

  public ngOnInit(): void {
    this.validateRequiredAttributes();
    if (this.charLimit == null) {
      this.charLimit = this.defaultMaxChar;
    }

    // Get an instance of the parent control
    // We can delete this injector logic and the updateFormControlStateFromParent() function
    // if Angular ever implements this feature request: https://github.com/angular/angular/issues/17736
    const ngControl: NgControl = this.injector.get(NgControl, null);
    if (ngControl) {
      this.parentControl = ngControl.control as FormControl;
    } else {
      this.logger.warn('lc-email-input component is missing form control binding for \'' + this.label + '\' field. Please use [(ngModel)].');
    }
  }

  public ngDoCheck(): void {
    this.isValueValid.emit(this.emailInput.valid);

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
      this.logger.warn('lc-email-input requires an inputId');
    }
    if (!this.label) {
      this.logger.warn('lc-email-input requires a label. Set "hideLabel" to true, if needed');
    }
  }

  public emitUpdate(): void {
    this.onChange(this.lcValue);
    this.callback.emit(this.lcValue);
    this.quantityChange.emit();
  }

  public emitChange(): void {
    this.onChange(this.lcValue);
    this.quantityChange.emit();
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
    let err: any = null;

    if (error != null) {
      if ((this.isRequired && !this.isReadOnly && (this.lcValue == null || this.lcValue === '')) && error.required != null) {
        // This is the message we display under the input field
        this.errorDisplayMsg = 'Field is required.';

        // This is the message inside this.emailInput.errors that developers can display when the user submits the form, etc if they want
        err = {
          requiredFieldError: {
            errorMsg: this.label + ' is a required field.'
          }
        };
      } else if (error.email != null) {
        this.errorDisplayMsg = 'Invalid email.';
        err = {
          invalidEmailError: {
            errorMsg: this.label + ' is an invalid email format.'
          }
        };
      }
    }

    return err;
  }

  public updateFormControlStateFromParent(): void {
    if (this.parentControl != null) {
      if (this.parentControl.pristine) {
        this.emailInput.control.markAsPristine();
      } else if (this.parentControl.dirty) {
        this.emailInput.control.markAsDirty();
      }

      if (this.parentControl.touched) {
        this.emailInput.control.markAsTouched();
      } else if (this.parentControl.untouched) {
        this.emailInput.control.markAsUntouched();
      }
    }
  }

  public addTrim(): void {
    this.lcValue = (this.lcValue && this.trim) ? this.lcValue.trim() : this.lcValue;
    this.emitChange();
  }
}
