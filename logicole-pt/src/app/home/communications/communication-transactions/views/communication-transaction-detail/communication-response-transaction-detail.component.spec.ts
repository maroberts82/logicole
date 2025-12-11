import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {CommunicationResponseTransactionDetailComponent} from './communication-response-transaction-detail.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {CommunicationsAdminService} from '../../../services/communications-admin.service';
import {LoggerService} from '@lc-logger-service';
import {ResponseDisplayRecord} from '../../../models/response-display-record.model';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {DatePipe} from '@angular/common';
import {LoginService, NotificationService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {CommunicationsAdminApiService} from '../../../services/communications-admin-api.service';
import {CommunicationsAdminApiServiceMock} from '../../../services/communications-admin-api.service.mock';
import {ToastrModule} from 'ngx-toastr';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {LoaderService} from '../../../../../services/loader.service';

describe('CommunicationResponseTransactionDetailComponent', () => {
  let component: CommunicationResponseTransactionDetailComponent;
  let fixture: ComponentFixture<CommunicationResponseTransactionDetailComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        ToastrModule.forRoot(),
        PipesModule.forRoot(),
      ],
      declarations: [ CommunicationResponseTransactionDetailComponent ],
      providers: [
        LoggerService, DatePipe,
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        NotificationService,
        CommunicationsAdminService,
        {provide: CommunicationsAdminApiService, useClass: CommunicationsAdminApiServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(CommunicationResponseTransactionDetailComponent);
    component = fixture.componentInstance;
    component.communicationsAdminService = new CommunicationsAdminService(new CommunicationsAdminApiService(loggerService,
      null, null,
      new NotificationService(loggerService, null),
      new LoaderService(), null));
    component.communicationsAdminService.currentResponseDisplayRecordMap = new Map<number, ResponseDisplayRecord>();
    component.communicationsAdminService.currentResponseDisplayRecord = new ResponseDisplayRecord();
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });

});
