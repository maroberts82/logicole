import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {GroupInvitationComponent} from './group-invitation.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, LoginService, NotificationService, ProfileApiService} from '@lc-services/*';
import {HttpClientModule} from '@angular/common/http';
import {NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {of} from 'rxjs';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {ServicesModule} from '../../../../../services/services.module';
import {InvitationApiService} from '../../services/invitation-api.service';
import {InvitationApiServiceMock} from '../../services/invitation-api.service.mock';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {ProfileManagementService} from '../../services/profile-management.service';
import {ScopeCoversService} from '../../../../../services/scope-covers.service';
import {GroupInvitation} from '../../../../../models/group-invitation.model';
import {UserProfileTemplate} from '../../../../../models/user-profile-template.model';
import {OrganizationTypeReference} from '../../../../../models/organization-type-ref.model';
import {OrganizationRef} from '../../../../../models/organization-ref.model';
import {Organization} from '../../../../../models/organization.model';
import {CurrentUserProfile} from '../../../../../models/current-user-profile.model';
import {LcDataWrapperComponent} from '../../../../../common-components/lc-data-wrapper/lc-data-wrapper.component';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {LcButtonComponent, LcClipboardCopyComponent, LcLoadingIconComponent} from '@lc-common-components';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {ProfileApiServiceMock} from '../../../../../services/core/profile-api.service.mock';

describe('GroupInvitationComponent', () => {
  let component: GroupInvitationComponent;
  let fixture: ComponentFixture<GroupInvitationComponent>;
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
        PipesModule.forRoot(),
        HttpClientModule,
        ToastrModule.forRoot(),
        NavigationTestModule.forRoot(),
        ServicesModule.forRoot()
      ],
      providers: [
        {provide: InvitationApiService, useClass: InvitationApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        OrganizationService,
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        ProfileManagementService, ScopeCoversService],
      declarations: [
        GroupInvitationComponent,
        LcButtonComponent,
        LcClipboardCopyComponent,
        LcLoadingIconComponent,
        LcDataWrapperComponent
      ],
      schemas: [NO_ERRORS_SCHEMA],
    });
    loggerService = TestBed.inject(LoggerService);
    const userProfileManagementService: ProfileManagementService = TestBed.inject(ProfileManagementService);
    const groupInvite = new GroupInvitation();
    groupInvite.userProfileTemplate = new UserProfileTemplate();
    groupInvite.userProfileTemplate.scopeNodeRefs = [];
    groupInvite.userProfileTemplate.nodeTypeRef = new OrganizationTypeReference();
    groupInvite.userProfileTemplate.managedByNodeRef = new OrganizationRef();
    userProfileManagementService.setGroupInvitation(groupInvite);
    const scopeCoversService = TestBed.inject(ScopeCoversService);
    spyOn(scopeCoversService, 'getScopeCoversByOrganizationRefs').and.returnValue(of([new Organization()]));
    const inviteApiService = TestBed.inject(InvitationApiService);
    spyOn(inviteApiService, 'getProfilesByGroupInvitationId').and.returnValue(of([]));
    spyOn(inviteApiService, 'getGroupInvitationUrl').and.returnValue(of(''));
    const loginService = TestBed.inject(LoginService);
    loginService.setCurrentUser(new CurrentUserProfile());
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(GroupInvitationComponent);
    component = fixture.componentInstance;
    component.dataWrapperComponent = TestBed.createComponent(LcDataWrapperComponent).componentInstance;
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
