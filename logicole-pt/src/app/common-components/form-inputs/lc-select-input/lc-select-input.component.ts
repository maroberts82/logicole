import {Component, DoCheck, ElementRef, EventEmitter, forwardRef, Injector, Input, OnChanges, OnInit, Output, Renderer2, SimpleChanges, ViewChild} from '@angular/core';
import {AbstractControl, ControlValueAccessor, FormControl, NG_VALIDATORS, NG_VALUE_ACCESSOR, NgControl, ValidationErrors, Validators} from '@angular/forms';
import {LoggerService} from '@lc-services/*';

@Component({
  selector: 'lc-select-input',
  templateUrl: './lc-select-input.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcSelectInputComponent),
      multi: true
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => LcSelectInputComponent),
      multi: true
    }
  ]
})
export class LcSelectInputComponent implements ControlValueAccessor, OnChanges, OnInit, DoCheck {

  @Input() public inputId: string;
  @Input() public label: string;
  @Input() public hideLabel: boolean;
  @Input() public isRequired: boolean;
  @Input() public isDisabled: boolean;
  @Input() public lcValue: string;
  @Input() public options: Array<any>;
  @Input() public optionsAsValueAndText: boolean = false;
  @Input() public excludeBlankOptionTag: boolean = false;
  @Input() public preSelectedValue: any;
  @Output() public valueChange = new EventEmitter<any>();

  @ViewChild('selectInput', { static: true }) public selectInput;
  @ViewChild('selectInput', { read: ElementRef, static: true }) public element: ElementRef;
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

  public ngOnInit() {
    this.validateRequiredAttributes();
    this.preSelectValue();

    // Get an instance of the parent control
    // We can delete this injector logic and the updateFormControlStateFromParent() function
    // if Angular ever implements this feature request: https://github.com/angular/angular/issues/17736
    const ngControl: NgControl = this.injector.get(NgControl, null);
    if (ngControl) {
      this.parentControl = ngControl.control as FormControl;
    } else {
      this.logger.warn('lc-select-input component is missing form control binding for \'' + this.label + '\' field. Please use [(ngModel)].');
    }
  }

  public ngDoCheck(): void {
    // If you set a control's validity state via the parent's controller using this.myForm.form.controls['myControl'].markAsPristine(), markAsDirty(), markAsTouched(), or markAsUntouched(),
    // this function will automatically set the same state here in the child, which keeps parent and child synchronized
    this.updateFormControlStateFromParent();
  }

  public ngOnChanges(changes: SimpleChanges) {
    const isRequiredChanges = changes['isRequired'];
    const isDisabledChanges = changes['isDisabled'];
    if ((isRequiredChanges != null && isRequiredChanges.currentValue !== isRequiredChanges.previousValue)
      || (isDisabledChanges != null && isDisabledChanges.currentValue !== isDisabledChanges.previousValue)) {
      this.onChange(this.lcValue);
    }
  }

  private validateRequiredAttributes(): void {
    if (!this.inputId) {
      this.logger.warn('lc-select-input requires an inputId');
    }
    if (!this.label) {
      this.logger.warn('lc-select-input requires a label. Set "hideLabel" to true, if needed');
    }
  }

  private preSelectValue() {
    if (this.preSelectedValue != null) {
      this.writeValue(this.preSelectedValue);
    }
  }

  public emitChange() {
    this.onChange(this.lcValue);
    this.valueChange.emit(this.lcValue);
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
      if ((this.isRequired && !this.isDisabled && (this.lcValue == null || this.lcValue === '')) && error.required != null) {
        // This is the message we display under the input field
        this.errorDisplayMsg = 'Selection is required.';

        // This is the message inside this.selectInput.errors that developers can display when the user submits the form, etc if they want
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
        this.selectInput.control.markAsPristine();
      } else if (this.parentControl.dirty) {
        this.selectInput.control.markAsDirty();
      }

      if (this.parentControl.touched) {
        this.selectInput.control.markAsTouched();
      } else if (this.parentControl.untouched) {
        this.selectInput.control.markAsUntouched();
      }
    }
  }
}
