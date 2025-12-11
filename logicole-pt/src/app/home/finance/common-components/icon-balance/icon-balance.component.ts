import {Component, Input, OnInit, ViewChild} from '@angular/core';
import {LcMessageBox2Component} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {NotificationService} from '@lc-services/*';
import {BalanceDisplayText, IconDisplayMode} from '../../enums/icon-display-mode.enum';

@Component({
  selector: 'lc-icon-balance',
  templateUrl: './icon-balance.component.html',
  styleUrls: ['./icon-balance.component.scss']
})
export class IconBalanceComponent implements OnInit {
  private defaultText: string = 'Available Balance Calculation';

  @ViewChild('messageBox') public messageBox: LcMessageBox2Component;
  public messageConfig: MessageBoxConfiguration = {
    showButtons: 'showCloseButton',
    modalSize: 'medium',
    allowBackdropClickToClose: false,
    allowEscapeToClose: false
  };

  // Used for showing balances
  @Input() public displayText: string = BalanceDisplayText.BALANCE_FORMULA;
  @Input() public clazz: string = 'fas fa-info-circle text-info pl-2';
  @Input() public title: string = this.defaultText;
  @Input() public displayMode: IconDisplayMode = IconDisplayMode.Content;
  public show: boolean = false;

  // UI Template Only
  public IconDisplayType = IconDisplayMode;
  constructor(private notificationService: NotificationService) { }

  public ngOnInit(): void {
  }

  public onToggleInfo() {
    switch (this.displayMode) {
      case IconDisplayMode.MessageBox: {
        this.messageBox.showDialog();
        break;
      }
      case IconDisplayMode.Notification: {
        this.notificationService.successMsg(this.displayText);
        break;
      }
      case IconDisplayMode.Alert: {
        alert(this.displayText);
        break;
      }
      default: {
        this.show = !this.show;
        break;
      }
    }
  }
}
