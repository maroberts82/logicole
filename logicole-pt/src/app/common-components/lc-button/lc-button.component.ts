import {Component, ElementRef, EventEmitter, HostListener, Input, OnInit, Output, ViewChild} from '@angular/core';

@Component({
  selector: 'lc-button',
  templateUrl: './lc-button.component.html'
})
export class LcButtonComponent implements OnInit {

  private static types = [
    {value: 'save', icon: 'fa-save', buttonClass: 'btn-primary', defaultText: 'Save', defaultTitle: 'Save'},
    {value: 'delete', icon: 'fa-trash', buttonClass: 'btn-danger', defaultText: 'Delete', defaultTitle: 'Delete'},
    {value: 'back', icon: 'fa-arrow-left', buttonClass: 'btn-primary', defaultText: 'Back', defaultTitle: 'Back'},
    {value: 'ok', icon: 'fa-check', buttonClass: 'btn-primary', defaultText: 'OK', defaultTitle: 'OK'},
    {value: 'cancel', icon: 'fa-times', buttonClass: 'btn-primary', defaultText: 'Cancel', defaultTitle: 'Cancel'},
    {value: 'yes', icon: 'fa-check', buttonClass: 'btn-primary', defaultText: 'Yes', defaultTitle: 'Yes'},
    {value: 'no', icon: 'fa-times', buttonClass: 'btn-primary', defaultText: 'No', defaultTitle: 'No'},
    {value: 'new', icon: 'fa-plus', buttonClass: 'btn-primary', defaultText: 'New', defaultTitle: 'New Record'},
    {value: 'edit', icon: 'fa-pencil-alt', buttonClass: 'btn-primary', defaultText: 'Edit', defaultTitle: 'Edit'},
    {value: 'next', icon: 'fa-arrow-right', buttonClass: 'btn-primary', defaultText: 'Next', defaultTitle: 'Next'},
    {value: 'search', icon: 'fa-search', buttonClass: 'btn-primary', defaultText: 'Search', defaultTitle: 'Search'},
    {value: 'refresh', icon: 'fa-sync-alt', buttonClass: 'btn-primary', defaultText: 'Refresh', defaultTitle: 'Refresh'},
    {value: 'reset', icon: 'fa-undo', buttonClass: 'btn-primary', defaultText: 'Reset', defaultTitle: 'Reset'},
    {value: 'select', icon: 'fa-arrow-right', buttonClass: 'btn-success', defaultText: 'Select', defaultTitle: 'Select'},
    {value: 'flip', icon: 'fa-exchange-alt', buttonClass: 'btn-primary', defaultText: '', defaultTitle: 'Flip'},
    {value: 'notification', icon: 'fa-bell', buttonClass: '', defaultText: '', defaultTitle: 'View Notifications'},
    {value: 'other', icon: '', buttonClass: '', defaultText: '', defaultTitle: ''},
    {value: 'close', icon: 'fa-times', buttonClass: 'btn-primary', defaultText: 'Close', defaultTitle: 'Close'},
    {value: 'add', icon: 'fa-plus', buttonClass: 'btn-primary', defaultText: 'Add', defaultTitle: 'Add Record'},
    {value: 'remove', icon: 'fa-minus', buttonClass: 'btn-primary', defaultText: 'Remove', defaultTitle: 'Remove Record'},
    {value: 'dismiss', icon: 'fa-share', buttonClass: 'btn-primary', defaultText: 'Dismiss', defaultTitle: 'Dismiss Record'},
    {value: 'view', icon: 'fa-eye', buttonClass: 'btn-primary', defaultText: 'View', defaultTitle: 'View'},
    {value: 'approve', icon: 'fa-thumbs-up', buttonClass: 'btn-primary', defaultText: 'Approve', defaultTitle: 'Approve'},
    {value: 'finalize', icon: 'fa-save', buttonClass: 'btn-primary', defaultText: 'Finalize', defaultTitle: 'Finalize'},
    {value: 'promote', icon: 'fa-save', buttonClass: 'btn-primary', defaultText: 'Promote', defaultTitle: 'Promote'}
  ];

  @Input() public buttonId: string;
  @Input() public type: string;
  @Input() public text: string;
  @Input() public title: string;
  @Input() public titleAsTooltip: boolean;
  @Input() public tooltipPlacement: string = 'auto';
  @Input() public icon: string;
  @Input() public isDisabled: boolean;
  @Input() public classes: string;
  @Input() public ariaLabel: string;
  @Input() public ngClasses: string;
  @Input() public otherUseBtnPrimary: boolean = true;
  @Input() public accessKeyValue: string;
  @Output() public buttonClicked = new EventEmitter<any>();

  @ViewChild('buttonElement') public buttonElement: ElementRef;

  public _classes: string;
  public isDisabledAfterClick: boolean = false;

  constructor() {
  }

  /* This prevents the double click which is not needed on any of our buttons */
  @HostListener('click', ['$event'])
  public clickEvent(event) {
    this.isDisabledAfterClick = true;
    setTimeout(() => {
      this.isDisabledAfterClick = false;
    }, 1000);
  }

  public ngOnInit(): void {
    const typeFound = LcButtonComponent.types.find(type => type.value === this.type);
    if (typeFound) {
      this._classes = typeFound.buttonClass || (this.otherUseBtnPrimary ? 'btn-primary' : '');
      this._classes += ' ' + (this.classes || '');
      this.icon = typeFound.icon || this.icon;
      this.text = this.text === undefined ? typeFound.defaultText : this.text;
      this.title = this.title === undefined ? typeFound.defaultTitle : this.title;
    } else {
      console.error(`Invalid type '${this.type}' for element '${this.buttonId}'`);
    }
  }

  public onClickButton(event) {
    this.buttonClicked.emit(event);
}

}
