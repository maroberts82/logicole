import {Component, ElementRef, EventEmitter, Input, OnDestroy, OnInit, Output, ViewChild} from '@angular/core';
import {MessageBoxConfiguration, MessageBoxIcon} from '@lc-app-models';
import {LoggerService} from '@lc-logger-service';
import {ModalDirective} from 'ngx-bootstrap/modal';
import {distinctUntilChanged} from 'rxjs/operators';

enum ButtonRowEnum {
  YesNoButtons,
  OkCancelButtons,
  CloseButton,
  YesNoCascadeButtons
}

export enum ButtonTypeEnum {
  No,
  Yes,
  OK,
  Cancel,
  Close,
  YesCascade
}

@Component({
  selector: 'lc-message-box2',
  templateUrl: './lc-message-box2.component.html',
  styleUrls: ['./lc-message-box2.component.scss']
})
export class LcMessageBox2Component implements OnInit, OnDestroy {
  @Input() public messageBoxId: string;
  @Input() public title: string;
  @Input() public message: string;
  @Input() public configuration: MessageBoxConfiguration;
  @Output() public buttonClicked: EventEmitter<ButtonTypeEnum> = new EventEmitter();

  @ViewChild('msgBoxDiv', { static: true }) public msgBoxModalRef: ModalDirective;

  //  Enum's used in Template
  public MessageBoxIcon = MessageBoxIcon;
  public ButtonRowEnum = ButtonRowEnum;
  public ButtonTypeEnum = ButtonTypeEnum;

  // Default to Yes/No buttons
  public buttonRow: ButtonRowEnum = ButtonRowEnum.YesNoButtons;

  constructor(private logger: LoggerService, private elementRef: ElementRef) {}

  public ngOnInit() {
    if (!this.messageBoxId) {
      this.logger.warn('messageBoxId is required');
    }

    if (this.msgBoxModalRef && this.configuration) {
      this.msgBoxModalRef.config = {
        animated: this.getConfigValue(this.configuration.useAnimation),
        backdrop: this.getConfigValue(this.configuration.showBackdrop),
        ignoreBackdropClick: this.getConfigValue(this.configuration.allowBackdropClickToClose, true),
        keyboard: this.getConfigValue(this.configuration.allowEscapeToClose),
      };
      this.determineButtonRow();
    }

    this.buttonClicked
      .pipe(
        distinctUntilChanged()
      );
  }

  private getConfigValue(property: boolean, reverseValue: boolean = false): boolean {
    const configValue = (property === undefined || property === null) ? true : property;
    return (!reverseValue) ? configValue : !configValue;
  }

  private determineButtonRow() {
    switch (this.configuration.showButtons) {
      case 'showYesNoButtons':
        return this.buttonRow = ButtonRowEnum.YesNoButtons;
      case 'showOkCancelButtons':
        return this.buttonRow = ButtonRowEnum.OkCancelButtons;
      case 'showCloseButton':
        return this.buttonRow = ButtonRowEnum.CloseButton;
      case 'showYesNoCascadeButtons':
        return this.buttonRow = ButtonRowEnum.YesNoCascadeButtons;
    }
  }

  public showDialog(): void {
    this.addMessageBoxNode();
    this.msgBoxModalRef.show();
  }

  // Need to add bootstrap's modal as a peer to the backdrop, if not, the modal appears behind the backdrop and is unusable
  private addMessageBoxNode() {
    this.removeMessageBoxNode();
    document.body.appendChild(this.elementRef.nativeElement);
  }

  private removeMessageBoxNode() {
    const messageBoxNode = this.elementRef.nativeElement;
    const containsMessageBoxNode = document.body.contains(messageBoxNode);
    if (containsMessageBoxNode) {
      // Make sure messageBox does not appear deep in the DOM, should only be a peer as the backdrop
      const parentNode = messageBoxNode.parentNode;
      parentNode.removeChild(messageBoxNode);
    }
  }

  public hideDialog(): void {
    this.msgBoxModalRef.hide();
  }

  public onButtonClicked(buttonType: ButtonTypeEnum): void {
    this.buttonClicked.emit(buttonType);
    if (!!!this.configuration.parentCloseModal) {
      this.msgBoxModalRef.hide();
    }
  }

  private isNullOrUndefined(object: any): boolean {
    let isNullOrUndefined = false;
    if ((object === null) || (object === undefined)) {
      isNullOrUndefined = true;
    }
    return isNullOrUndefined;
  }

  public isLargeModal(): boolean {
    let isLargeModal: boolean = true;
    if (!this.isNullOrUndefined(this.configuration)) {
      if (!this.isNullOrUndefined(this.configuration.modalSize)) {
        isLargeModal = this.isModalSize('large');
      } else {
        if (!this.isNullOrUndefined(this.configuration.showLargeModal)) {
          isLargeModal = this.configuration.showLargeModal;
        }
      }
    }
    return isLargeModal;
  }

  public isModalSize(modalSize: string): boolean {
    let isModalSize: boolean = false;
    if (!this.isNullOrUndefined(this.configuration)) {
      if (!this.isNullOrUndefined(this.configuration.modalSize)) {
        isModalSize = this.configuration.modalSize === modalSize;
      }
    }
    return isModalSize;
  }

  public isSmallModal(): boolean {
    let isSmallModal: boolean = false;
    if (!this.isNullOrUndefined(this.configuration)) {
      if (!this.isNullOrUndefined(this.configuration.modalSize)) {
        isSmallModal = this.isModalSize('small');
      } else {
        if (!this.isNullOrUndefined(this.configuration.showLargeModal)) {
          isSmallModal = !this.configuration.showLargeModal;
        }
      }
    }
    return isSmallModal;
  }

  public showIcon(messageBoxIcon: MessageBoxIcon): boolean {
    switch (messageBoxIcon) {
      case MessageBoxIcon.informationIcon:
      case MessageBoxIcon.warningIcon:
      case MessageBoxIcon.errorIcon:
      case MessageBoxIcon.noIcon:
        return !!this.configuration.icon && this.configuration.icon === messageBoxIcon;
      default:
        return false;
    }
  }
  public onHide($event: ModalDirective) {
    this.removeMessageBoxNode();
  }

  public ngOnDestroy() {
    this.removeMessageBoxNode();
  }
}
