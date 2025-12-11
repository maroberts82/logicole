import {Component, EventEmitter, Input, OnInit, Output, ViewChild} from '@angular/core';
import {MessageBoxConfiguration} from '@lc-app-models';
import {LcMessageBoxComponent} from '@lc-common-components';

@Component({
  selector: 'lc-message-box-control',
  templateUrl: './lc-message-box-control.component.html',
})
export class LcMessageBoxControlComponent implements OnInit {
  private messageBoxDefaultText: string = 'messageBox';
  @Input() public configuration: MessageBoxConfiguration;
  @Input() public editing: boolean;
  @Input() public content: string;
  @Input() public messageBoxId: string = this.messageBoxDefaultText;
  @Input() public messageBoxTitle: string;
  @Input() public textAreaInputId: string = this.messageBoxDefaultText;
  @Input() public textAreaName: string = this.messageBoxDefaultText;
  @Input() public textAreaTitle: string;
  @Input() public textAreaLabel: string = 'Edit';
  @Input() public model: string;
  @Input() public clickHander: () => void;
  @Output() public messageBoxClicked: EventEmitter<boolean> = new EventEmitter<boolean>();
  @Output() public callback: EventEmitter<string> = new EventEmitter<string>();

  @ViewChild('messageBox', {static: true}) public messageBox: LcMessageBoxComponent;
  constructor() { }

  public ngOnInit() {
    this.messageBox.showDialog();
  }

  public onButtonClicked($event: string) {
    if (this.clickHander) {
      this.clickHander();
    }
  }

  public updateParentModel($event: string) {
    this.callback.emit($event);
  }
}
