import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {DaasTestingComponent} from './daas-testing.component';
import {CurrencyPipe} from '@angular/common';
import {DaasExternalApiService} from './services/daas-external-api.service';
import {DaasExternalApiServiceMock} from './services/daas-external-api.service.mock';
import {LoginService, NotificationService} from '@lc-services/*';
import {UtilServiceMock} from '../../../services/util.service.mock';
import {UtilService} from '../../../services/util.service';
import {LcElementCheckerDirective} from '../../../directives/lc-element-checker.directive';
import {LoginServiceMock} from '../../../services/core/login.service.mock';
import {NotificationServiceMock} from '../../../services/core/notification.service.mock';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {PermissionService} from '../../../services/permission.service';
import {runA11yTests} from '../../../spec-helper/a11y-tests.spec';

describe('DaasTestingComponent', () => {
  let component: DaasTestingComponent;
  let fixture: ComponentFixture<DaasTestingComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [
        DaasTestingComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService, CurrencyPipe,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: DaasExternalApiService, useClass: DaasExternalApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DaasTestingComponent);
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
