import {Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges, ViewChild} from '@angular/core';
import {MessageBoxConfiguration, MessageBoxIcon} from '@lc-app-models';
import {LoggerService} from '@lc-logger-service';
import {BsModalRef, ModalDirective, ModalOptions} from 'ngx-bootstrap/modal';

@Component({
  selector: 'lc-message-box',
  templateUrl: './lc-message-box.component.html',
})
export class LcMessageBoxComponent implements OnInit, OnChanges {
  @Input() public messageBoxId: string;
  @Input() public messageBoxClass: string;
  @Input() public title: string;
  @Input() public message: string;
  @Input() public configuration: MessageBoxConfiguration;
  @Output() public buttonClicked: EventEmitter<string> = new EventEmitter();
  @Output() public modalHide: EventEmitter<string> = new EventEmitter();

  @ViewChild('msgBoxDiv', { static: true }) public msgBoxModalRef: ModalDirective;

  private isVisible: boolean = false;

  constructor(private logger: LoggerService) {}

  public ngOnInit() {
    if (!this.messageBoxId) {
      this.logger.warn('messageBoxId is required');
    }
  }

  public ngOnChanges(changes: SimpleChanges): void {
    if (changes.hasOwnProperty('isVisible')) {
      if (changes['isVisible'].currentValue !== changes['isVisible'].previousValue) {
        this.changeMessageBoxVisibility();
      }
    }
  }

  public showDialog(): void {
    this.isVisible = true;
    this.changeMessageBoxVisibility();
  }

  public hideDialog(): void {
    this.isVisible = false;
    this.changeMessageBoxVisibility();
  }

  public onButtonClicked(buttonType: string): void {
    setTimeout(() => {
      this.buttonClicked.emit(buttonType);
    });
    if (this.isNullOrUndefined(this.configuration.parentCloseModal) || !this.configuration.parentCloseModal) {
      this.msgBoxModalRef.hide();
    }
  }

  public showYesNoButtons(): boolean {
    let showYesNoButtons: boolean = false;
    if (!this.isNullOrUndefined(this.configuration)) {
      showYesNoButtons = this.configuration.showYesNoButtons;
    }
    return showYesNoButtons;
  }

  public showOkCancelButtons(): boolean {
    let showOkCancelButtons: boolean = false;
    if (!this.isNullOrUndefined(this.configuration)) {
      showOkCancelButtons = this.configuration.showOkCancelButtons;
    }
    return showOkCancelButtons;
  }

  public showCloseButton(): boolean {
    let showCloseButton: boolean = true;
    if (!this.isNullOrUndefined(this.configuration)) {
      showCloseButton = this.configuration.showCloseButton;
    }
    return showCloseButton;
  }

  private changeMessageBoxVisibility(): void {
    if (this.isVisible) {
      const modalOptions: ModalOptions = new ModalOptions();
      if (!this.isNullOrUndefined(this.configuration)) {
        if (!this.isNullOrUndefined(this.configuration.useAnimation)) {
          modalOptions.animated = this.configuration.useAnimation;
        }
        if (!this.isNullOrUndefined(this.configuration.showBackdrop)) {
          modalOptions.backdrop = this.configuration.showBackdrop;
        }
        if (!this.isNullOrUndefined(this.configuration.allowBackdropClickToClose)) {
          modalOptions.ignoreBackdropClick = !this.configuration.allowBackdropClickToClose;
        }
        if (!this.isNullOrUndefined(this.configuration.allowEscapeToClose)) {
          modalOptions.keyboard = this.configuration.allowEscapeToClose;
        }
      }
      this.msgBoxModalRef.config = modalOptions;
      this.msgBoxModalRef.show();
    } else {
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

  public showInformationIcon(): boolean {
    let showInformationIcon: boolean = false;
    if (!this.isNullOrUndefined(this.configuration)) {
      if (!this.isNullOrUndefined(this.configuration.icon)) {
        showInformationIcon = (this.configuration.icon === MessageBoxIcon.informationIcon);
      }
    }
    return showInformationIcon;
  }

  public showWarningIcon(): boolean {
    let showWarningIcon: boolean = false;
    if (!this.isNullOrUndefined(this.configuration)) {
      if (!this.isNullOrUndefined(this.configuration.icon)) {
        showWarningIcon = (this.configuration.icon === MessageBoxIcon.warningIcon);
      }
    }
    return showWarningIcon;
  }

  public showErrorIcon(): boolean {
    let showErrorIcon: boolean = false;
    if (!this.isNullOrUndefined(this.configuration)) {
      if (!this.isNullOrUndefined(this.configuration.icon)) {
        showErrorIcon = (this.configuration.icon === MessageBoxIcon.errorIcon);
      }
    }
    return showErrorIcon;
  }

  public showNoIcon(): boolean {
    let showNoIcon: boolean = false;
    if (!this.isNullOrUndefined(this.configuration)) {
      if (!this.isNullOrUndefined(this.configuration.icon)) {
        showNoIcon = (this.configuration.icon === MessageBoxIcon.noIcon);
      }
    }
    return showNoIcon;
  }

  public onHide() {
    this.modalHide.emit('hideModal');
  }
}
