import {Component, OnInit, DoCheck, OnChanges, Input, Output, EventEmitter, ViewChild, ElementRef, forwardRef, Injector, SimpleChanges} from '@angular/core';
import {AbstractControl, ControlValueAccessor, FormControl, NG_VALIDATORS, NG_VALUE_ACCESSOR, NgControl, ValidationErrors, Validators} from '@angular/forms';


/* EXAMPLE USE
 <lc-checkbox
 id="checkBox1"                       // OPTIONAL - can use the checkBoxId
 label="Blue"                         // OPTIONAL
 name="checkBox1"                     // only required if it's in an ngForm
 [checkBoxId]="'checkBox1'"           // OPTIONAL - can set the id on the component
 [ariaLabel]="'This is a checkbox'"   // OPTIONAL
 [required]="false"                   // OPTIONAL - Default is false
 [disabled]="false"                   // OPTIONAL - Default is false
 #checkBox1="ngModel"
 [(ngModel)]="selected"
 (change)='onChangeEvent($event)'     // OPTIONAL - if you need some event to happen on click
 >
 </lc-checkbox>
 */

@Component({
  selector: 'lc-checkbox',
  templateUrl: './lc-checkbox.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcCheckboxComponent),
      multi: true
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => LcCheckboxComponent),
      multi: true
    }
    ]
})

export class LcCheckboxComponent implements ControlValueAccessor, OnInit, DoCheck, OnChanges {

  @Input() public ariaLabel: string;
  @Input() public checkBoxId: string;
  @Input() public disabled: boolean = false;
  @Input() public label: string;
  @Input() public required: boolean;

  @Output() public change = new EventEmitter<any>();

  @ViewChild('checkBoxValue', { static: true }) public checkBoxValue;
  @ViewChild('checkBoxValue', { read: ElementRef, static: true }) public element: ElementRef;

  public lcValue: boolean;
  private parentControl: FormControl;

  public onChange: any = () => {};
  public onTouched: any = () => {};

  constructor(private injector: Injector) {
  }

  public get validator() {
    return Validators.compose([Validators.requiredTrue]);
  }

  public ngOnInit() {
    const ngControl: NgControl = this.injector.get(NgControl, null);
    if (ngControl) {
      this.parentControl = ngControl.control as FormControl;
    }
  }

  public ngOnChanges(changes: SimpleChanges) {
    const requiredChanges = changes['required'];
    const disabledChanges = changes['disabled'];
    if ((requiredChanges != null && requiredChanges.currentValue !== requiredChanges.previousValue)
      || (disabledChanges != null && disabledChanges.currentValue !== disabledChanges.previousValue)) {
      this.onChange(this.lcValue);
    }
  }

  public ngDoCheck(): void {
    // If you set a control's validity state via the parent's controller using this.myForm.form.controls['myControl'].markAsPristine(), markAsDirty(), markAsTouched(), or markAsUntouched(),
    // this function will automatically set the same state here in the child, which keeps parent and child synchronized
    this.updateFormControlStateFromParent();
  }

  public emitChange() {
    this.onChange(this.lcValue);
    this.change.emit(this.lcValue);
  }

  public registerOnChange(fn: () => void): void {
    this.onChange = fn;
  }

  public registerOnTouched(fn: () => void): void {
    this.onTouched = fn;
  }

  public updateFormControlStateFromParent(): void {
    if (this.parentControl != null) {
      if (this.parentControl.pristine) {
        this.checkBoxValue.control.markAsPristine();
      } else if (this.parentControl.dirty) {
        this.checkBoxValue.control.markAsDirty();
      }

      if (this.parentControl.touched) {
        this.checkBoxValue.control.markAsTouched();
      } else if (this.parentControl.untouched) {
        this.checkBoxValue.control.markAsUntouched();
      }
    }
  }

  public validate(ctrl: AbstractControl): ValidationErrors | null {
    return this.checkValidation(ctrl);
  }

  public checkValidation(ctrl: AbstractControl) {
    const error: ValidationErrors = this.validator(ctrl);
    let err = null;

    if (error != null) {
      if ((this.required && !this.disabled && (this.lcValue == null || this.lcValue === false)) && error.required != null) {

        // This is the message inside this.checkBoxValue.errors that developers can display when the user submits the form, etc if they want
        err = {
          requiredFieldError: {
            errorMsg: this.label + ' is a required field.'
          }
        };
      }
    }

    return err;
  }

  public writeValue(newValue: any): void {
    this.lcValue = newValue;
  }
}
