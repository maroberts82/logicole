import {Component, Input} from '@angular/core';
import {NotificationService} from '@lc-services/*';

@Component({
  selector: 'lc-clipboard-copy',
  templateUrl: './lc-clipboard-copy.component.html'
})
export class LcClipboardCopyComponent {

  @Input() public id: string;
  @Input() public label: string;
  @Input() public value: string;

  constructor(private notificationService: NotificationService) {
  }

  public copyTextToClipBoard(inputElement: HTMLInputElement) {
    inputElement.disabled = false;
    inputElement.focus();
    inputElement.select();
    const successful = document.execCommand('copy');
    inputElement.setSelectionRange(0, 0);
    inputElement.disabled = true;
    if (successful) {
      this.notificationService.successMsg('Value copied to clipboard.');
    } else {
      this.notificationService.errorMsg('There was a problem copying.');
    }
  }

}
