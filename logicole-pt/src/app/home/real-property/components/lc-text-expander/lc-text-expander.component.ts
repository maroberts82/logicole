import {Component, forwardRef, Input} from '@angular/core';
import {MessageBoxConfiguration} from '@lc-app-models';
import {AbstractControl, ControlValueAccessor, NG_VALIDATORS, NG_VALUE_ACCESSOR, ValidationErrors} from '@angular/forms';

@Component({
  selector: 'lc-text-expander',
  templateUrl: './lc-text-expander.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcTextExpanderComponent),
      multi: true
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => LcTextExpanderComponent),
      multi: true
    }
  ]
})
export class LcTextExpanderComponent implements ControlValueAccessor {
  @Input() public collapsed: boolean = false;
  @Input() public editing: boolean = false;
  @Input() public isRequired: boolean = false;
  @Input() public headerTitle: string;
  @Input() public sectionId: string;
  @Input() public buttonId: string;
  @Input() public text: string;
  @Input() public model: any;
  @Input() public configuration: MessageBoxConfiguration;
  @Input() public textAreaTitle: string;
  @Input() public name: string;
  @Input() public label: string;

  public messageBoxClicked: boolean = false;
  public errorDisplayMsg: string = '';
  public disabled: boolean;
  public onTouched: any = () => {};
  public onChange: any = () => {};

  public clickHandlerForButton() {
    this.messageBoxClicked = true;
  }

  public clickHandlerForMessageBoxControl() {
    this.messageBoxClicked = false;
  }

  public updatedModel(value: string) {
    this.onChange(value);
    this.writeValue(value);
  }

  public registerOnChange(fn: any): void {
    this.onChange = fn;
  }

  public registerOnTouched(fn: any): void {
    this.onTouched = fn;
  }

  public writeValue(value: string): void {
    this.model = value ? value : '';
  }

  public validate(ctrl: AbstractControl): ValidationErrors | null {
    let err = null;
    if (this.isRequired && !this.model) {
      err = {
        requiredFieldError: {
          errorMsg: this.headerTitle + ' is a required field.'
        }
      };
    }
    return err;
  }

  public setDisabledState(isDisabled: boolean): void {
    this.disabled = isDisabled;
  }
}
