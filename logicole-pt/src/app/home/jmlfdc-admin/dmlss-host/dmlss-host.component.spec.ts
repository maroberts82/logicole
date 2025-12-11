import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {DmlssHostComponent} from './dmlss-host.component';
import {LoggerService} from '@lc-logger-service';
import {DmlssHostApiService} from './services/dmlss-host-api.service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {DmlssHostApiServiceMock} from './services/dmlss-host-api.service.mock';
import {DmlssHostManagementService} from './services/dmlss-host-management.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PipesModule} from '../../../pipes/pipes.module';
import {CommunicationsDmlssApiService} from './services/communications-dmlss-api.service';
import {CommunicationsDmlssApiServiceMock} from './services/communications-dmlss.api.service.mock';
import {CommunicationsTransmitApiService} from '../../communications/services/communications-transmit-api.service';
import {CommunicationsTransmitApiServiceMock} from '../../communications/services/communications-transmit-api.service.mock';
import {UtilService} from '../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {NotificationService} from '../../../services/core';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {FormsModule} from '@angular/forms';

describe('DmlssHostComponent', () => {
  let component: DmlssHostComponent;
  let fixture: ComponentFixture<DmlssHostComponent>;
  let loggerService: LoggerService;


  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot()
      ],
      declarations: [DmlssHostComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        DmlssHostManagementService, LoggerService, UtilService, CurrencyPipe,
        {provide: DmlssHostApiService, useClass: DmlssHostApiServiceMock},
        {provide: CommunicationsDmlssApiService, useClass: CommunicationsDmlssApiServiceMock},
        {provide: CommunicationsTransmitApiService, useClass: CommunicationsTransmitApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DmlssHostComponent);
    component = fixture.componentInstance;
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
