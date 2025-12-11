import {Component, OnInit} from '@angular/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {CommunicationsAdminService} from '../../../services/communications-admin.service';
import {LoggerService} from '@lc-logger-service';
import {DatePipe} from '@angular/common';
import {ContentConstants} from '@lc-constants/*';
import {LoginService, NotificationService} from '@lc-services/*';
import {CommunicationsAdminApiService} from '../../../services/communications-admin-api.service';
import {finalize, takeUntil} from 'rxjs/operators';
import {Subject} from 'rxjs';

@Component({
  selector: 'lc-communication-response-transaction-detail',
  templateUrl: './communication-response-transaction-detail.component.html'
})
export class CommunicationResponseTransactionDetailComponent implements OnInit {

  public processDateString: string;
  public dismissErrorDateString: string;
  public formattedEdiAfterImage: string;
  public canDismissRecord: boolean = false;

  public destroy$: Subject<boolean> = new Subject<boolean>();

  constructor(
    private notificationService: NotificationService,
    public loginService: LoginService,
    private datePipe: DatePipe,
    private loggerService: LoggerService,
    public communicationsAdminService: CommunicationsAdminService,
    public communicationsAdminApiService: CommunicationsAdminApiService,
    private navigationService: StateNavigationService) {
  }

  public ngOnInit() {
    this.updateDataDisplayStrings();
    this.determineDismissStatus();
  }

  private updateDataDisplayStrings() {
    this.processDateString = this.datePipe.transform(this.communicationsAdminService.currentResponseDisplayRecord.processDate,
      ContentConstants.FORMAT_DATE_TIME);

    this.dismissErrorDateString = this.datePipe.transform(this.communicationsAdminService.currentResponseDisplayRecord.dismissErrorDate,
      ContentConstants.FORMAT_DATE_TIME);

    this.formattedEdiAfterImage =
      this.formatTranslationResult(this.communicationsAdminService.currentResponseDisplayRecord.afterImage);
  }

  public dataPagerChanged(data) {
    this.communicationsAdminService.currentResponseDisplayRecord = data;
    this.updateDataDisplayStrings();
    this.determineDismissStatus();
  }

  public goBack() {
    this.navigationService.back();
  }

  private determineDismissStatus() {
    this.canDismissRecord = (this.communicationsAdminService.currentResponseDisplayRecord.dismissibleErrorIndicator
      && !this.communicationsAdminService.currentResponseDisplayRecord.dismissErrorIndicator);
  }

  public dismissRecord() {
    this.communicationsAdminService.currentResponseDisplayRecord.dismissErrorIndicator = true;
    this.communicationsAdminService.currentResponseDisplayRecord.dismissErrorDate = new Date(Date.now());
    this.updateDataDisplayStrings();
    this.communicationsAdminService.currentResponseDisplayRecord.dismissErrorUserId =
      this.loginService.getCurrentUser().profile.lastName + ', ' + this.loginService.getCurrentUser().profile.firstName;
    this.determineDismissStatus();

    const id = this.communicationsAdminService.currentResponseDisplayRecord.id;

    this.communicationsAdminApiService.dismissResponseAuditRecord(this.communicationsAdminService.currentResponseDisplayRecord)
      .pipe(takeUntil(this.destroy$),
        finalize(() => {
          this.notificationService.successMsg('Response has been successfully dismissed');
        })
      ).subscribe(
      (responseDisplayRecord) => {
        this.communicationsAdminService.currentResponseDisplayRecord = responseDisplayRecord;
        this.communicationsAdminService.currentResponseDisplayRecord.id = id;
      }
    );
  }

  public formatTranslationResult(translationResult: string) {
    const endOfLine = '\n';
    let result = translationResult;
    if (translationResult && translationResult.length > 105 && translationResult.startsWith('ISA')) {
      const segTerm = translationResult.substr(105, 1);
      const re = new RegExp(segTerm, 'g');
      result = translationResult.trim().replace(re, (segTerm + endOfLine));
    }
    return result;
  }

}
