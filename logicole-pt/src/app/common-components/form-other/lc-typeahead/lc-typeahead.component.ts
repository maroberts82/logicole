import {Component, DoCheck, ElementRef, EventEmitter, forwardRef, Injector, Input, OnChanges, OnInit, Output, Renderer2, ViewChild, SimpleChanges} from '@angular/core';
import {TypeaheadMatch} from 'ngx-bootstrap/typeahead';
import {AbstractControl, ControlValueAccessor, FormControl, NG_VALIDATORS, NG_VALUE_ACCESSOR, NgControl, ValidationErrors, Validators} from '@angular/forms';
import {LoggerService} from '@lc-services/*';
import {Observable} from 'rxjs';

/*
 Description:  This component provides an input for a typeahead drop down list.
 The list can either be a simple list of strings or numbers or a list of objects

 Usage: Include this component in your page, with the possible following attributes:
 <lc-typeahead
 [(ngModel)]="Customer.location.state"
 [typeaheadViewData]="'stateFullName'"
 [label]="'States'"
 [inputId]="statesTypeaheadInput"
 [isRequired]="true"
 [isReadOnly]="isReadOnly"
 [entireList]="states"
 [entireList$]="nomenclatureDropdownList$"
 [disableHighlight] = "true"
 [typeaheadWaitMs] = 300
 [placeHolder]="'Suppliers...'"
 (inputChange)="Customer.location.state  = $event"
 #statesTypeaheadInput="ngModel" name="statesTypeaheadInput"
 ></lc-typeahead>


 Explained:
 <lc-typeahead
 [(ngModel)]="Customer.location.state"              ==> your local variable with the initial value
 [typeaheadViewData]="'stateFullName'"              ==> REQUIRED If list of objects, this is the data field you want displayed in the typeahead
 [label]="'States'"                                 ==> name to display above the entry or empty string to hide tht name
 [inputId]="'statesTypeaheadInput'"                 ==> id/name (html attributes) that you want to associate with this input
 [isRequired]="true"                                ==> OPTIONAL - default is false. If true, displays a red asterisk next to the field
 [isReadOnly]="false"                               ==> OPTIONAL - default is false. If true, the field is read-only
 [allowFreeText}="true"                             ==> OPTIONAL - default is false. Allows user to enter text not from the list.
 [entireList]="states"                              ==> The list used for the typeahead. If it's a simple list of strings omit [typeaheadViewData]
 [entireList$]="nomenclatureDropdownList$"          ==> Optional - An Observable on the list used for the typeahead.
 [disableHighlight] = "true"                        ==> Optional - default is false. If true the matching substrings in Options will not be high lighted.
 [typeaheadWaitMs]=300                              ==> Optional - default is 300, minimal wait time after last character typed before typeahead kicks in
 [placeHolder]="'Choose A State...'"                ==> OPTIONAL
 (inputChange)="Customer.location.state = $event"   ==> your local variable will receive updates via this event
 #statesTypeaheadInput="ngModel" name="statesTypeaheadInput"  ==> OPTIONAL (but recommended) access the input in your controller via @ViewChild('statesTypeaheadInput') statesTypeaheadInput: NgControl
 >
 </lc-currency-input>

 */

/*
********** THIS COMPONENT IS DEPRECATED, USE LC-DROPDOWN **********
 */

@Component({
  selector: 'lc-typeahead',
  templateUrl: './lc-typeahead.component.html',
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcTypeaheadComponent),
      multi: true
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => LcTypeaheadComponent),
      multi: true
    }
  ]
})
export class LcTypeaheadComponent implements ControlValueAccessor, OnChanges, OnInit, DoCheck {

  @Input() public typeaheadValue: any = '';
  @Input() public inputId: string;
  @Input() public isReadOnly: boolean = false;
  @Input() public allowFreeText: boolean = false;
  @Input() public label: string;
  @Input() public typeaheadViewData: string;
  @Input() public entireList: any[];
  @Input() public entireList$: Observable<any[]>;
  @Input() public placeHolder: string;
  @Input() public isRequired: boolean = false;
  @Input() public charLimit: number;
  @Input() public classes: string = '';
  @Input() public disableHighlight: boolean = false;
  @Input() public typeaheadWaitMs: number = 300;
  @Input() public trim: boolean = true;
  @Output() public inputChange = new EventEmitter<any>();
  public hasFocus: boolean;

  @ViewChild('typeaheadInput', { static: true }) public typeaheadInput;
  @ViewChild('typeaheadInput', { read: ElementRef, static: true }) public element: ElementRef;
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

  public ngOnInit(): void {

    this.validateRequiredAttributes();

    // Get an instance of the parent control
    // We can delete this injector logic and the updateFormControlStateFromParent() function
    // if Angular ever implements this feature request: https://github.com/angular/angular/issues/17736
    const ngControl: NgControl = this.injector.get(NgControl, null);
    if (ngControl) {
      this.parentControl = ngControl.control as FormControl;
    } else {
      this.logger.warn('lc-typeahead component is missing form control binding for \'' + this.label + '\' field. Please use [(ngModel)].');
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
      this.onChange(this.typeaheadValue);
    }
  }

  private validateRequiredAttributes(): void {
    if (!this.inputId) {
      this.logger.warn('lc-typeahead requires an inputId');
    }
    if (!this.label) {
      this.logger.warn('lc-typeahead requires a label.');
    }
  }

  public emitChange(selected): void {
    this.onChange(this.typeaheadValue);
    this.inputChange.emit(selected);
  }

  public preventFreeformInput(): void {
    if (!this.allowFreeText) {
      if (this.typeaheadViewData) {
        for (let i: number = 0; i < this.entireList.length; i++) {
          if (this.entireList[i][this.typeaheadViewData] === this.typeaheadValue) {
            return;
          }
        }
      } else {
        for (let i: number = 0; i < this.entireList.length; i++) {
          if (this.entireList[i] === this.typeaheadValue) {
            return;
          }
        }
      }

      this.typeaheadValue = '';
      this.onChange(this.typeaheadValue);
     // this.inputChange.emit(this.typeaheadValue);
    }
  }

  public typeaheadOnSelect(event: TypeaheadMatch): void {
    this.onChange(event.item);
    this.inputChange.emit(event.item);
  }

  public writeValue(newValue: any): void {
    this.typeaheadValue = newValue;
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
      if ((this.isRequired && !this.isReadOnly && (this.typeaheadValue == null || this.typeaheadValue === '')) && error.required != null) {
        // This is the message we display under the input field
        this.errorDisplayMsg = 'Field is required.';

        // This is the message inside this.typeaheadInput.errors that developers can display when the user submits the form, etc if they want
        err = {
          requiredFieldError: {
            errorMsg: this.label + ' is a required field.'
          }
        };
      }
    }

    return err;
  }

  public removeHighlights(match: TypeaheadMatch, query: Array<String>): String {
    return match.value;
  }

  public updateFormControlStateFromParent(): void {
    if (this.parentControl != null) {
      if (this.parentControl.pristine) {
        this.typeaheadInput.control.markAsPristine();
      } else if (this.parentControl.dirty) {
        this.typeaheadInput.control.markAsDirty();
      }

      if (this.parentControl.touched) {
        this.typeaheadInput.control.markAsTouched();
      } else if (this.parentControl.untouched) {
        this.typeaheadInput.control.markAsUntouched();
      }
    }
  }

  public addTrim(): void {
    if (this.allowFreeText && this.trim && this.typeaheadValue) {
      this.typeaheadValue = this.typeaheadValue.trim();
      this.emitChange(this.typeaheadValue);
    }
  }
}
