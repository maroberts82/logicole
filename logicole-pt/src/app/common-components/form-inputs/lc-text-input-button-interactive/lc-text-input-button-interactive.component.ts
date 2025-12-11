import {Component, DoCheck, ElementRef, EventEmitter, forwardRef, Injector, Input, OnChanges, OnInit, Output, Renderer2, SimpleChanges, ViewChild} from '@angular/core';
import {AbstractControl, ControlValueAccessor, FormControl, NG_VALIDATORS, NG_VALUE_ACCESSOR, NgControl, ValidationErrors, Validators} from '@angular/forms';
import {LoggerService} from '@lc-services/*';

@Component({
  selector: 'lc-text-input-button-interactive',
  templateUrl: 'lc-text-input-button-interactive.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcTextInputButtonInteractiveComponent),
      multi: true
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => LcTextInputButtonInteractiveComponent),
      multi: true
    }
  ]
})
export class LcTextInputButtonInteractiveComponent implements ControlValueAccessor, OnChanges, OnInit, DoCheck {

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
  @Input() public buttonPosition: string;
  @Input() public buttonStyleClasses: string;
  @Input() public buttonIcon: string;
  @Input() public buttonText: string = '';
  @Input() public buttonTooltip: string;
  @Input() public buttonLoading: boolean;
  @Input() public buttonActionSuccess: string;
  @Input() public buttonActionFailed: string;
  @Input() public buttonLoadingMsg: string;
  @Input() public trim: boolean = true;
  @Output() public callback = new EventEmitter<string>();
  @Output() public quantityChange = new EventEmitter();
  @Output() public isValueValid = new EventEmitter<boolean>();
  @Output() public buttonClick = new EventEmitter();

  @ViewChild('textInput', { static: true }) public textInput;
  @ViewChild('textInput', { read: ElementRef, static: true }) public element: ElementRef;
  private parentControl: FormControl;

  public hasFocus: boolean;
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
    if (this.charLimit === undefined || this.charLimit === null) {
      this.charLimit = this.defaultMaxChar;
    }
    if (this.buttonStyleClasses === undefined || this.buttonStyleClasses === null) {
      this.buttonStyleClasses = 'btn btn-primary';
    }

    // Get an instance of the parent control
    // We can delete this injector logic and the updateFormControlStateFromParent() function
    // if Angular ever implements this feature request: https://github.com/angular/angular/issues/17736
    const ngControl: NgControl = this.injector.get(NgControl, null);
    if (ngControl) {
      this.parentControl = ngControl.control as FormControl;
    } else {
      this.logger.warn('lc-text-input-button-interactive component is missing form control binding for \'' + this.label + '\' field. Please use [(ngModel)].');
    }
  }

  public ngDoCheck(): void {
    this.isValueValid.emit(this.textInput.valid);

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
  }

  public emitChange(): void {
    this.onChange(this.lcValue);
    this.quantityChange.emit();
  }

  public buttonClicked(): void {
    this.buttonClick.emit();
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
      if ((this.isRequired && !this.isReadOnly && (this.lcValue == null || this.lcValue === '')) && error.required != null) {
        // This is the message we display under the input field
        this.errorDisplayMsg = 'Field is required.';
        this.buttonActionSuccess = null;
        this.buttonActionFailed = null;

        // This is the message inside this.textInput.errors that developers can display when the user submits the form, etc if they want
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

  public addTrim(): void {
    this.lcValue = (this.lcValue && this.trim) ? this.lcValue.trim() : this.lcValue;
    this.emitChange();
  }
}
