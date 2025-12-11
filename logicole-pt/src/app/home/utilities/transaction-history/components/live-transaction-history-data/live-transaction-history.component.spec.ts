import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {runA11yTests} from '../../../../../spec-helper/a11y-tests.spec';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {CommonComponentsModule} from '@lc-common-components';
import {PipesModule} from '../../../../../pipes/pipes.module';

import {TransactionHistoryApiService} from '../../services/transaction-history-api.service';
import {TransactionHistoryApiServiceMock} from '../../services/transaction-history-api.service.mock';
import {LoggerService} from '@lc-logger-service';
import {NotificationService, StateNavigationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

import {LiveTransactionHistoryComponent} from './live-transaction-history.component';
import {SearchUtilityService} from '../../../../../services/search-utility.service';
import {SidePanelService} from '../../../../../services/side-panel.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';

describe('LiveTransactionHistoryComponent', () => {
  let component: LiveTransactionHistoryComponent;
  let fixture: ComponentFixture<LiveTransactionHistoryComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [
        LiveTransactionHistoryComponent,
      ],
      imports: [
        FormsModule,
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        BrowserAnimationsModule
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: TransactionHistoryApiService, useClass: TransactionHistoryApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        SearchUtilityService,
        SidePanelService

      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LiveTransactionHistoryComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
