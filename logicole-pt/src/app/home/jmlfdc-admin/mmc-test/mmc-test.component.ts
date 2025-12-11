import {Component, OnDestroy, OnInit} from '@angular/core';
import {LoggerService} from '@lc-logger-service';
import {NotificationService} from '@lc-services/*';
import {MmcApiService} from './mmc-api.service';
import {Subject} from 'rxjs';
import {finalize, takeUntil} from 'rxjs/operators';

@Component({
  selector: 'lc-mmc-test',
  templateUrl: './mmc-test.component.html',
})
export class MmcTestComponent implements OnInit, OnDestroy {

  private destroy$: Subject<boolean> = new Subject<boolean>();

  public contentType = 'application/json';
  public resStatus = '';
  public resBody: Array<any>;

  public customerId: string = 'WK4FV1';
  public manufacruterName: string = '';
  public manufacturerCatalogNumber: string = '';
  public itemNumber: string = '';
  public ndc: string = '';
  public itemDescription: string = '';
  public pvon: string = '';
  public ecatItemId: number = 0;

  public isLoading: boolean;

  constructor(private logger: LoggerService,
              private mmcApiService: MmcApiService,
              private notificationService: NotificationService) {
  }

  public ngOnInit() {
  }

  public ngOnDestroy() {
    this.destroy$.next(true);
    this.destroy$.complete();
  }

  public getData() {

    if (!this.customerId) {
      this.notificationService.errorMsg('customerId is required.');
      return;
    }

    this.isLoading = true;
    this.mmcApiService.getMmcItems(
      this.customerId,
      this.manufacruterName,
      this.manufacturerCatalogNumber,
      this.itemNumber,
      this.ndc,
      this.itemDescription,
      this.pvon,
      this.ecatItemId
    ).pipe(
      takeUntil(this.destroy$),
      finalize(() => {
        this.isLoading = false; }
        )
    ).subscribe(
      result => {
        this.resStatus = '200';
        this.resBody = result;
      }, error => {
        this.resStatus = error.status;
        this.resBody = error;
      }
    );
  }

}
