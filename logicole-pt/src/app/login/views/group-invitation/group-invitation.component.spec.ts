import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {GroupInvitationComponent} from './group-invitation.component';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {CommonComponentsModule} from '@lc-common-components';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {Transition} from '@uirouter/core';
import {LoggerService, LoginService} from '@lc-services/*';
import {of} from 'rxjs';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ProfileStatusConstants} from '@lc-constants/*';
import {ServicesModule} from '../../../services/services.module';
import {PipesModule} from '../../../pipes/pipes.module';
import {InvitationApiService} from '../../../home/access/profile-management/services/invitation-api.service';
import {ScopeCoversService} from '../../../services/scope-covers.service';
import {OrganizationApiService} from '../../../home/organization/services/organization-api.service';
import {ProfileManagementService} from '../../../home/access/profile-management/services/profile-management.service';
import {UserProfile} from '../../../models/user-profile.model';
import {Invitation} from '../../../models/invitation.model';
import {OrganizationRef} from '../../../models/organization-ref.model';
import {OrganizationTypeReference} from '../../../models/organization-type-ref.model';
import {RoleRef} from '../../../models/role-ref.model';
import {Organization} from '../../../models/organization.model';
import {ProfileIdentificationComponent} from '../../../home/access/profile-management/components/profile-identification/profile-identification.component';
import {SecurityCardComponent} from '../../components/security-card/security-card.component';
import {UIRouterModule} from '@uirouter/angular';

describe('GroupInvitationComponent', () => {
  let component: GroupInvitationComponent;
  let fixture: ComponentFixture<GroupInvitationComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        ServicesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        PipesModule.forRoot(),
        FormsModule,
        UIRouterModule.forRoot()
      ],
      providers: [InvitationApiService, ScopeCoversService, OrganizationApiService, ProfileManagementService,
        {
          provide: Transition, useValue: {
            params: function () {
              return {
                invitationId: '123'
              };
            }
          }
        }],
      declarations: [GroupInvitationComponent, ProfileIdentificationComponent, SecurityCardComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
    const loginService: LoginService = TestBed.inject(LoginService);
    loginService.securityAccepted = true;
    const invitationService = TestBed.inject(InvitationApiService);
    const userProfile = new UserProfile();
    userProfile.invitation = new Invitation();
    userProfile.currentNodeRef = new OrganizationRef();
    userProfile.userProfileStatus = ProfileStatusConstants.STATUS_PENDING;
    userProfile.phoneNumbers[0] = {value: '123'};
    userProfile.scopeNodeRefs = [new OrganizationRef()];
    userProfile.nodeTypeRef = new OrganizationTypeReference();
    userProfile.roleRefs = [new RoleRef()];
    spyOn(invitationService, 'getProfileByGroupInvitationId').and.returnValue(of(userProfile));
    const scopeService = TestBed.inject(ScopeCoversService);
    spyOn(scopeService, 'getScopeCoversByOrganizationRefs').and.returnValue(of([new Organization()]));
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(GroupInvitationComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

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
