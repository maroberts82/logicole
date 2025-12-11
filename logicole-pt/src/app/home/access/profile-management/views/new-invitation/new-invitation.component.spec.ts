import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {NewInvitationComponent} from './new-invitation.component';
import {LoggerService, LoginService, ProfileApiService, StateNavigationService} from '@lc-services/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {BsDatepickerModule} from 'ngx-bootstrap/datepicker';
import {FormsModule} from '@angular/forms';
import {HttpClientModule} from '@angular/common/http';
import {ToastrModule} from 'ngx-toastr';
import {ServicesModule} from '../../../../../services/services.module';
import {ProfileIdentificationComponent} from '../../components/profile-identification/profile-identification.component';
import {ProfileManagementService} from '../../services/profile-management.service';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {RoleApiService} from '../../../role-management/services/role-api.service';
import {RoleApiServiceMock} from '../../../role-management/services/role-api.service.mock';
import {CurrentUserProfile} from '../../../../../models/current-user-profile.model';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {UserProfile} from '@lc-app-models';
import {InvitationApiService} from '../../services/invitation-api.service';
import {InvitationApiServiceMock} from '../../services/invitation-api.service.mock';
import {ProfileManagementServiceMock} from '../../services/profile-management-service.mock';
import {LcDateInputComponent, LcEmailInputComponent, LcTextInputComponent} from '@lc-common-components';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('NewInvitationComponent', () => {
  let component: NewInvitationComponent;
  let fixture: ComponentFixture<NewInvitationComponent>;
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
        HttpClientModule,
        ToastrModule.forRoot(),
        ServicesModule.forRoot(),
        BsDatepickerModule.forRoot()
      ],
      declarations: [
        NewInvitationComponent,
        ProfileIdentificationComponent,
        LcTextInputComponent,
        LcEmailInputComponent,
        LcDateInputComponent
      ],
      providers: [
        ProfileApiService,
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: InvitationApiService, useClass: InvitationApiServiceMock},
        {provide: ProfileManagementService, useClass: ProfileManagementServiceMock},
        {provide: RoleApiService, useClass: RoleApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        LoginService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    });

    loggerService = TestBed.inject(LoggerService);
    const userProfileManagementService: ProfileManagementService = TestBed.inject(ProfileManagementService);
    userProfileManagementService.startNewInvitation();
    const currentUser = new CurrentUserProfile();
    const loginService = TestBed.inject(LoginService);
    loginService.setCurrentUser(currentUser);
    const userProfile = new UserProfile();
  }), 15000);

  beforeEach(() => {

    fixture = TestBed.createComponent(NewInvitationComponent);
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
