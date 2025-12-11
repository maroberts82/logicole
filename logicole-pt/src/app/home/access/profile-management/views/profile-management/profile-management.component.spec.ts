import {NO_ERRORS_SCHEMA} from '@angular/core';
import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {ProfileManagementComponent} from './profile-management.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {NavigationTestModule} from '@lc-test-modules';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {ProfileManagementService} from '../../services/profile-management.service';
import {InvitationApiService} from '../../services/invitation-api.service';
import {InvitationApiServiceMock} from '../../services/invitation-api.service.mock';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {RoleApiService} from '../../../role-management/services/role-api.service';
import {RoleApiServiceMock} from '../../../role-management/services/role-api.service.mock';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {LoggerService} from '@lc-logger-service';
import {LoginService, ProfileApiService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../../services/core/login.service.mock';
import {ProfileApiServiceMock} from '../../../../../services/core/profile-api.service.mock';
import {ProfileManagementServiceMock} from '../../services/profile-management-service.mock';
import {WindowService} from '../../../../../services/window.service';
import {LcDataWrapperComponent} from '@lc-common-components';
import {UtilService} from '../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';

describe('ProfileManagementComponent', () => {
  let component: ProfileManagementComponent;
  let fixture: ComponentFixture<ProfileManagementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        NavigationTestModule.forRoot()
      ],
      declarations: [
        ProfileManagementComponent,
        LcElementCheckerDirective,
        LcDataWrapperComponent
      ],
      providers: [
        LoggerService, WindowService, UtilService, CurrencyPipe,
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: InvitationApiService, useClass: InvitationApiServiceMock},
        {provide: RoleApiService, useClass: RoleApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        {provide: ProfileManagementService, useClass: ProfileManagementServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
    // const loginService = TestBed.inject(LoginService);
    // spyOn(loginService, 'loadCurrentUser').and.returnValue(of(new CurrentUserProfile()));
    // const profileApiService = TestBed.inject(ProfileApiService);
    // spyOn(profileApiService, 'getPendingUserProfiles').and.returnValue(of([]));
    // spyOn(profileApiService, 'getApprovedUserProfiles').and.returnValue(of([]));
    // const inviteService = TestBed.inject(InvitationApiService);
    // spyOn(inviteService, 'getAllGroupInvitations').and.returnValue(of([]));
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProfileManagementComponent);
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
          expect(results.violations.length).toBe(1, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });

});
