import {Component, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {LoggerService} from '@lc-services/*';

/*
  Description:  This component displays an entry field with a button next to it, on either the left or right side.

  Usage: Include this component in your page, with the possible following attributes:
   <lc-text-input-button
   [inputId]="'myValueEntry'"
   [charLimit]="400"
   [label]="'text for label shown above the input'"
   [isRequired]=false
   [isReadOnly]=false
   [name]="My Value"
   [placeholder]="'Add a new value...'"
   lcValue="{{valueText ? valueText : ''}}"
   [buttonPosition]="'right'"
   [buttonStyleClasses]="'btn btn-primary'"
   [buttonIcon]="'fa-save'"
   [buttonText]="'Save'"
   [buttonTooltip]="'Click to save the value'"
   (callback)="saveValue($event)"
   (quantityChange)="valueChanged()"
   >
   </lc-text-input-button>


 Explained:
   <lc-text-input-button
   [inputId]="'myValueEntry'"                               ==> html id field for the input and buttons, button ids will be generated like 'myValueEntryLeftButton' or 'myValueEntryRightButton'
   [charLimit]="400"                                        ==> max number of characters to allow in the input field
   [label]="'text for label shown above the input'"         ==> this label will appear above (left-justified) the input field
   [isRequired]=false                                       ==> controls if a red 'required' border is shown around the input field
   [isReadOnly]=false                                       ==> controls if the input field is read-only
   [name]="Note"                                           ==> tooltip for the input field
   [placeholder]="'Add a value...'"                         ==> placeholder (example text within the input that is shown until the user starts to type
   lcValue="{{noteToEdit ? noteToEdit.noteText : ''}}"   ==> value of the input field, from your component
   [buttonPosition]="'right'"                               ==> controls the placement of the button, values are either 'right' or 'left'
   [buttonStyleClasses]="'btn btn-primary'"                 ==> controls the style of the button(s), if unspecified, the default is 'btn btn-primary'
   [buttonIcon]="'fa-save'"                                 ==> controls the icon shown on the button(s), should be a fa icon
   [buttonText]="'Save'"                                    ==> button text
   [buttonTooltip]="'Click to perform action'"              ==> tooltip for the button
   (callback)="saveValue($event)"                           ==> function that will be called when the button is clicked to save the value in the input, new value is in the parameter
   (quantityChange)="valueChanged()"                        ==> event emitted when the input is changed
   >
   </lc-text-input-button>

*/
@Component({
  selector: 'lc-text-input-button',
  templateUrl: './lc-text-input-button.component.html'
})
export class LcTextInputButtonComponent implements OnInit {

  private defaultMaxChar: number = 120;
  @Input() public inputId: string;
  @Input() public charLimit: number;
  @Input() public label: string;
  @Input() public hideLabel: boolean;
  @Input() public isRequired: boolean;
  @Input() public isReadOnly: boolean;
  @Input() public allowSubmitOnEnterKeyPress: boolean;
  @Input() public title: string;
  @Input() public placeholder: string;
  @Input() public lcValue: string;
  @Input() public buttonPosition: string;
  @Input() public buttonStyleClasses: string;
  @Input() public buttonIcon: string;
  @Input() public buttonText: string;
  @Input() public buttonTooltip: string;
  @Output() public callback = new EventEmitter<string>();
  @Output() public quantityChange = new EventEmitter();
  public hasFocus: boolean;

  constructor(private logger: LoggerService) {
  }

  public ngOnInit() {
    this.validateRequiredAttributes();
    if (this.charLimit === undefined || this.charLimit === null) {
      this.charLimit = this.defaultMaxChar;
    }
    if (this.buttonStyleClasses === undefined || this.buttonStyleClasses === null) {
      this.buttonStyleClasses = 'btn btn-primary';
    }
    if (this.allowSubmitOnEnterKeyPress === undefined || this.allowSubmitOnEnterKeyPress === null) {
      this.allowSubmitOnEnterKeyPress = true;
    }
  }

  private validateRequiredAttributes(): void {
    if (!this.inputId) {
      this.logger.warn('lc-text-input-button requires an inputId');
    }
    if (!this.label && !this.hideLabel) {
      this.logger.warn('lc-text-input-button requires a label. Set "hideLabel" to true, if needed');
    }
  }

  public emitOnKeyUp(e: KeyboardEvent) {
    if (e.key === 'Enter' && this.allowSubmitOnEnterKeyPress) {
      this.emitUpdate();
    }
  }

  public emitUpdate() {
    this.callback.emit(this.lcValue);
    this.quantityChange.emit();
    this.lcValue = '';
  }

  public emitChange() {
    this.quantityChange.emit();
  }

}
