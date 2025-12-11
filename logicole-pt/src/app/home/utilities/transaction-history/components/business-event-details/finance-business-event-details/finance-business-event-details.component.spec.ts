import {ComponentFixture, TestBed} from '@angular/core/testing';

import {FinanceBusinessEventDetailsComponent} from './finance-business-event-details.component';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {UtilService} from '../../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {FinanceBusinessEvent} from '../../../models/finance-models/finance-business-event.model';
import {NotificationService} from '@lc-services/*';
import {TransactionHistoryService} from '../../../services/transaction-history.service';
import {TransactionHistoryServiceMock} from '../../../services/transaction-history.service.mock';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {CommonComponentsModule, LcButtonComponent, LcDataWrapperComponent} from '@lc-common-components';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {ToastrModule} from 'ngx-toastr';
import {NgxBootstrapModule} from '../../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {HttpTestModule} from '@lc-test-modules';

describe('FinanceBusinessEventDetailsComponent', () => {
  let component: FinanceBusinessEventDetailsComponent;
  let fixture: ComponentFixture<FinanceBusinessEventDetailsComponent>;
  let loggerService: LoggerService;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      declarations: [
        FinanceBusinessEventDetailsComponent,
        LcDataWrapperComponent,
        LcButtonComponent
      ],
      imports: [
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        ToastrModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule,
        HttpTestModule.forRoot()
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        CurrencyPipe,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: TransactionHistoryService, useClass: TransactionHistoryServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  });

  beforeEach(() => {
    fixture = TestBed.createComponent(FinanceBusinessEventDetailsComponent);
    component = fixture.componentInstance;
    component.financeBusinessEvent = new FinanceBusinessEvent();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
