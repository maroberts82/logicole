import {Component, DoCheck, ElementRef, forwardRef, Injector, Input, OnChanges, OnInit, Renderer2, SimpleChanges, ViewChild} from '@angular/core';
import {AbstractControl, ControlValueAccessor, FormControl, NG_VALIDATORS, NG_VALUE_ACCESSOR, NgControl, ValidationErrors, Validators} from '@angular/forms';
import {LoggerService} from '@lc-services/*';

@Component({
  selector: 'lc-slep-nsn-input',
  templateUrl: './lc-slep-nsn-input.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcSlepNsnInputComponent),
      multi: true
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => LcSlepNsnInputComponent),
      multi: true
    }
  ]
})
export class LcSlepNsnInputComponent implements ControlValueAccessor, OnInit, OnChanges, DoCheck {

  @Input() public charLimit: number;
  @Input() public hideLabel: boolean;
  @Input() public inputId: string;
  @Input() public isReadOnly: boolean;
  @Input() public isRequired: boolean;
  @Input() public label: string;
  @Input() public lcValue: string;
  @Input() public placeholder: string;
  @Input() public title: string = '';

  @ViewChild('nsnValue', { static: true }) public nsnInput;
  @ViewChild('nsnValue', { read: ElementRef, static: true }) public element: ElementRef;
  private parentControl: FormControl;

  public errorDisplayMsg: string = '';
  public inputValid: boolean = true;

  public onTouched: any = () => {};
  public onChange: any = () => {};

  constructor(private renderer: Renderer2,
              private injector: Injector,
              private logger: LoggerService) {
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
      this.logger.warn('lc-slep-nsn-input component is missing form control binding for \'' + this.label + '\' field. Please use [(ngModel)].');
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

  public formatString(): void {
    if (!(this.lcValue === null || this.lcValue === '' || this.lcValue === undefined)) {
      const noDashes: string = this.lcValue.replace(/-/g, '');

      if (this.nsnInput.valid && noDashes.length === 13) {
        this.lcValue = noDashes.substring(0, 4) + '-' + noDashes.substring(4, 6) + '-' + noDashes.substring(6, 9) + '-' + noDashes.substring(9, 13);
      }
    }

    this.onChange(this.lcValue);
  }

  public emitUpdate(): void {
    this.onChange(this.lcValue);
  }

  private validateRequiredAttributes(): void {
    if (!this.inputId) {
      this.logger.warn('lc-slep-nsn-input requires an inputId');
    }
    if (!this.label) {
      this.logger.warn('lc-slep-nsn-input requires a label. Set "hideLabel" to true, if needed');
    }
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
    this.inputValid = true;

    if (this.isRequired && this.isReadOnly == null && (this.lcValue == null || this.lcValue === '')) {
      if (error != null) {
        if (error.required != null) {
          // This is the message we display under the input field
          this.errorDisplayMsg = 'Field is required.';

          // This is the message inside this.nsnInput.errors that developers can display when the user submits the form, etc if they want
          err = {
            requiredFieldError: {
              errorMsg: this.label + ' is a required field.'
            }
          };

          this.inputValid = false;
        }
      }
    } else if (!(this.lcValue === null || this.lcValue === '' || this.lcValue === undefined)) {
      const noDashes = this.lcValue.replace(/-/g, '');

      if (noDashes.length !== 13 || Number.isNaN(Number(noDashes))) {
        this.errorDisplayMsg = 'Invalid National Stock Number. Format must be XXXX-XX-XXX-XXXX.';

        err = {
          invalidNsnError: {
            errorMsg: this.label + ' is invalid. Format must be XXXX-XX-XXX-XXXX.'
          }
        };

        this.inputValid = false;

      }
    }

    return err;
  }

  public updateFormControlStateFromParent(): void {
    if (this.parentControl != null) {
      if (this.parentControl.pristine) {
        this.nsnInput.control.markAsPristine();
      } else if (this.parentControl.dirty) {
        this.nsnInput.control.markAsDirty();
      }

      if (this.parentControl.touched) {
        this.nsnInput.control.markAsTouched();
      } else if (this.parentControl.untouched) {
        this.nsnInput.control.markAsUntouched();
      }
    }
  }
}
