import {Directive, Input} from '@angular/core';
import {AbstractControl, NG_VALIDATORS, ValidationErrors, Validator, ValidatorFn} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';

@Directive({
  selector: '[lcContactSelectedDirective]',
  providers: [{
    provide: NG_VALIDATORS,
    useExisting: LcContactSelectedDirective,
    multi: true
  }]
})
export class LcContactSelectedDirective implements Validator {

  @Input() public lcIsSelected: boolean;

  constructor(public logger: LoggerService) { }

  public validate(control: AbstractControl): {[key: string]: any} | null {
    if (!this.lcIsSelected || !control.value) {
      return { 'contactNotSelected': true }; // return object if the validation is not passed.
    }
    return null; // return null if validation is passed.
  }

}
