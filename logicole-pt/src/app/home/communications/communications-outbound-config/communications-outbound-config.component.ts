import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {CommunicationsOutboundService} from './services/communications-outbound.service';
import {OutboundConfigInfo} from './models/outbound-config-info';
import {TransmitProperty} from '../comms-common-models/transmit-property.model';
import {CommunicationsTransmitApiService} from '../services/communications-transmit-api.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject, Subscription} from 'rxjs';
import {NgForm} from '@angular/forms';
import {UtilService} from '../../../services/util.service';
import {ElementConstants} from '../../../constants';

@Component({
  selector: 'communications-outbound-config',
  templateUrl: './communications-outbound-config.component.html',
})
export class CommunicationsOutboundConfigComponent implements OnInit, OnDestroy {
  public outboundConfigInfo: OutboundConfigInfo;
  public outboundConfigInfoCopy: OutboundConfigInfo;
  private transmitProperty: TransmitProperty;
  public isDataLoading: boolean = false;
  public transmitPropertySubscription$: Subscription;
  public destroy$: Subject<boolean> = new Subject<boolean>();
  public readonly GENERAL_SETTINGS_TAB = 'generalSettings';
  public activeTab = this.GENERAL_SETTINGS_TAB;
  public editConfiguration: boolean = false;
  public outboundConfigViewElement: string = ElementConstants.COMMUNICATIONS_OUTBOUND_TRANSMISSION_CONFIG_VIEW;

  @ViewChild('configForm') public configForm: NgForm;

  constructor(
    private configService: CommunicationsOutboundService,
    private communicationsTransmitApiService: CommunicationsTransmitApiService,
    private logger: LoggerService,
    private notificationService: NotificationService,
    private utilService: UtilService) {
  }

  public ngOnInit() {
    this.outboundConfigInfo = CommunicationsOutboundService.getOutboundConfigInfo();
    this.isDataLoading = true;
    this.transmitPropertySubscription$ = this.communicationsTransmitApiService.getTransmitPropertyRecord()
      .pipe(takeUntil(this.destroy$),
        finalize(() => {
          if (!(this.transmitProperty === null || this.transmitProperty === undefined)) {
            this.outboundConfigInfo.currentSettings.httpRetries = this.transmitProperty.httpRetries;
            this.outboundConfigInfo.currentSettings.maximoUrl = this.transmitProperty.maximoUrl;
            this.outboundConfigInfo.currentSettings.maximoEnabled = this.transmitProperty.maximoEnabled;
            this.outboundConfigInfo.currentSettings.connectionTimeoutSeconds = this.transmitProperty.connectionTimeoutSeconds;
            this.outboundConfigInfo.currentSettings.callMaximumTimeoutSeconds = this.transmitProperty.callMaximumTimeoutSeconds;
            this.outboundConfigInfo.currentSettings.readTimeoutSeconds = this.transmitProperty.readTimeoutSeconds;
            this.outboundConfigInfo.currentSettings.writeTimeoutSeconds = this.transmitProperty.writeTimeoutSeconds;
            this.outboundConfigInfo.currentSettings.cachedDmlssAuthTokenExpirationOffset = this.transmitProperty.cachedDmlssAuthTokenExpirationOffset;
            this.outboundConfigInfo.currentSettings.externalCommsInd = this.transmitProperty.externalCommsInd;
            this.outboundConfigInfo.currentSettings.useCachedAuthTokens = this.transmitProperty.useCachedAuthTokens;
            this.outboundConfigInfo.currentSettings.daasProperties.interfaceEnabled = this.transmitProperty.daasProperties.interfaceEnabled;
            this.outboundConfigInfo.currentSettings.daasProperties.primaryIp = this.transmitProperty.daasProperties.primaryIp;
            this.outboundConfigInfo.currentSettings.daasProperties.secondaryIp = this.transmitProperty.daasProperties.secondaryIp;
            this.outboundConfigInfo.currentSettings.daasProperties.urlPattern = this.transmitProperty.daasProperties.urlPattern;
            this.outboundConfigInfo.currentSettings.daasProperties.x12TestIndicator = this.transmitProperty.daasProperties.x12TestIndicator;
            this.outboundConfigInfo.currentSettings.ssoSapTewlsHttpRetries = this.transmitProperty.ssoSapTewlsHttpRetries;
            this.outboundConfigInfo.currentSettings.ssoSapTewlsUrl = this.transmitProperty.ssoSapTewlsUrl;
            this.isDataLoading = false;
          }
        })).subscribe(
        (transmitProperty) => {
          this.transmitProperty = transmitProperty;
        }
      );
  }

  public ngOnDestroy() {
    this.transmitPropertySubscription$.unsubscribe();
    this.destroy$.next(true);
    this.destroy$.complete();
  }


  public goToEditEndpoint(): void {
    this.editConfiguration = true;
    this.outboundConfigInfoCopy = this.utilService.deepCopy(this.outboundConfigInfo);
  }

  public cancelEdit(): void {
    this.editConfiguration = false;
    this.outboundConfigInfo = this.outboundConfigInfoCopy;
  }

  public saveConfigurationChanges(): void {
    if (this.isConfigValid()) {
      this.transmitProperty.httpRetries = this.outboundConfigInfo.currentSettings.httpRetries;
      this.transmitProperty.maximoUrl = this.outboundConfigInfo.currentSettings.maximoUrl;
      this.transmitProperty.maximoEnabled = this.outboundConfigInfo.currentSettings.maximoEnabled;
      this.transmitProperty.connectionTimeoutSeconds = this.outboundConfigInfo.currentSettings.connectionTimeoutSeconds;
      this.transmitProperty.callMaximumTimeoutSeconds = this.outboundConfigInfo.currentSettings.callMaximumTimeoutSeconds;
      this.transmitProperty.readTimeoutSeconds = this.outboundConfigInfo.currentSettings.readTimeoutSeconds;
      this.transmitProperty.writeTimeoutSeconds = this.outboundConfigInfo.currentSettings.writeTimeoutSeconds;
      this.transmitProperty.cachedDmlssAuthTokenExpirationOffset = this.outboundConfigInfo.currentSettings.cachedDmlssAuthTokenExpirationOffset;
      this.transmitProperty.externalCommsInd = this.outboundConfigInfo.currentSettings.externalCommsInd;
      this.transmitProperty.useCachedAuthTokens = this.outboundConfigInfo.currentSettings.useCachedAuthTokens;
      this.transmitProperty.daasProperties.interfaceEnabled = this.outboundConfigInfo.currentSettings.daasProperties.interfaceEnabled;
      this.transmitProperty.daasProperties.primaryIp = this.outboundConfigInfo.currentSettings.daasProperties.primaryIp;
      this.transmitProperty.daasProperties.secondaryIp = this.outboundConfigInfo.currentSettings.daasProperties.secondaryIp;
      this.transmitProperty.daasProperties.urlPattern = this.outboundConfigInfo.currentSettings.daasProperties.urlPattern;
      this.transmitProperty.daasProperties.x12TestIndicator = this.outboundConfigInfo.currentSettings.daasProperties.x12TestIndicator;
      this.transmitProperty.ssoSapTewlsHttpRetries = this.outboundConfigInfo.currentSettings.ssoSapTewlsHttpRetries;
      this.transmitProperty.ssoSapTewlsUrl = this.outboundConfigInfo.currentSettings.ssoSapTewlsUrl;

      this.communicationsTransmitApiService.saveTransmitPropertyRecord(this.transmitProperty)
        .pipe(takeUntil(this.destroy$),
          finalize(() => {
            this.notificationService.successMsg('Outbound Transmit Configuration updated successfully');
            this.editConfiguration = false;
          })
        ).subscribe(
        (transmitProperty) => {
          this.transmitProperty = transmitProperty;
        }
      );
    }
  }

  public isConfigValid(): boolean {
    let isValid = true;

    if (this.configForm.invalid) {
      this.notificationService.errorMsgWithHtml(this.utilService.getFormValidationError(this.configForm));
      isValid = false;
    }

    return isValid;
  }

}
