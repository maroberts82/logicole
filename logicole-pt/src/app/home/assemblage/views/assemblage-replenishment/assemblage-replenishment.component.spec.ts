import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {AssemblageReplenishmentComponent} from './assemblage-replenishment.component';
import {AuthenticationService, LoginService, NotificationService} from '@lc-services/*';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ToastrModule, ToastrService} from 'ngx-toastr';
import {HttpClientTestingModule} from '@angular/common/http/testing';
import {FilterOnPipe} from '../../../../pipes/filter-on.pipe';
import {LoaderService} from '../../../../services/loader.service';
import {CurrencyPipe} from '@angular/common';
import {UtilService} from '../../../../services/util.service';
import {PermissionService} from '../../../../services/permission.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {AuthenticationServiceMock} from '../../../../services/core/authentication.service.mock';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';

describe('AssemblageReplenishmentComponent', () => {
  let component: AssemblageReplenishmentComponent;
  let fixture: ComponentFixture<AssemblageReplenishmentComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        ToastrModule.forRoot(),
        HttpClientTestingModule
      ],
      declarations: [AssemblageReplenishmentComponent],
      providers: [
        LoggerService, ToastrService, LoaderService, FilterOnPipe, CurrencyPipe,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblageReplenishmentComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
