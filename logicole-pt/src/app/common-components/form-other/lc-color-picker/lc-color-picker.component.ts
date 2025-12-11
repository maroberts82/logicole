import {Component, ElementRef, forwardRef, HostListener, Injector, Input, OnChanges, OnInit, Renderer2, ViewChild} from '@angular/core';
import {AbstractControl, ControlValueAccessor, NG_VALIDATORS, NG_VALUE_ACCESSOR, ValidationErrors, Validators} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';

@Component({
  selector: 'lc-color-picker',
  templateUrl: './lc-color-picker.component.html',
  styleUrls: ['lc-color-picker.component.scss'],
  providers: [
    {
      provide: NG_VALUE_ACCESSOR,
      useExisting: forwardRef(() => LcColorPickerComponent),
      multi: true
    },
    {
      provide: NG_VALIDATORS,
      useExisting: forwardRef(() => LcColorPickerComponent),
      multi: true
    }
  ]
})
export class LcColorPickerComponent implements ControlValueAccessor, OnChanges, OnInit {

  @Input() public inputId: string;
  @Input() public label: string;
  @Input() public hideClearButton: boolean;
  @Input() public hideLabel: boolean;
  @Input() public isRequired: boolean;
  @Input() public isDisabled: boolean;
  @Input() public pattern: string;

  @ViewChild('colorPickerSelection') public colorPickerSelection;
  @ViewChild('colorPickerSelection', {read: ElementRef}) public element: ElementRef;

  public fill: string;
  public patternFill: string;
  public showColorPicker: boolean = false;
  public errorDisplayMsg: string = '';

  public onTouched: any = () => {
  }
  public onChange: any = () => {
  }

  @HostListener('document:click', ['$event'])
  public clickOutside($event) {
    if (!this.colorPickerSelection.nativeElement.contains($event.target)) {
      this.closeColorPicker();
    }
  }

  constructor(private injector: Injector,
              private logger: LoggerService,
              private renderer: Renderer2) {
  }

  public get validator() {
    return Validators.compose([Validators.required]);
  }

  public ngOnInit(): void {
    this.validateRequiredAttributes();
  }

  public ngOnChanges(): void {
    this.initializePatternFill();
  }

  private initializePatternFill(): void {
    this.patternFill = this.fill;

    if (this.pattern) {
      this.patternFill += '-' + this.pattern;
    }
  }

  public toggleColorPicker(): void {
    if (!this.isDisabled) {
      this.showColorPicker = !this.showColorPicker;
    }
  }

  public closeColorPicker(): void {
    this.showColorPicker = false;
  }

  public clickColor(hex: string): void {
    this.fill = hex;
    this.showColorPicker = false;
    this.initializePatternFill();
    this.onChange(this.fill);
  }

  public onClearColorClick(): void {
    this.fill = null;
    this.initializePatternFill();
    this.onChange(this.fill);
  }

  public writeValue(newValue: any): void {
    this.fill = newValue;
    this.initializePatternFill();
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
      if ((this.isRequired && !this.isDisabled && (this.fill == null)) && error.required != null) {
        this.errorDisplayMsg = 'Field is required.';

        // This is the message inside this.colorPickerSelection.errors that developers can display when the user submits the form, etc if they want
        err = {
          requiredFieldError: {
            errorMsg: this.label + ' is a required field.'
          }
        };
      }
    } else {
      this.errorDisplayMsg = '';
    }

    return err;
  }

  private validateRequiredAttributes(): void {
    if (!this.inputId) {
      this.logger.warn('lc-color-picker requires an inputId');
    }
    if (!this.label) {
      this.logger.warn('lc-color-picker requires a label.');
    }
  }
}
