import {Component, DoCheck, ElementRef, EventEmitter, forwardRef, Injector, Input, OnChanges, OnInit, Output, Renderer2, SimpleChanges, ViewChild} from '@angular/core';
import {AbstractControl, ControlValueAccessor, FormControl, NG_VALIDATORS, NG_VALUE_ACCESSOR, NgControl, ValidationErrors, Validators} from '@angular/forms';
import {LoggerService} from '@lc-services/*';

@Component({
  selector: 'lc-text-area-input',
  templateUrl: './lc-text-area-input.component.html',
  styleUrls: ['./lc-text-area-input.component.scss'],
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcTextAreaInputComponent),
      multi: true
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => LcTextAreaInputComponent),
      multi: true
    }
  ]
})
export class LcTextAreaInputComponent implements ControlValueAccessor, OnChanges, OnInit, DoCheck {

  private defaultMaxChar: number = 4000;
  @Input() public inputId: string;
  @Input() public charLimit: number;
  @Input() public minCharLimit: number;
  @Input() public rows: number = 2;
  @Input() public cols: number = 20;
  @Input() public label: string;
  @Input() public hideLabel: boolean;
  @Input() public isRequired: boolean;
  @Input() public isReadOnly: boolean;
  @Input() public title: string = '';
  @Input() public placeholder: string = '';
  @Input() public hideResizeHandle: boolean;
  @Input() public textAreaClasses: string = '';

  public input: string;
  @Input() public lcValue: string;
  @Input() public trim: boolean = true;
  @Output() public callback = new EventEmitter<string>();
  @Output() public quantityChange = new EventEmitter();
  @Output() public lostFocus = new EventEmitter<void>();
  public hasFocus: boolean;

  @ViewChild('textAreaInput', { static: true }) public textAreaInput;
  @ViewChild('textAreaInput', { read: ElementRef, static: true }) public element: ElementRef;
  private parentControl: FormControl;

  public errorDisplayMsg: string = '';
  public _textAreaClassString: string;

  public onTouched: any = () => {};
  public onChange: any = () => {};

  constructor(private injector: Injector,
              private logger: LoggerService,
              private renderer: Renderer2) {
  }

  public get validator() {
    return Validators.compose([Validators.required]);
  }

  public ngOnInit() {
    this.validateRequiredAttributes();
    if (this.charLimit == null) {
      this.charLimit = this.defaultMaxChar;
    }

    if (this.hideResizeHandle) {
      this._textAreaClassString = 'form-control noresize';
    } else {
      this._textAreaClassString = 'form-control';
    }

    // Get an instance of the parent control
    // We can delete this injector logic and the updateFormControlStateFromParent() function
    // if Angular ever implements this feature request: https://github.com/angular/angular/issues/17736
    const ngControl: NgControl = this.injector.get(NgControl, null);
    if (ngControl) {
      this.parentControl = ngControl.control as FormControl;
    } else {
      this.logger.warn('lc-text-area-input component is missing form control binding for \'' + this.label + '\' field. Please use [(ngModel)].');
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
      this.logger.warn('lc-text-area-input requires an inputId');
    }
    if (!this.label && !this.hideLabel) {
      this.logger.warn('lc-text-area-input requires a label. Set "hideLabel" to true, if needed');
    }
  }

  public emitUpdate() {
    this.onChange(this.lcValue);
    this.callback.emit(this.lcValue);
  }

  public emitChange() {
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
    if (ctrl.untouched) {
      ctrl.markAsPristine();
    }
    const error: ValidationErrors = this.validator(ctrl);
    let err = null;

    if (error != null) {
      if ((this.isRequired && (this.isReadOnly == null || this.isReadOnly === false) && (this.lcValue == null || this.lcValue === '')) && error.required != null) {
        // This is the message we display under the input field
        this.errorDisplayMsg = 'Field is required.';

        // This is the message inside this.textAreaInput.errors that developers can display when the user submits the form, etc if they want
        err = {
          requiredFieldError: {
            errorMsg: this.label + ' is a required field.'
          }
        };
      }
    }

    return err;
  }

  public updateFormControlStateFromParent(): void {
    if (this.parentControl != null) {
      if (this.parentControl.pristine) {
        this.textAreaInput.control.markAsPristine();
      } else if (this.parentControl.dirty) {
        this.textAreaInput.control.markAsDirty();
      }

      if (this.parentControl.touched) {
        this.textAreaInput.control.markAsTouched();
      } else if (this.parentControl.untouched) {
        this.textAreaInput.control.markAsUntouched();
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
}
