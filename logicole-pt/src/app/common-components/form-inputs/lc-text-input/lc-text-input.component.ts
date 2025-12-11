import {Component, DoCheck, ElementRef, EventEmitter, forwardRef, Injector, Input, OnChanges, OnInit, Output, Renderer2, SimpleChanges, ViewChild} from '@angular/core';
import {AbstractControl, ControlValueAccessor, FormControl, NG_VALIDATORS, NG_VALUE_ACCESSOR, NgControl, ValidationErrors, Validators} from '@angular/forms';
import {LoggerService} from '@lc-services/*';
import {UtilService} from '../../../services/util.service';
import {FormInputsBase} from '../form-inputs.base';

@Component({
  selector: 'lc-text-input',
  templateUrl: './lc-text-input.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcTextInputComponent),
      multi: true
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => LcTextInputComponent),
      multi: true
    }
  ]
})
export class LcTextInputComponent extends FormInputsBase implements ControlValueAccessor, OnChanges, OnInit, DoCheck {

  private defaultMaxChar: number = 120;
  private defaultMinChar: number = 0;
  @Input() public inputId: string;
  @Input() public charLimit: number;
  @Input() public minCharLimit: number;
  @Input() public charMinimum: number;
  @Input() public pattern: string;
  @Input() public patternMessage: string;
  @Input() public classes: string = '';
  @Input() public label: string;
  @Input() public hideLabel: boolean;
  @Input() public isRequired: boolean;
  @Input() public isRequiredLabel: string;
  @Input() public isRequiredMessage: string;
  @Input() public hideErrorDisplayLabel: boolean = false;
  @Input() public isReadOnly: boolean;
  @Input() public title: string = '';
  @Input() public placeholder: string = '';
  @Input() public lcValue: string;
  @Input() public trim: boolean = true;
  @Output() public callback = new EventEmitter<string>();
  @Output() public quantityChange = new EventEmitter();
  @Output() public isValueValid = new EventEmitter<boolean>();
  @Output() public lostFocus = new EventEmitter<void>();

  @ViewChild('textInput', { static: true }) public textInput;
  @ViewChild('textInput', { read: ElementRef, static: true }) public element: ElementRef;
  private parentControl: FormControl;

  public hasFocus: boolean;
  public errorDisplayMsg: string = '';

  public onTouched: any = () => {};
  public onChange: any = () => {};

  constructor(private injector: Injector,
              private logger: LoggerService,
              private utilService: UtilService,
              private renderer: Renderer2) {
    super();
  }

  public get validator() {
    const validatorsArray = [Validators.required];
    if (this.charMinimum) {
      validatorsArray.push(Validators.minLength(this.charMinimum));
    }
    if (this.pattern) {
      validatorsArray.push(Validators.pattern(this.pattern));
      this.patternMessage = this.patternMessage || `Value doesn't match pattern ${this.pattern}`;
    }
    return Validators.compose(validatorsArray);
  }

  public ngOnInit(): void {
    this.validateRequiredAttributes();
    if (this.charLimit == null) {
      this.charLimit = this.defaultMaxChar;
    }
    if (this.minCharLimit == null) {
      this.minCharLimit = this.defaultMinChar;
    }

    // Get an instance of the parent control
    // We can delete this injector logic and the updateFormControlStateFromParent() function
    // if Angular ever implements this feature request: https://github.com/angular/angular/issues/17736
    const ngControl: NgControl = this.injector.get(NgControl, null);
    if (ngControl) {
      this.parentControl = ngControl.control as FormControl;
    } else {
      this.logger.warn('lc-text-input component is missing form control binding for \'' + this.label + '\' field. Please use [(ngModel)].');
    }
  }

  public ngDoCheck(): void {
    this.isValueValid.emit(this.textInput.valid);

    // If you set a control's validity state via the parent's controller using this.myForm.form.controls['myControl'].markAsPristine(), markAsDirty(), markAsTouched(), or markAsUntouched(),
    // this function will automatically set the same state here in the child, which keeps parent and child synchronized
    this.updateFormControlStateFromParent();
  }

  public ngOnChanges(changes: SimpleChanges): void {
    const isRequiredChanges = changes['isRequired'];
    const isReadOnlyChanges = changes['isReadOnly'];
    if ((isRequiredChanges != null && isRequiredChanges.currentValue !== isRequiredChanges.previousValue)
      || (isReadOnlyChanges != null && isReadOnlyChanges.currentValue !== isReadOnlyChanges.previousValue)) {
      this.onChange(this.lcValue);
    }
  }

  private validateRequiredAttributes(): void {
    if (!this.inputId) {
      this.logger.warn('lc-text-input requires an inputId');
    }
    if (!this.label && !this.hideLabel) {
      this.logger.warn('lc-text-input requires a label. Set "hideLabel" to true, if needed');
    }
  }

  public emitUpdate(): void {
    this.onChange(this.lcValue);
    this.callback.emit(this.lcValue);
    this.quantityChange.emit();
    this.isValueValid.emit(this.textInput.valid);

    // If you set a control's validity state via the parent's controller using this.myForm.form.controls['myControl'].markAsPristine(), markAsDirty(), markAsTouched(), or markAsUntouched(),
    // this function will automatically set the same state here in the child, which keeps parent and child synchronized
    this.updateFormControlStateFromParent();
  }

  public emitChange(): void {
    this.onChange(this.lcValue);
    this.quantityChange.emit();
  }

  public writeValue(newValue: any): void {
    if (newValue === this.lcValue) {
      return;
    }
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
    if (ctrl.untouched) {
      ctrl.markAsPristine();
    }
    const error: ValidationErrors = this.validator(ctrl);
    let err = null;

    if (error != null) {
      if ((this.isRequired && (this.isReadOnly == null || this.isReadOnly === false) && (this.lcValue == null || this.lcValue === '')) && error.required != null) {
        // This is the message we display under the input field
        this.errorDisplayMsg = this.utilService.isNullOrEmpty(this.isRequiredLabel) ? `${this.label} is required.` : this.isRequiredLabel;

        // This is the message inside this.textInput.errors that developers can display when the user submits the form, etc if they want
        err = {
          requiredFieldError: {
            errorMsg: this.utilService.isNullOrEmpty(this.isRequiredMessage) ? this.label + ' is a required field.' : this.isRequiredMessage
          }
        };
      } else if (error.hasOwnProperty('minlength')) {
        this.errorDisplayMsg = `Field's minimum length is ${this.charMinimum}`;
        err = {
          minimumLengthFieldError: {
            errorMsg: `${this.label} has a minimum required length of ${this.charMinimum}.`
          }
        };
      } else if (error.hasOwnProperty('pattern')) {
        this.errorDisplayMsg = this.patternMessage;
        err = {
          patternFieldError: {
            errorMsg: `${this.label} ${this.patternMessage}.`
          }
        };
      }
    } else {
      this.errorDisplayMsg = '';
    }

    return err;
  }

  public updateFormControlStateFromParent(): void {
    if (this.parentControl != null) {
      if (this.parentControl.pristine) {
        this.textInput.control.markAsPristine();
      } else if (this.parentControl.dirty) {
        this.textInput.control.markAsDirty();
      }

      if (this.parentControl.touched) {
        this.textInput.control.markAsTouched();
      } else if (this.parentControl.untouched) {
        this.textInput.control.markAsUntouched();
      }
    }
  }

  public getRemainingChars() {
    let val: number = 0;
    if (this.lcValue && this.charLimit) {
      val = this.charLimit - this.lcValue.length;
      if (val < 0) {
        val = 0;
      }
    }
    return val;
  }

  public addTrim(): void {
    this.lcValue = (this.lcValue && this.trim) ? this.lcValue.trim() : this.lcValue;
    this.emitChange();
  }

  public onPaste($event: ClipboardEvent): void {
    // This was added back on 1/21/2022: mouse paste does not update model until user navigates away from field
    // when callback event is used on consumer
    super.onPaste($event, this.element);
  }
}
