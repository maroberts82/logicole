import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {NewFacilityComponent} from './new-facility.component';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {HttpClient, HttpHandler} from '@angular/common/http';
import {ToastrModule} from 'ngx-toastr';
import {
  LcButtonComponent,
  LcDateInputComponent,
  LcLoadingIconComponent,
  LcMessageBoxComponent,
  LcTextInputButtonInteractiveComponent,
  LcTextInputComponent,
  LcTypeaheadComponent
} from '@lc-common-components';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {CurrencyPipe, DatePipe} from '@angular/common';
import {RealPropertyLookupApiService} from '../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../services/real-property-lookup-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AuthoritativeDataService} from '../../../services/authoritative-data.service';
import {AuthoritativeDataApiService} from '../../../services/authoritative-data-api.service';
import {AuthoritativeDataApiServiceMock} from '../../../services/authoritative-data-api.service.mock';
import {FacilityService} from '../../../services/facility.service';
import {FacilityApiServiceMock} from '../../../services/facility-api.service.mock';
import {FacilityApiService} from '../../../services/facility-api.service';
import {InstallationSiteApiService} from '../../../services/installation-site-api.service';
import {InstallationSiteServiceMock} from '../../../services/installation-site.service.mock';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {InstallationSiteService} from '../../../services/installation-site.service';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';
import {LcRpimDataCopyComponent} from '../../../components/lc-rpim-data-copy/lc-rpim-data-copy.component';
import {FacilityServiceMock} from '../../../services/facility.service.mock';
import {StateNavigationService} from '../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {NotificationService} from '../../../../../services/core';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {SpaceApiService} from '../../../services/space-api.service';
import {SpaceApiServiceMock} from '../../../services/space-api.service.mock';
import {SpaceServiceMock} from '../../../services/space.service.mock';
import {SpaceService} from '../../../services/space.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('NewFacilityComponent', () => {
  let component: NewFacilityComponent;
  let fixture: ComponentFixture<NewFacilityComponent>;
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
        ToastrModule.forRoot(),
        NgxBootstrapModule.forRoot()
      ],
      declarations: [NewFacilityComponent,
        LcElementCheckerDirective,
        LcButtonComponent,
        LcMessageBoxComponent,
        LcLoadingIconComponent,
        LcSwitchComponent,
        LcTypeaheadComponent,
        LcTextInputComponent,
        LcRpimDataCopyComponent,
        LcDateInputComponent,
        LcTextInputButtonInteractiveComponent
      ],
      providers: [
        DatePipe, AuthoritativeDataService, RealPropertyLookupService,
        HttpClient, HttpHandler, LoggerService, CurrencyPipe,
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: AuthoritativeDataApiService, useClass: AuthoritativeDataApiServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        {provide: InstallationSiteApiService, useClass: InstallationSiteServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: InstallationSiteService, useClass: InstallationSiteServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: SpaceApiService, useClass: SpaceApiServiceMock},
        {provide: SpaceService, useClass: SpaceServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(NewFacilityComponent);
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
