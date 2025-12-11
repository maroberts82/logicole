import {Component, OnDestroy, OnInit} from '@angular/core';
import {takeUntil} from 'rxjs/operators';
import {HelpCenterService} from '../help-center/help-center.service';
import {Subject} from 'rxjs';
import {LoggerService} from '@lc-logger-service';
import {HelpBuilderService} from '../help-builder/help-builder.service';
import {UploadJobMonitorService} from '../help-builder/upload-job-monitor.service';

@Component({
  selector: 'lc-help-center-package-upload',
  templateUrl: './help-center-package-upload.component.html'
})
export class HelpCenterPackageUploadComponent implements OnInit, OnDestroy {

  public pkgTicket: string = '';
  public mapTicket: string = '';
  public appArea: string = '';
  public appAreas: Array<string> = [];
  public historyStr: string = '';
  public pkgUploadInprogress: boolean;
  public mapUploadInprogress: boolean;
  public progressStr: string = '';
  public maxFileSize: number;
  public pkgUploadURL: string = '';
  public mapUploadURL: string = '';
  public jobKey: string;

  public clearContentCollapsed: boolean = true;
  public uploadContentCollapsed: boolean = true;
  public uploadContextMapsCollapsed: boolean = true;
  public uploadHistoryCollapsed: boolean = true;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private uploadJobMonitorService: UploadJobMonitorService,
              private helpBuilderService: HelpBuilderService,
              private helpCenterService: HelpCenterService) { }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public ngOnInit(): void {
    this.maxFileSize = 10000000000;
    this.createNextJobKey();
    this.uploadJobMonitorService.getHistory();
    this.appAreas = this.helpBuilderService.getAppAreas();

    this.uploadJobMonitorService.pkgProgress$.pipe(takeUntil(this.destroy$)).subscribe((data) => {
      this.historyStr = data;
    });
    this.uploadJobMonitorService.pkgComplete$.pipe(takeUntil(this.destroy$)).subscribe((data) => {
      this.historyStr = data;
    });
  }

  public onKeyUp($event) {
    this.formatUploadURL();
  }

  public onAppAreaChange($event) {
    this.formatUploadURL();
  }

  private formatUploadURL() {
    if (this.pkgTicket.length > 6) {
      this.pkgUploadURL = 'help/uploadContentPackage?ticket=' + this.pkgTicket + '&appArea=' + this.appArea + '&uploadKey=' + this.jobKey;
    } else {
      this.pkgUploadURL = 'help/uploadContentPackage?appArea=' + this.appArea + '&uploadKey=' + this.jobKey;
    }
    if (this.mapTicket.length > 6) {
      this.mapUploadURL = 'help/uploadContextMaps?ticket=' + this.mapTicket + '&uploadKey=' + this.jobKey;
    } else {
      this.mapUploadURL = 'help/uploadContextMaps?uploadKey=' + this.jobKey;
    }
  }

  public onRefreshClicked() {
    this.uploadJobMonitorService.getHistory();
  }

  public onPkgUploadComplete(event) {
    this.uploadJobMonitorService.processStarted(this.jobKey);
    this.createNextJobKey();
  }

  public onMapUploadComplete(event) {
    this.uploadJobMonitorService.processStarted(this.jobKey);
    this.createNextJobKey();
  }

  public onClearHelpCenterContentClick() {
    this.helpCenterService.clearHelpCenterContent(this.jobKey).pipe(takeUntil(this.destroy$)).subscribe((result) => {
      this.logger.info('Clear help center content: ' +  result);
      this.uploadJobMonitorService.processStarted(this.jobKey);
      this.createNextJobKey();
    });
  }

  public onClearUploadHistoryClick() {
    this.helpCenterService.clearUploadHistory(this.jobKey).pipe(takeUntil(this.destroy$)).subscribe((result) => {
      this.logger.info('Clear help upload history: ' +  result);
      this.uploadJobMonitorService.getHistory();
      this.createNextJobKey();
    });
  }

  private createNextJobKey() {
    this.jobKey = (new Date()).getTime() + '';
    this.formatUploadURL();
  }

}
