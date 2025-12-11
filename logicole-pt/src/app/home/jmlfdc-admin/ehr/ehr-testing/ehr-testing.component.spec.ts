import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {EhrTestingComponent} from './ehr-testing.component';
import {EhrExternalApiServiceMock} from '../services/ehr-external-api.service.mock';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {EhrExternalApiService} from '../services/ehr-external-api.service';
import {a11yTests, prettyPrintA11Y} from '../../../../accessibility';
import {FormsModule} from '@angular/forms';
import {UtilService} from '../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {LoginService, NotificationService} from '../../../../services/core';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';


describe('EhrTestingComponent', () => {
  let component: EhrTestingComponent;
  let fixture: ComponentFixture<EhrTestingComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [EhrTestingComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        LoggerService, UtilService, CurrencyPipe,
        {provide: EhrExternalApiService, useClass: EhrExternalApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
      ]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EhrTestingComponent);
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

