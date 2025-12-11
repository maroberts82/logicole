import {Component, EventEmitter, Input, Output, ViewChild} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {AbiUtilityApiService} from '../../services/abi-utility-api.service';
import {LcMessageBoxComponent} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';

@Component({
  selector: 'lc-abi-purge-requests-control',
  templateUrl: './abi-purge-requests-control.component.html'
})
export class AbiPurgeRequestsControlComponent {

  @Input()
  public prcId: string;
  @Input()
  public prcLabel: string;
  @Input()
  public prcRetentionPeriodModel: number;
  @Input()
  public prcNumRequestsToPurge: number;
  @Input()
  public prcMinRetention: number;
  @Input()
  public prcMaxRetention: number;
  @Input()
  public prcTooltip: string;
  @Output()
  public purgeClicked: EventEmitter<void> = new EventEmitter<void>();
  @Output()
  public purgeModelChanged: EventEmitter<number> = new EventEmitter<number>();
  @ViewChild('confirmMessageBox', { static: true })
  public confirmMessageBox: LcMessageBoxComponent;
  public confirmMessageBoxConfig: MessageBoxConfiguration = {
    showYesNoButtons: true,
    showOkCancelButtons: false,
    showCloseButton: false
  };

  constructor(private loggerService: LoggerService,
              private abiUtilityService: AbiUtilityApiService) {
  }

  public onRetentionPeriodModelChanged(): void {
    this.purgeModelChanged.emit(this.prcRetentionPeriodModel);
  }

  public onPurgeRequestsButtonClicked(): void {
    this.confirmMessageBox.showDialog();
  }

  public purgeCandidateMessageIsVisible(): boolean {
    let isVisible = this.retentionPeriodIsValid();
    if (isVisible === true) {
      isVisible = this.numRequestsToPurgeIsValid();
    }
    return isVisible;
  }

  private retentionPeriodIsValid(): boolean {
    let isValid: boolean;
    isValid = !this.abiUtilityService.isNullOrUndefined(this.prcRetentionPeriodModel);
    if (isValid === true) {
      isValid = !(isNaN(Number(this.prcRetentionPeriodModel)));
    }
    if (isValid === true) {
      const period: number = Number(this.prcRetentionPeriodModel);
      const minPeriod: number = Number(this.prcMinRetention);
      const maxPeriod: number = Number(this.prcMaxRetention);
      isValid = ((period >= minPeriod) && (period <= maxPeriod));
    }
    return isValid;
  }

  private numRequestsToPurgeIsValid(): boolean {
    let isValid: boolean;
    isValid = !this.abiUtilityService.isNullOrUndefined(this.prcNumRequestsToPurge);
    if (isValid) {
      isValid = !(isNaN(Number(this.prcNumRequestsToPurge)));
    }
    if (isValid) {
      isValid = (Number(this.prcNumRequestsToPurge) > 0);
    }
    return isValid;
  }

  public confirmButtonClicked(value: string): void {
    if (value === 'Yes') {
      this.loggerService.info('purge control yes button clicked');
      this.purgeClicked.emit();
    }
  }

}
