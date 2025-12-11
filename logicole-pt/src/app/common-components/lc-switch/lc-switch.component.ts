import {Component, DoCheck, ElementRef, EventEmitter, forwardRef, Injector, Input, OnChanges, OnInit, Output, Renderer2, SimpleChanges, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-services/*';
import {AbstractControl, ControlValueAccessor, FormControl, NG_VALIDATORS, NG_VALUE_ACCESSOR, NgControl, ValidationErrors, Validators} from '@angular/forms';

@Component({
  selector: 'lc-switch',
  templateUrl: 'lc-switch.component.html',
  styleUrls: ['lc-switch.component.scss'
  ], providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcSwitchComponent),
      multi: true
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => LcSwitchComponent),
      multi: true
    }
  ]
})
export class LcSwitchComponent implements ControlValueAccessor, OnChanges, OnInit, DoCheck {

  @Input() public switchId: string;
  @Input() public lcValue: boolean = false;
  @Input() public label: string;
  @Input() public hideLabel: boolean = false;
  @Input() public tooltipPlacement: string = 'top';
  @Input() public isDisabled: boolean = false;
  @Input() public isRequired: boolean = false;
  @Input() public classes: string;
  @Input() public stateDescription: string;
  @Input() public stateClasses: string;
  @Input() public skipTabEmit: boolean = false;

  @Output() public valueChange = new EventEmitter<any>();

  @ViewChild('switchValue', { static: true }) public switchValue;
  @ViewChild('switchValue', { read: ElementRef, static: true }) public element: ElementRef;
  private parentControl: FormControl;

  public errorDisplayMsg: string = '';

  public onTouched: any = () => {};
  public onChange: any = () => {};

  constructor(private injector: Injector,
              private logger: LoggerService,
              private renderer: Renderer2) {
  }

  public get validator() {
    return Validators.compose([Validators.requiredTrue]);
  }

  public ngOnInit() {
    this.validateRequiredAttributes();

    // Get an instance of the parent control
    // We can delete this injector logic and the updateFormControlStateFromParent() function
    // if Angular ever implements this feature request: https://github.com/angular/angular/issues/17736
    const ngControl: NgControl = this.injector.get(NgControl, null);
    if (ngControl) {
      this.parentControl = ngControl.control as FormControl;
    } else {
      this.logger.warn('lc-switch-input component is missing form control binding for \'' + this.label + '\' field. Please use [(ngModel)].');
    }
  }

  public ngDoCheck(): void {
    // If you set a control's validity state via the parent's controller using this.myForm.form.controls['myControl'].markAsPristine(), markAsDirty(), markAsTouched(), or markAsUntouched(),
    // this function will automatically set the same state here in the child, which keeps parent and child synchronized
    this.updateFormControlStateFromParent();
  }

  public ngOnChanges(changes: SimpleChanges) {
    const isRequiredChanges = changes['isRequired'];
    if (isRequiredChanges != null && isRequiredChanges.currentValue !== isRequiredChanges.previousValue) {
      this.onChange(this.lcValue);
    }
  }

  private validateRequiredAttributes(): void {
    // this.logger.debug(`switchId: ${this.switchId}`);
    // this.logger.debug(`label: ${this.label}`);

    if (!this.switchId) {
      this.logger.warn('lc-switch requires a switchId');
    }
    if (!this.hideLabel && !this.label) {
      this.logger.warn('lc-switch requires a label');
    }
    if (this.hideLabel) {
      this.label = '';
    }
  }

  public emitUpdate(event: KeyboardEvent) {
    if (!(this.skipTabEmit && event.key === 'Tab' || event.shiftKey || event.key === 'Shift')) {
      this.onChange(this.lcValue);
      this.valueChange.emit(this.lcValue);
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
      if ((this.isRequired && !this.isDisabled && (this.lcValue == null || this.lcValue === false)) && error.required != null) {
        // This is the message we display under the input field
        this.errorDisplayMsg = 'This field must be switched on.';

        // This is the message inside this.switchValue.errors that developers can display when the user submits the form, etc if they want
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
        this.switchValue.control.markAsPristine();
      } else if (this.parentControl.dirty) {
        this.switchValue.control.markAsDirty();
      }

      if (this.parentControl.touched) {
        this.switchValue.control.markAsTouched();
      } else if (this.parentControl.untouched) {
        this.switchValue.control.markAsUntouched();
      }
    }
  }

}
