import {Component, OnDestroy, OnInit, ViewChild} from '@angular/core';
import {BusinessIntelligenceService} from '../../../services/business-intelligence.service';
import {BusinessIntelligenceApiService} from '../../../services/business-intelligence-api.service';
import {NotificationService} from '../../../services/core';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {ButtonTypeEnum, LcMessageBox2Component} from '@lc-common-components';
import {MessageBoxConfiguration} from '@lc-app-models';
import {ElementConstants} from '../../../constants';

@Component({
  selector: 'lc-bi',
  templateUrl: './bi.component.html'
})

export class BiComponent implements OnInit, OnDestroy {

  @ViewChild('bcsMessageBox', {static: true})
  public bcsMessageBox: LcMessageBox2Component;
  public bcsMessageConfig: MessageBoxConfiguration = {
    showButtons: 'showYesNoButtons',
  };

  public reportingAnalyticsElement: string = ElementConstants.BUSINESS_INTELLIGENCE_REPORTING_ANALYTICS;
  public bcsElement: string = ElementConstants.BUSINESS_INTELLIGENCE_BCS;

  private bcsSsoUrl: string;
  private bcsLandingUrl: string;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private businessIntelligenceApiService: BusinessIntelligenceApiService,
              private businessIntelligenceService: BusinessIntelligenceService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
    this.businessIntelligenceApiService.getBcsSsoUrl()
      .pipe(takeUntil(this.destroy$))
      .subscribe(bcsSsoUrl => {
        this.bcsSsoUrl = bcsSsoUrl;
      });

    this.businessIntelligenceApiService.getBcsLandingUrl()
      .pipe(takeUntil(this.destroy$))
      .subscribe(bcsLandingUrl => {
        this.bcsLandingUrl = bcsLandingUrl;
      });
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public launchJmar(): void {
    this.businessIntelligenceService.openBusinessIntelligenceTab();
  }

  public launchBcsWithSSO(): void {
    if (!this.hasBcsWindow()) {
      this.businessIntelligenceService.bcsWindow = window.open('', '_blank');

      this.businessIntelligenceApiService.getBcsToken(this.businessIntelligenceService.bcsToken)
        .pipe(takeUntil(this.destroy$))
        .subscribe(bcsToken => {
          if (bcsToken) {
            this.businessIntelligenceService.bcsToken = encodeURIComponent(bcsToken);
            this.businessIntelligenceService.bcsWindow.location.href = this.bcsSsoUrl + this.businessIntelligenceService.bcsToken;
          } else {
            this.businessIntelligenceService.bcsWindow.close();
            this.bcsMessageBox.showDialog();
          }
        }, () => {
          this.businessIntelligenceService.bcsWindow.close();
          this.bcsMessageBox.showDialog();
        });
    } else {
      this.businessIntelligenceService.bcsWindow.focus();
    }
  }

  public launchBcsWithoutSSO(buttonType: ButtonTypeEnum): void {
    if (ButtonTypeEnum.Yes === buttonType) {
      this.businessIntelligenceService.bcsWindow = window.open(this.bcsLandingUrl, '_blank');
    }
  }

  private hasBcsWindow(): boolean {
    return !(this.businessIntelligenceService.bcsWindow == null || this.businessIntelligenceService.bcsWindow.closed);
  }
}
