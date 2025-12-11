import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {NewInstallationComponent} from './new-installation.component';
import {LcInstallationDetailsComponent} from '../../components/installation-details/lc-installation-details.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {DatePipe} from '@angular/common';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {HttpClient, HttpHandler} from '@angular/common/http';
import {ToastrModule} from 'ngx-toastr';
import {LcButtonComponent, LcDateInputComponent, LcLoadingIconComponent, LcMessageBoxComponent, LcTextInputButtonInteractiveComponent, LcTextInputComponent} from '@lc-common-components';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {InstallationSiteServiceMock} from '../../../services/installation-site.service.mock';
import {RealPropertyLookupApiService} from '../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../services/real-property-lookup-api.service.mock';
import {AuthoritativeDataApiService} from '../../../services/authoritative-data-api.service';
import {AuthoritativeDataApiServiceMock} from '../../../services/authoritative-data-api.service.mock';
import {AuthoritativeDataService} from '../../../services/authoritative-data.service';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {LcRpimDataCopyComponent} from '../../../components/lc-rpim-data-copy/lc-rpim-data-copy.component';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {AuthenticationService, LoginService, NotificationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {AuthenticationServiceMock} from '../../../../../services/core/authentication.service.mock';
import {InstallationSiteApiServiceMock} from '../../../services/installation-site-api.service.mock';
import {OrganizationServiceMock} from '../../../../organization/services/organization.service.mock';

describe('NewInstallationComponent', () => {
  let component: NewInstallationComponent;
  let fixture: ComponentFixture<NewInstallationComponent>;
  let loggerService: LoggerService;
  let originalTimeout;

  beforeEach(function() {
    originalTimeout = jasmine.DEFAULT_TIMEOUT_INTERVAL;
    jasmine.DEFAULT_TIMEOUT_INTERVAL = 100000;
  });

  afterEach(function() {
    jasmine.DEFAULT_TIMEOUT_INTERVAL = originalTimeout;
  });

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        ToastrModule.forRoot(),
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        NewInstallationComponent,
        LcElementCheckerDirective,
        LcInstallationDetailsComponent,
        LcSwitchComponent,
        LcButtonComponent,
        LcRpimDataCopyComponent,
        LcTextInputComponent,
        LcTextInputButtonInteractiveComponent,
        LcDateInputComponent,
        LcLoadingIconComponent,
        LcMessageBoxComponent,
      ],
      providers: [
        DatePipe, LoggerService,
        {provide: AuthoritativeDataApiService, useClass: AuthoritativeDataApiServiceMock},
        {provide: InstallationSiteService, useClass: InstallationSiteServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteApiServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: OrganizationService, useClass: OrganizationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: AuthenticationService, useClass: AuthenticationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NewInstallationComponent);
    component = fixture.componentInstance;
    component.isNewInstallation = false;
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
