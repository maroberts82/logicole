import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ProfileInvitationComponent} from './profile-invitation.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {HttpClientModule} from '@angular/common/http';
import {NavigationTestModule} from '@lc-test-modules';
import {BsDatepickerModule} from 'ngx-bootstrap/datepicker';
import {ToastrModule} from 'ngx-toastr';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {ServicesModule} from '../../../../../services/services.module';
import {ProfileManagementService} from '../../services/profile-management.service';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {RoleApiService} from '../../../role-management/services/role-api.service';
import {RoleApiServiceMock} from '../../../role-management/services/role-api.service.mock';
import {UserProfile} from '../../../../../models/user-profile.model';
import {Invitation} from '../../../../../models/invitation.model';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {InvitationApiService} from '../../services/invitation-api.service';
import {InvitationApiServiceMock} from '../../services/invitation-api.service.mock';
import {ProfileManagementServiceMock} from '../../services/profile-management-service.mock';
import {FormsModule} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {LcDateInputComponent} from '@lc-common-components';

describe('ProfileInvitationComponent', () => {
  let component: ProfileInvitationComponent;
  let fixture: ComponentFixture<ProfileInvitationComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule,
        FormsModule,
        HttpClientModule,
        NavigationTestModule.forRoot(),
        BsDatepickerModule.forRoot(),
        ToastrModule.forRoot(),
        ServicesModule.forRoot()
      ],
      providers: [
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: InvitationApiService, useClass: InvitationApiServiceMock},
        {provide: ProfileManagementService, useClass: ProfileManagementServiceMock},
        {provide: RoleApiService, useClass: RoleApiServiceMock},
        UtilService
      ],
      declarations: [
        ProfileInvitationComponent,
        LcDateInputComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    });

    loggerService = TestBed.inject(LoggerService);
    const userProfile = new UserProfile();
    userProfile.invitation = new Invitation();
    userProfile.invitation.expirationDate = new Date();
    const userProfileService = TestBed.inject(ProfileManagementService);
    userProfileService.userProfile = userProfile;
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(ProfileInvitationComponent);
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

