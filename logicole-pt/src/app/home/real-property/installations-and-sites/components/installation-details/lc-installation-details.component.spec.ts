import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcInstallationDetailsComponent} from './lc-installation-details.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {LcButtonComponent, LcDateInputComponent, LcLoadingIconComponent, LcTextInputButtonInteractiveComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {HttpClient, HttpHandler} from '@angular/common/http';
import {ToastrModule} from 'ngx-toastr';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {InstallationSiteServiceMock} from '../../../services/installation-site.service.mock';
import {RealPropertyLookupApiService} from '../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../services/real-property-lookup-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {of} from 'rxjs';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {DatePipe} from '@angular/common';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {AuthoritativeDataService} from '../../../services/authoritative-data.service';
import {AuthoritativeDataApiService} from '../../../services/authoritative-data-api.service';
import {AuthoritativeDataApiServiceMock} from '../../../services/authoritative-data-api.service.mock';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {LcRpimDataCopyComponent} from '../../../components/lc-rpim-data-copy/lc-rpim-data-copy.component';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {DmlesTitleCasePipe} from '../../../../../pipes/dmles-title-case.pipe';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {InstallationSiteApiServiceMock} from '../../../services/installation-site-api.service.mock';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {OrganizationServiceMock} from '../../../../organization/services/organization.service.mock';

describe('LcInstallationDetailsComponent', () => {
  let component: LcInstallationDetailsComponent;
  let fixture: ComponentFixture<LcInstallationDetailsComponent>;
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
        LcInstallationDetailsComponent,
        LcElementCheckerDirective,
        LcSwitchComponent,
        LcButtonComponent,
        LcRpimDataCopyComponent,
        LcTextInputComponent,
        LcTextInputButtonInteractiveComponent,
        LcDateInputComponent,
        LcLoadingIconComponent
      ],
      providers: [
        LoggerService,
        DatePipe,
        DmlesTitleCasePipe,
        {provide: InstallationSiteService, useClass: InstallationSiteServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        AuthoritativeDataService,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: OrganizationService, useClass: OrganizationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: AuthoritativeDataApiService, useClass: AuthoritativeDataApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
    const lookupService = TestBed.inject(RealPropertyLookupApiService);
    spyOn(lookupService, 'getInstallationOperationalStatusCodes').and.returnValue(of([]));
    spyOn(lookupService, 'getReportingComponents').and.returnValue(of([]));
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcInstallationDetailsComponent);
    component = fixture.componentInstance;
    component.newInstallation = false;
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
