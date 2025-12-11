import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {of} from 'rxjs';
import {LcButtonComponent, LcDataWrapperComponent} from '@lc-common-components';
import {PipesModule} from '../../../../pipes/pipes.module';

import {InstallationsManagementComponent} from './installations-management.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {HttpClient, HttpHandler} from '@angular/common/http';
import {InstallationSiteApiService} from '../../services/installation-site-api.service';
import {InstallationSiteServiceMock} from '../../services/installation-site.service.mock';
import {LcElementCheckerDirective} from '../../../../directives/lc-element-checker.directive';
import {InstallationSiteService} from '../../services/installation-site.service';
import {LcInstallationDetailsComponent} from '../components/installation-details/lc-installation-details.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {RealPropertyLookupApiService} from '../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../services/real-property-lookup-api.service.mock';
import {NgxBootstrapModule} from '../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {DatePipe} from '@angular/common';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {NotificationService} from '../../../../services/core';
import {NotificationServiceMock} from '../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';

describe('InstallationsManagementComponent', () => {
  let component: InstallationsManagementComponent;
  let fixture: ComponentFixture<InstallationsManagementComponent>;
  let loggerService: LoggerService;
  let originalTimeout;

  beforeEach(function () {
    originalTimeout = jasmine.DEFAULT_TIMEOUT_INTERVAL;
    jasmine.DEFAULT_TIMEOUT_INTERVAL = 100000;
  });

  afterEach(function () {
    jasmine.DEFAULT_TIMEOUT_INTERVAL = originalTimeout;
  });

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        NgxBootstrapModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        InstallationsManagementComponent,
        LcInstallationDetailsComponent,
        LcElementCheckerDirective,
        LcButtonComponent,
        LcDataWrapperComponent
      ],
      providers: [
        InstallationSiteService, HttpClient, HttpHandler, LoggerService, DatePipe,
        {provide: InstallationSiteApiService, useClass: InstallationSiteServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
    const installationService = TestBed.inject(InstallationSiteApiService);
    spyOn(installationService, 'getAllInstallations').and.returnValue(of([]));
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(InstallationsManagementComponent);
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
