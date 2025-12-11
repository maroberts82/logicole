import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {ProfileAccessComponent} from './profile-access.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, LoginService, ProfileApiService, StateNavigationService} from '@lc-services/*';
import {HttpClientModule} from '@angular/common/http';
import {FormsModule} from '@angular/forms';
import {NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {of} from 'rxjs';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {ServicesModule} from '../../../../../services/services.module';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {DmlesSimpleTreeService} from '../../../../../common-components/tree/dmles-simple-tree.service';
import {InvitationApiService} from '../../services/invitation-api.service';
import {InvitationApiServiceMock} from '../../services/invitation-api.service.mock';
import {ProfileManagementService} from '../../services/profile-management.service';
import {ScopeCoversService} from '../../../../../services/scope-covers.service';
import {UtilService} from '../../../../../services/util.service';
import {UserProfile} from '../../../../../models/user-profile.model';
import {OrganizationRef} from '../../../../../models/organization-ref.model';
import {OrganizationTypeReference} from '../../../../../models/organization-type-ref.model';
import {RoleRef} from '../../../../../models/role-ref.model';
import {Organization} from '../../../../../models/organization.model';
import {CurrentUserProfile} from '../../../../../models/current-user-profile.model';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {LcSelectInputComponent} from '@lc-common-components';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {UserRequestManagementService} from '../../../user-request-management/services/user-request-management.service';
import {UserRequestManagementServiceMock} from '../../../user-request-management/services/user-request-management-service.mock';
import {UserRequestApiService} from '../../../user-request-management/services/user-request-api.service';
import {UserRequestApiServiceMock} from '../../../user-request-management/services/user-request-api.service.mock';

describe('ProfileAccessComponent', () => {
  let component: ProfileAccessComponent;
  let fixture: ComponentFixture<ProfileAccessComponent>;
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
        PipesModule,
        HttpClientModule,
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        ServicesModule.forRoot()
      ],
      providers: [OrganizationService, ProfileApiService,
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        DmlesSimpleTreeService,
        {provide: InvitationApiService, useClass: InvitationApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: UserRequestApiService, useClass: UserRequestApiServiceMock},
        {provide: UserRequestManagementService, useClass: UserRequestManagementServiceMock},
        ProfileManagementService, ScopeCoversService, UtilService],
      declarations: [
        ProfileAccessComponent,
        LcSelectInputComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    });
    loggerService = TestBed.inject(LoggerService);
    const userProfileManagementService: ProfileManagementService = TestBed.inject(ProfileManagementService);
    const userProfile = new UserProfile();
    userProfile.phoneNumbers = [];
    userProfile.phoneNumbers.push({value: ''});
    userProfile.scopeNodeRefs = [new OrganizationRef({
      ancestry: ',58d0581bdf121dce611b7170,',
      hashValue: 0,
      id: '58d0581bdf121dce611b7170',
      name: 'LogiCole',
      organizationIdentifier: '',
      orgIdAndName: 'W3D123 - LogiCole',
    })];
    userProfile.nodeTypeRef = new OrganizationTypeReference();
    userProfile.managedByNodeRef = new OrganizationRef();
    userProfile.roleRefs = [new RoleRef()];
    userProfileManagementService.userProfile = userProfile;
    const scopeService = TestBed.inject(ScopeCoversService);
    spyOn(scopeService, 'getScopeCoversByOrganizationIds').and.returnValue(of([new Organization()]));
    const orgService = TestBed.inject(OrganizationService);
    spyOn(orgService, 'getOrganizationTypesReduced').and.returnValue(of([{id: 'test', name: 'TEST'} as OrganizationTypeReference]));
    spyOn(orgService, 'getScopedOrganizationTree').and.returnValue(of());
    const currentUser = new CurrentUserProfile();
    const loginService = TestBed.inject(LoginService);
    loginService.setCurrentUser(currentUser);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(ProfileAccessComponent);
    component = fixture.componentInstance;
    component.orgTypeRefSelected = new OrganizationTypeReference();
    component.scopeNodeRefs = [new OrganizationRef({
      ancestry : ',58d0581bdf121dce611b7170,',
      hashValue : 0,
      id : '58d0581bdf121dce611b7170',
      name : 'LogiCole',
      organizationIdentifier : '',
      orgIdAndName : 'W3D123 - LogiCole',
    })];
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
