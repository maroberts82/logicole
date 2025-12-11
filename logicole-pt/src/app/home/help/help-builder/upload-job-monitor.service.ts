import {Injectable, OnDestroy} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {PackageUploadSummary} from '../models/package-upload-summary.model';
import {flatMap, take} from 'rxjs/operators';
import {PackageUploadHistory} from '../models/package-upload-history.model';
import {HelpUtil} from '../models/help-util';
import {HelpCenterService} from '../help-center/help-center.service';
import {Observable, of, Subject} from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class UploadJobMonitorService implements OnDestroy {
  private static nextInstance: number = 0;
  private instance: number;

  private checkTimeLimitMS: number = 5 * 60 * 1000; // 5 minutes

  public elapsedTime: number;
  public isRunnning: boolean;

  private inprogressJobIds: string[] = [];
  // TODO Eliminate the need for this
  private checksStartTime: number;

  private pkgProgressSource: Subject<string> = new Subject<string>();
  public pkgProgress$ = this.pkgProgressSource.asObservable();

  private pkgCompleteSource: Subject<PackageUploadSummary> = new Subject<PackageUploadSummary>();
  public pkgComplete$ = this.pkgProgressSource.asObservable();

  constructor(private logger: LoggerService,
              private helpCenterService: HelpCenterService) {

    this.instance = UploadJobMonitorService.nextInstance++;
    this.isRunnning = true;

    this.checkProgress();
  }

  public ngOnDestroy() {
    if (this.isRunnning) {
      this.inprogressJobIds = [];
      this.isRunnning = false;
      this.checksStartTime = 0;
    }
  }

  public getHistory() {
    this.helpCenterService.getPackageUploadHistory().pipe(take(1)).subscribe((history) => {
      this.pkgProgressSource.next(this.summarizeHistory(history))
    });
  }

  public processStarted(uploadKey: string) {
    this.startChecks(uploadKey);
  }

  private startChecks(jobId: string) {
    if (jobId) {
      if (!HelpUtil.arrContainsString(this.inprogressJobIds, jobId)) {
        this.inprogressJobIds.push(jobId);
        this.isRunnning = true;
        this.checksStartTime = (new Date()).getTime();
        setTimeout(() => { this.checkProgress(); }, 1000);
      } else {
        this.logger.warn('Already monitoring status of job ' + jobId);
      }
    }
  }

  private stopChecksForJob(jobId: string) {
    let found: boolean = false;
    for (let i = 0; i < this.inprogressJobIds.length; i++) {
      if (this.inprogressJobIds[i] === jobId) {
        this.inprogressJobIds.splice(i, 1);
        found = true;
        this.logger.warn('Job monitor for ' + jobId + ' has been stopped.');
      }
    }
    if (this.inprogressJobIds.length === 0) {
      this.isRunnning = false;
      this.checksStartTime = 0;
    }
  }

  private checkProgress() {
    this.getJobSummaries(this.inprogressJobIds).pipe(take(1)).subscribe((jobSummaries) => {

      for (const jobSummary of jobSummaries) {
        // TODO try to get a valid value for this.checksStartTime from pkgSummary.
        // TODO Need to use the start time for this job
        this.elapsedTime = (new Date()).getTime() - this.checksStartTime;

        if (jobSummary.status === 'Complete') {
          this.logger.info('Upload job ' + jobSummary.uploadKey + ' is complete.');
          this.stopChecksForJob(jobSummary.uploadKey);
        } else if (this.elapsedTime > this.checkTimeLimitMS) {
          this.logger.warn('File upload status check wait time exceeded. Stopping checks for ' + jobSummary.uploadKey);
          this.stopChecksForJob(jobSummary.uploadKey);
        }
      }
      if (this.inprogressJobIds.length > 0) {
        setTimeout(() => { this.checkProgress(); }, 1000);
      }
    });

  }

  //TODO split this into separate calls: getHistory, and getInprogressJobSummaries() -> accepts and returns an array of job ids
  private getJobSummaries(jobIds: string[]): Observable<PackageUploadSummary[]> {
    return this.helpCenterService.getPackageUploadHistory().pipe(
      flatMap((history) => {

        this.pkgProgressSource.next(this.summarizeHistory(history))

        let tgtJobSummaries: PackageUploadSummary[] = [];
        for (const pkgSummary of history.summaryList) {
          if (HelpUtil.arrContainsString(jobIds, pkgSummary.uploadKey)) {
            tgtJobSummaries.push(pkgSummary);
          }
        }
        return of(tgtJobSummaries);
      }),
      take(1));
  }

  private summarizeHistory(history: PackageUploadHistory): string {
    let historySummary = '';
    for (const pkgSummary of history.summaryList) {
      historySummary = '\n' + this.getPackageUploadSummary(pkgSummary) + historySummary;
    }
    return historySummary;
  }

  private getPackageUploadSummary(summary: PackageUploadSummary): string {
    // TODO Add startTime to each package
    let elapsedTime: number;
    if (summary.status === 'In-Progress') {
      elapsedTime = (new Date()).getTime() - this.checksStartTime;
      this.startChecks(summary.uploadKey);
    }

    let s = '\t' + summary.dateTimeStr + ': ' + ((summary.uploadType === 'Clear') ? 'Clear Help Content' : summary.filename) + ' - ' + summary.status;
    s += (summary.comment) ? ', ' + summary.comment : ''
    s += (elapsedTime) ? ' (' + HelpUtil.formatElapsedTime(elapsedTime) + ')' : '';
    s += '\n';

    if (summary.status !== 'In-Progress') {
      s += '\t\t';
      if (summary.uploadType === 'Clear') {
      }
      else if (summary.contextMaps && (summary.contextMaps.length > 0)) {
        s += summary.contextMaps.length + ' help context maps, ' + summary.exceptions.length + ' exceptions\n';
      } else if (summary.helpContentHash) {
        const recCount = this.getRecordCount(summary.helpContentHash);
        s += recCount + ' help content records, ' + summary.files.length + ' files, ' + summary.exceptions.length + ' exceptions\n';
      }
    }

    return s;
  }

  private getRecordCount(hash): number {
    let recCount = 0;
    for (const key in hash) {
      if (hash.hasOwnProperty(key)) {
        recCount++;
      }
    }
    return recCount;
  }

}
