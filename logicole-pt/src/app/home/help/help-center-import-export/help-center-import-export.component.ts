import {Component, OnDestroy, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {HelpCenterImportExportService} from './help-center-import-export.service';
import {Subject} from 'rxjs';
import {takeUntil} from 'rxjs/operators';
import {environment} from '../../../../environments/environment';
import {HelpCenterExportSummary} from '../models/help-center-export-summary.model';
import {NotificationService} from '@lc-services/*';
import {HelpCenterService} from '../help-center/help-center.service';

@Component({
  selector: 'lc-help-center-import-export',
  templateUrl: './help-center-import-export.component.html'
})
export class HelpCenterImportExportComponent implements OnInit, OnDestroy {
  public exportSummary: HelpCenterExportSummary;
  public importOptions: HelpCenterExportSummary[];
  public importSummary: HelpCenterExportSummary;
  public importedSummary: HelpCenterExportSummary;
  public importSummaryStr: string;
  public importedSummaryStr: string;
  public setValues: boolean[];
  public importInprogress: boolean = false;
  public importOptionSummaryCollapsed: boolean = true;
  public importedSummaryCollapsed: boolean = true;
  public importStartTime: number;
  public IMPORT_TIME_LIMIT_MIN = 5;

  private destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(private logger: LoggerService,
              private helpCenterService: HelpCenterService,
              private notificationService: NotificationService,
              public helpCenterImportExportService: HelpCenterImportExportService) {

    // Make sure helpCenter service data is in sync with the current user profile.
    // Need this check here because helpCenterService does not detect when a user changes profile.
    this.helpCenterService.checkCurrentUser();
  }


  private static getSummaryText(summary: HelpCenterExportSummary, isImport: boolean): string {
    let summaryTxt = HelpCenterImportExportComponent.getBriefSummaryText(summary, isImport);

    summaryTxt += '\nSummary: \n';
    if (summary.summaryCounts) {
      for (let i = 0; i < summary.summaryCounts.length; i++) {
        summaryTxt += summary.summaryCounts[i] + '\n';
      }
    }

    const helpAssetList = (isImport) ? summary.importedHelpAsset : summary.exportedHelpAsset;
    const helpAssetFormatList = (isImport) ? summary.importedHelpAssetFormat : summary.exportedHelpAssetFormat;
    const fileList = (isImport) ? summary.importedFiles : summary.exportedFiles;
    const discrepancyList = (isImport) ? summary.importDiscrepancies : summary.exportDiscrepancies;

    summaryTxt += HelpCenterImportExportComponent.summarizeList(helpAssetList, 'HelpAsset records');
    summaryTxt += HelpCenterImportExportComponent.summarizeList(helpAssetFormatList, 'HelpAssetFormat records');
    summaryTxt += HelpCenterImportExportComponent.summarizeList(fileList, 'files');
    summaryTxt += HelpCenterImportExportComponent.summarizeList(discrepancyList, 'discrepancies');

    return summaryTxt;
  }

  private static getBriefSummaryText(summary: HelpCenterExportSummary, isImport: boolean): string {
    let summaryTxt = '\n';

    if (isImport && summary.importInProgress) {
      summaryTxt += 'IMPORT STILL IN-PROGRESS\n\n';
    }
    if (isImport) {
      summaryTxt += 'Imported Date/Time: ' + summary.importDateTimeStr + '\n';
    }
    summaryTxt += 'Exported Date/Time: ' + summary.exportDateTimeStr + '\n';
    summaryTxt += 'Exported from: ' + summary.sourceEnv + '\n';
    summaryTxt += 'Release: ' + summary.release + '\n';
    summaryTxt += 'Description: ' + summary.description + '\n';

    return summaryTxt;
  }

  private static summarizeList(list: string[], tag): string {
    if (!list) {
      return;
    }
    let summary = list.length + ' ' + tag + '\n';

    for (let i = 0; i < list.length; i++) {
      summary += '     ' + list[i] + '\n';
    }
    return summary;
  }

  public ngOnInit() {
    this.exportSummary = new HelpCenterExportSummary();
    this.exportSummary.release = environment.version;
    this.onRefresh();
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public onRefresh() {
    this.helpCenterImportExportService.getImportManifestOptions().pipe(takeUntil(this.destroy$)).subscribe((list) => {
      this.importOptions = [];
      this.setValues = [];
      for (let i = 0; i < list.length; i++) {
        this.importOptions.push(new HelpCenterExportSummary(list[i]));
        this.setValues.push(false);
      }
    });
    this.refreshImportedSummary();
  }

  private refreshImportedSummary() {
    this.helpCenterImportExportService.getImportedSummary().pipe(takeUntil(this.destroy$)).subscribe((summary) => {
      if (summary) {
        this.importedSummary = summary;
        this.importedSummaryStr = HelpCenterImportExportComponent.getSummaryText(this.importedSummary, true);
        if (this.importedSummary.importInProgress) {
          this.logger.info('Help Center import in-progress, elapsed time: ' + (Date.now() - this.importStartTime) / 1000 + ' seconds');
          if ((Date.now() - this.importStartTime) < this.IMPORT_TIME_LIMIT_MIN * 60000) {
            setTimeout(() => {
              this.refreshImportedSummary();
            }, 2000);
          } else {
            this.importStartTime = -1;
            this.importInprogress = false;
            this.logger.warn('Help Center content import operation exceeded time limit.');
            this.notificationService.warningMsg('Help Center content import operation exceeded time limit.');
          }
        } else if (this.importInprogress) {
          this.importStartTime = -1;
          this.importInprogress = false;
          this.logger.info('Help Center content import operation completed.');
          this.notificationService.successMsg('Help Center content import operation completed.');
        }
      }
    });
  }

  public onExportHelpCenterContent() {
    this.helpCenterImportExportService.exportHelpCenterContent(this.exportSummary).pipe(takeUntil(this.destroy$)).subscribe((summary) => {
      this.logger.info('Started help center content export: ' +  HelpCenterImportExportComponent.getBriefSummaryText(summary, false));
    });
  }

  public onImportHelpCenterContent() {
    this.importStartTime = Date.now();
    this.importInprogress = true;
    this.helpCenterImportExportService.importHelpCenterContent(this.importSummary).pipe(takeUntil(this.destroy$)).subscribe((summary) => {
      this.logger.info('Started help center content import: ' +  HelpCenterImportExportComponent.getBriefSummaryText(summary, true));
      setTimeout(() => {
        this.refreshImportedSummary();
      }, 2000);
    });
  }

  public onDeleteExportedPackage() {
    this.helpCenterImportExportService.deleteExportedPackage(this.importSummary).pipe(takeUntil(this.destroy$)).subscribe((summary) => {
      this.logger.info('Call to delete exported package received ' + JSON.stringify(summary, null, 4));
      this.importSummary = null;
      this.importSummaryStr = null;
      this.onRefresh();
    });
  }

  public onValueChange(index: number, val: HelpCenterExportSummary) {
    if (val) {
      for (let i = 0; i < this.setValues.length; i++) {
        if (i !== index) {
          this.setValues[i] = false;
        }
      }
      this.importSummary = this.importOptions[index];
      this.importSummaryStr = HelpCenterImportExportComponent.getSummaryText(this.importSummary, false);
    } else {
      this.importSummary = null;
    }
  }



}
