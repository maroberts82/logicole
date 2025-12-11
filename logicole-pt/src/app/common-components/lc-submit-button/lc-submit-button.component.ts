import {Component, Input, OnInit, HostListener, EventEmitter, Output} from '@angular/core';

/*
  Notes: Use lc-submit-button inside a form. Use in conjunction with (ngSubmit) on your form:
  <form (ngSubmit)="yourSubmitFunction()" #yourForm="ngForm">
    ... // form controls

    <lc-submit-button
      buttonId="submitButton"
      [titleAsTooltip]="true"
      (buttonClicked)="yourSubmitFunction()">
    </lc-submit-button>
  </form>
*/

@Component({
  selector: 'lc-submit-button',
  templateUrl: './lc-submit-button.component.html'
})
export class LcSubmitButtonComponent implements OnInit {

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
  @Output() public buttonClicked = new EventEmitter<any>();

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
    this.classes = this.classes ? this.classes : 'btn-primary';
    this.icon = this.icon ? this.icon : 'fa-save';
    this.text = this.text ? this.text : 'Submit';
    this.title = this.title ? this.title : 'Click to submit';
  }

  public onClickButton(event) {
    this.buttonClicked.emit(event);
  }
}
