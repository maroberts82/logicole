import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {NewInvitationConfirmComponent} from './new-invitation-confirm.component';
import {LoggerService, ProfileApiService} from '@lc-services/*';
import {NavigationTestModule} from '@lc-test-modules';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {HttpClientModule} from '@angular/common/http';
import {of} from 'rxjs';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {ServicesModule} from '../../../../../services/services.module';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {ProfileManagementService} from '../../services/profile-management.service';
import {ScopeCoversService} from '../../../../../services/scope-covers.service';
import {Organization, OrganizationRef, OrganizationTypeReference, RoleRef, UserProfile} from '@lc-app-models';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {ProfileManagementServiceMock} from '../../services/profile-management-service.mock';
import {InvitationApiService} from '../../services/invitation-api.service';
import {InvitationApiServiceMock} from '../../services/invitation-api.service.mock';
import {ScopeCoversServiceMock} from '../../../../../services/scope-covers.service.mock';

describe('NewInvitationConfirmComponent', () => {
  let component: NewInvitationConfirmComponent;
  let fixture: ComponentFixture<NewInvitationConfirmComponent>;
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
        PipesModule,
        HttpClientModule,
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [
        NewInvitationConfirmComponent
      ],
      providers: [OrganizationService, ProfileApiService,
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: InvitationApiService, useClass: InvitationApiServiceMock},
        {provide: ProfileManagementService, useClass: ProfileManagementServiceMock},
        {provide: ScopeCoversService, useClass: ScopeCoversServiceMock}],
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
    userProfile.roleRefs = [new RoleRef()];
    userProfileManagementService.userProfile = userProfile;
    const scopeService = TestBed.inject(ScopeCoversService);
    spyOn(scopeService, 'getScopeCoversByOrganizationRefs').and.returnValue(of([new Organization()]));
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(NewInvitationConfirmComponent);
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
