import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ProfileStatusComponent} from './profile-status.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, LoginService, ProfileApiService, ProfileService} from '@lc-services/*';
import {HttpClientModule} from '@angular/common/http';
import {NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {ServicesModule} from '../../../../../services/services.module';
import {ProfileManagementService} from '../../services/profile-management.service';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {RoleApiService} from '../../../role-management/services/role-api.service';
import {RoleApiServiceMock} from '../../../role-management/services/role-api.service.mock';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {ProfileApiServiceMock} from '../../../../../services/core/profile-api.service.mock';
import {ProfileManagementServiceMock} from '../../services/profile-management-service.mock';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {ProfileServiceMock} from '../../../../../services/core/profile.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {FormsModule} from '@angular/forms';
import {LcDateInputComponent} from '@lc-common-components';
import {BsDatepickerConfig, BsDatepickerModule, BsLocaleService} from 'ngx-bootstrap/datepicker';
import {ComponentLoaderFactory} from 'ngx-bootstrap/component-loader';
import {PositioningService} from 'ngx-bootstrap/positioning';

describe('ProfileStatusComponent', () => {
  let component: ProfileStatusComponent;
  let fixture: ComponentFixture<ProfileStatusComponent>;
  let loggerService: LoggerService;
  let originalTimeout;

  beforeEach(function () {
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
        PipesModule,
        HttpClientModule,
        NavigationTestModule.forRoot(),
        BsDatepickerModule,
        ToastrModule.forRoot(),
        ServicesModule.forRoot()
      ],
      providers: [
        BsDatepickerConfig, BsLocaleService, PositioningService, ComponentLoaderFactory, UtilService,
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: ProfileService, useClass: ProfileServiceMock},
        {provide: ProfileManagementService, useClass: ProfileManagementServiceMock},
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: RoleApiService, useClass: RoleApiServiceMock}
      ],
      declarations: [
        ProfileStatusComponent,
        LcDateInputComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    });
    loggerService = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(ProfileStatusComponent);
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
