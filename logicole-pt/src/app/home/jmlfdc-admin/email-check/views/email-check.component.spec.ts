import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {EmailCheckService} from '../../email-check/services/email-check.service';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {EmailCheckComponent} from './email-check.component';
import {EmailCheckApiService} from '../services/email-check-api.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, LoginService, NotificationService} from '@lc-services/*';
import {ToastrModule} from 'ngx-toastr';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {EmailCheckApiServiceMock} from '../services/email-check-api.service.mock';
import {EmailCheckServiceMock} from '../services/email-check.service.mock';
import {FormsModule} from '@angular/forms';

describe('EmailCheckComponent', () => {
  let component: EmailCheckComponent;
  let fixture: ComponentFixture<EmailCheckComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({

      imports: [
        FormsModule,
        ToastrModule.forRoot()
      ],
      declarations: [
        EmailCheckComponent],

      providers: [
        {provide: EmailCheckService, useClass: EmailCheckServiceMock},
        {provide: EmailCheckApiService, useClass: EmailCheckApiServiceMock},
        NotificationService,
        {provide: LoginService, useClass: LoginServiceMock},
        LoggerService
      ],
    schemas: [CUSTOM_ELEMENTS_SCHEMA]
  });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(EmailCheckComponent);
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
