import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ProfileRolesComponent} from './profile-roles.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, ProfileApiService} from '@lc-services/*';
import {HttpClientModule} from '@angular/common/http';
import {NavigationTestModule} from '@lc-test-modules';
import {BsDatepickerModule} from 'ngx-bootstrap/datepicker';
import {ToastrModule} from 'ngx-toastr';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {of} from 'rxjs';
import {ProfileStatusConstants} from '@lc-constants/*';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {ServicesModule} from '../../../../../services/services.module';
import {InvitationApiService} from '../../services/invitation-api.service';
import {InvitationApiServiceMock} from '../../services/invitation-api.service.mock';
import {RoleApiService} from '../../../role-management/services/role-api.service';
import {RoleApiServiceMock} from '../../../role-management/services/role-api.service.mock';
import {ProfileManagementService} from '../../services/profile-management.service';
import {RoleCollectionsComponent} from '../../components/role-collections/role-collections.component';
import {UserProfile} from '../../../../../models/user-profile.model';
import {OrganizationRef} from '../../../../../models/organization-ref.model';
import {OrganizationTypeReference} from '../../../../../models/organization-type-ref.model';
import {RoleRef} from '../../../../../models/role-ref.model';
import {Invitation} from '../../../../../models/invitation.model';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {UserRequestManagementService} from '../../../user-request-management/services/user-request-management.service';
import {UserRequestManagementServiceMock} from '../../../user-request-management/services/user-request-management-service.mock';
import {UserRequestApiService} from '../../../user-request-management/services/user-request-api.service';
import {UserRequestApiServiceMock} from '../../../user-request-management/services/user-request-api.service.mock';

describe('ProfileRolesComponent', () => {
  let component: ProfileRolesComponent;
  let fixture: ComponentFixture<ProfileRolesComponent>;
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
        HttpClientModule,
        NavigationTestModule.forRoot(),
        BsDatepickerModule,
        ToastrModule.forRoot(),
        ServicesModule.forRoot()
      ],
      providers: [
        OrganizationService, ProfileApiService, ProfileManagementService,
        {provide: InvitationApiService, useClass: InvitationApiServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: RoleApiService, useClass: RoleApiServiceMock},
        {provide: UserRequestApiService, useClass: UserRequestApiServiceMock},
        {provide: UserRequestManagementService, useClass: UserRequestManagementServiceMock}
      ],
      declarations: [ProfileRolesComponent, RoleCollectionsComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    });
    loggerService = TestBed.inject(LoggerService);
    const userProfileManagementService: ProfileManagementService = TestBed.inject(ProfileManagementService);
    const userProfile = new UserProfile();
    userProfile.phoneNumbers = [];
    userProfile.phoneNumbers.push({value: ''});
    userProfile.scopeNodeRefs = [new OrganizationRef()];
    userProfile.nodeTypeRef = new OrganizationTypeReference();
    userProfile.managedByNodeRef = new OrganizationRef();
    userProfile.currentNodeRef = new OrganizationRef();
    userProfile.roleRefs = [new RoleRef()];
    userProfile.invitation = new Invitation();
    userProfile.userProfileStatus = ProfileStatusConstants.STATUS_ACTIVE;
    userProfileManagementService.userProfile = userProfile;
    const roleService = TestBed.inject(RoleApiService);
    spyOn(roleService, 'getFunctionalAreaOptions').and.returnValue(of([]));
    spyOn(roleService, 'getRolesByNodeIds').and.returnValue(of([]));
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(ProfileRolesComponent);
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
