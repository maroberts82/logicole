import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {GroupInvitationInformationComponent} from './group-invitation-information.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, LoginService} from '@lc-services/*';
import {HttpClientModule} from '@angular/common/http';
import {ToastrModule} from 'ngx-toastr';
import {NavigationTestModule} from '@lc-test-modules';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {BsDatepickerModule} from 'ngx-bootstrap/datepicker';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {ServicesModule} from '../../../../../services/services.module';
import {InvitationApiService} from '../../services/invitation-api.service';
import {InvitationApiServiceMock} from '../../services/invitation-api.service.mock';
import {ProfileManagementService} from '../../services/profile-management.service';
import {UtilService} from '../../../../../services/util.service';
import {CurrentUserProfile, GroupInvitation, OrganizationRef, OrganizationTypeReference, UserProfileTemplate} from '@lc-app-models';
import {FormsModule} from '@angular/forms';
import {LcDateInputComponent, LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';

describe('GroupInvitationInformationComponent', () => {
  let component: GroupInvitationInformationComponent;
  let fixture: ComponentFixture<GroupInvitationInformationComponent>;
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
        BsDatepickerModule.forRoot(),
        HttpClientModule,
        ToastrModule.forRoot(),
        NavigationTestModule.forRoot(),
        ServicesModule.forRoot(),
      ],
      providers: [{provide: InvitationApiService, useClass: InvitationApiServiceMock}, ProfileManagementService, LoginService, UtilService],
      declarations: [
        GroupInvitationInformationComponent,
        LcTextInputComponent,
        LcDateInputComponent,
        LcTextAreaInputComponent,
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    });
    loggerService = TestBed.inject(LoggerService);
    const userProfileManagementService: ProfileManagementService = TestBed.inject(ProfileManagementService);
    const groupInvite = new GroupInvitation();
    groupInvite.userProfileTemplate = new UserProfileTemplate();
    groupInvite.userProfileTemplate.scopeNodeRefs = [];
    groupInvite.userProfileTemplate.nodeTypeRef = new OrganizationTypeReference();
    groupInvite.userProfileTemplate.managedByNodeRef = new OrganizationRef();
    userProfileManagementService.setGroupInvitation(groupInvite);
    const currentUser = new CurrentUserProfile();
    const loginService = TestBed.inject(LoginService);
    loginService.setCurrentUser(currentUser);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(GroupInvitationInformationComponent);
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
