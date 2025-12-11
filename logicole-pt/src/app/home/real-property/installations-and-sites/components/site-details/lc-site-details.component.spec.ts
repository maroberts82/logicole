import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LcSiteDetailsComponent} from './lc-site-details.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {HttpClient, HttpHandler} from '@angular/common/http';
import {
  LcButtonComponent,
  LcDateInputComponent,
  LcLoadingIconComponent,
  LcNumberInputComponent,
  LcTextInputButtonInteractiveComponent,
  LcTextInputComponent,
  LcTextValueComponent
} from '@lc-common-components';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {LoginService, NotificationService, StateNavigationService} from '@lc-services/*';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {InstallationSiteServiceMock} from '../../../services/installation-site.service.mock';
import {RealPropertyLookupApiService} from '../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../services/real-property-lookup-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {of} from 'rxjs';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {AuthoritativeDataService} from '../../../services/authoritative-data.service';
import {AuthoritativeDataApiService} from '../../../services/authoritative-data-api.service';
import {AuthoritativeDataApiServiceMock} from '../../../services/authoritative-data-api.service.mock';
import {FacilityService} from '../../../services/facility.service';
import {FacilityApiService} from '../../../services/facility-api.service';
import {FacilityApiServiceMock} from '../../../services/facility-api.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {LcRpimDataCopyComponent} from '../../../components/lc-rpim-data-copy/lc-rpim-data-copy.component';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {FacilityServiceMock} from '../../../services/facility.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {UtilService} from '../../../../../services/util.service';

describe('LcSiteDetailsComponent', () => {
  let component: LcSiteDetailsComponent;
  let fixture: ComponentFixture<LcSiteDetailsComponent>;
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
        BrowserAnimationsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        LcSiteDetailsComponent,
        LcElementCheckerDirective,
        LcSwitchComponent,
        LcButtonComponent,
        LcTextValueComponent,
        LcLoadingIconComponent,
        LcRpimDataCopyComponent,
        LcTextInputComponent,
        LcTextInputButtonInteractiveComponent,
        LcDateInputComponent,
        LcNumberInputComponent
      ],
      providers: [
        DatePipe, CurrencyPipe, InstallationSiteService, AuthoritativeDataService, RealPropertyLookupService,
        HttpClient, HttpHandler, LoggerService, PermissionService, UtilService,
        {provide: AuthoritativeDataApiService, useClass: AuthoritativeDataApiServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: LoginService, useClass: LoginServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
    const lookupService = TestBed.inject(RealPropertyLookupApiService);
    spyOn(lookupService, 'getInstallationOperationalStatusCodes').and.returnValue(of([]));
    spyOn(lookupService, 'getReportingComponents').and.returnValue(of([]));
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcSiteDetailsComponent);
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
