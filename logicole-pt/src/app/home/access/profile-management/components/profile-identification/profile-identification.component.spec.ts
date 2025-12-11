import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ProfileIdentificationComponent} from './profile-identification.component';
import {HttpClientModule} from '@angular/common/http';
import {FormsModule} from '@angular/forms';
import {NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LoggerService, NotificationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {ProfileManagementService} from '../../services/profile-management.service';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {RoleApiService} from '../../../role-management/services/role-api.service';
import {UtilService} from '../../../../../services/util.service';
import {RoleApiServiceMock} from '../../../role-management/services/role-api.service.mock';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {ProfileManagementServiceMock} from '../../services/profile-management-service.mock';
import {UserProfile} from '@lc-app-models';
import {CurrencyPipe} from '@angular/common';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {LcDateInputComponent, LcEmailInputComponent, LcTextInputComponent} from '@lc-common-components';
import {BsDatepickerConfig, BsDatepickerModule, BsLocaleService} from 'ngx-bootstrap/datepicker';
import {ComponentLoaderFactory} from 'ngx-bootstrap/component-loader';
import {PositioningService} from 'ngx-bootstrap/positioning';

describe('ProfileIdentificationComponent', () => {
  let component: ProfileIdentificationComponent;
  let fixture: ComponentFixture<ProfileIdentificationComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule,
        HttpClientModule,
        FormsModule,
        NavigationTestModule.forRoot(),
        BsDatepickerModule,
        ToastrModule.forRoot()
      ],
      providers: [
        UtilService, CurrencyPipe, LoggerService, BsDatepickerConfig, ComponentLoaderFactory, PositioningService, BsLocaleService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: ProfileManagementService, useClass: ProfileManagementServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: RoleApiService, useClass: RoleApiServiceMock}],
      declarations: [
        ProfileIdentificationComponent,
        LcTextInputComponent,
        LcEmailInputComponent,
        LcDateInputComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    });
    loggerService = TestBed.inject(LoggerService);
    const userProfileManagementService: ProfileManagementService = TestBed.inject(ProfileManagementService);
    const userProfile = new UserProfile();
    userProfile.profileExpirationDate = new Date();
    userProfile.phoneNumbers = [];
    userProfile.phoneNumbers.push({value: '123'});
    userProfileManagementService.userProfile = userProfile;
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(ProfileIdentificationComponent);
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
