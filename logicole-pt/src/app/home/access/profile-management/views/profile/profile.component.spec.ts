import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ProfileComponent} from './profile.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, LoginService, ProfileApiService} from '@lc-services/*';
import {LcTextInputComponent} from '@lc-common-components';
import {HttpClientModule} from '@angular/common/http';
import {NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {of} from 'rxjs';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {ServicesModule} from '../../../../../services/services.module';
import {InvitationApiService} from '../../services/invitation-api.service';
import {RoleApiService} from '../../../role-management/services/role-api.service';
import {RoleApiServiceMock} from '../../../role-management/services/role-api.service.mock';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {PermissionService} from '../../../../../services/permission.service';
import {ProfileManagementService} from '../../services/profile-management.service';
import {UserProfile} from '../../../../../models/user-profile.model';
import {Invitation} from '../../../../../models/invitation.model';
import {OrganizationRef} from '../../../../../models/organization-ref.model';
import {OrganizationTypeReference} from '../../../../../models/organization-type-ref.model';
import {RoleRef} from '../../../../../models/role-ref.model';
import {ScopeCoversService} from '../../../../../services/scope-covers.service';
import {Organization} from '../../../../../models/organization.model';
import {CurrentUserProfile} from '../../../../../models/current-user-profile.model';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {FormsModule} from '@angular/forms';
import {ProfileApiServiceMock} from '../../../../../services/core/profile-api.service.mock';
import {ProfileManagementServiceMock} from '../../services/profile-management-service.mock';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {OrganizationServiceMock} from '../../../../organization/services/organization.service.mock';
import {InvitationApiServiceMock} from '../../services/invitation-api.service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {ScopeCoversServiceMock} from '../../../../../services/scope-covers.service.mock';

describe('ProfileComponent', () => {
  let component: ProfileComponent;
  let fixture: ComponentFixture<ProfileComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        HttpClientModule,
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [
        ProfileComponent,
        LcTextInputComponent
      ],
      providers: [
          {provide: ScopeCoversService, useClass: ScopeCoversServiceMock},
          {provide: InvitationApiService, useClass: InvitationApiServiceMock},
          {provide: OrganizationService, useClass: OrganizationServiceMock},
          {provide: PermissionService, useClass: PermissionServiceMock},
          {provide: ProfileManagementService, useClass: ProfileManagementServiceMock},
          {provide: RoleApiService, useClass: RoleApiServiceMock},
          {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
          {provide: UtilService, useClass: UtilServiceMock},
          {provide: ProfileApiService, useClass: ProfileApiServiceMock}
        ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    });
    loggerService = TestBed.inject(LoggerService);

    const userProfileManagementService: ProfileManagementService = TestBed.inject(ProfileManagementService);
    const userProfile = new UserProfile();
    userProfile.invitation = new Invitation();
    userProfile.phoneNumbers = [];
    userProfile.phoneNumbers.push({value: ''});
    userProfile.scopeNodeRefs = [new OrganizationRef()];
    userProfile.nodeTypeRef = new OrganizationTypeReference();
    userProfile.managedByNodeRef = new OrganizationRef();
    userProfile.currentNodeRef = new OrganizationRef();
    userProfile.roleRefs = [new RoleRef()];
    userProfileManagementService.userProfile = userProfile;
    const scopeService = TestBed.inject(ScopeCoversService);
    spyOn(scopeService, 'getScopeCoversByOrganizationRefs').and.returnValue(of([new Organization()]));
    const loginService = TestBed.inject(LoginService);
    loginService.setCurrentUser(new CurrentUserProfile());

  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ProfileComponent);
    component = fixture.componentInstance;
    component.profileUpdateReasonsDataWrapper.populateDataList = function (testArray) {};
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
