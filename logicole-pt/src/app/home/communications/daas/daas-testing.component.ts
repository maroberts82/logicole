import {Component, OnDestroy, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {LoginService, NotificationService} from '@lc-services/*';
import {DaasExternalApiService} from './services/daas-external-api.service';
import {UtilService} from '../../../services/util.service';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-daas-testing',
  templateUrl: './daas-testing.component.html',
  styleUrls: []
})
export class DaasTestingComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();
/* 'Enter a HttpIncomingWrapper JSON and click the Submit button.'*/
  private initialResponseMessage: string = '';
  public httpIncomingWrapper: string = '';
  public translationResponse: string = 'Enter a HttpIncomingWrapper JSON and click the Submit button.';
  public isLoading: boolean;

  constructor(private logger: LoggerService,
              private utilService: UtilService,
              public loginService: LoginService,
              public notificationService: NotificationService,
              private daasExternalApiService: DaasExternalApiService) {
  }

  public ngOnInit() {
  }

  public ngOnDestroy(): void {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public submitData() {
    this.isLoading = true;
    this.daasExternalApiService.submitData(this.httpIncomingWrapper).pipe(takeUntil(this.destroy$), finalize(() => {
      this.isLoading = false;
      })).subscribe(resp => {
      this.translationResponse = JSON.stringify(resp, null, 4);
    });
  }

  public clearFields() {
    this.httpIncomingWrapper = '';
    this.translationResponse = this.initialResponseMessage;
  }

}
