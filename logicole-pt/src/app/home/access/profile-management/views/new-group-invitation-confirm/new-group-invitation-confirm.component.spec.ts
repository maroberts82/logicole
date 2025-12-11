import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {NewGroupInvitationConfirmComponent} from './new-group-invitation-confirm.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {BsDatepickerModule} from 'ngx-bootstrap/datepicker';
import {HttpClientModule} from '@angular/common/http';
import {ToastrModule} from 'ngx-toastr';
import {NavigationTestModule} from '@lc-test-modules';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {of} from 'rxjs';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {ServicesModule} from '../../../../../services/services.module';
import {InvitationApiService} from '../../services/invitation-api.service';
import {InvitationApiServiceMock} from '../../services/invitation-api.service.mock';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {ProfileManagementService} from '../../services/profile-management.service';
import {ScopeCoversService} from '../../../../../services/scope-covers.service';
import {GroupInvitation, Organization, OrganizationRef, OrganizationTypeReference, RoleRef, UserProfileTemplate} from '@lc-app-models';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';

describe('NewGroupInvitationConfirmComponent', () => {
  let component: NewGroupInvitationConfirmComponent;
  let fixture: ComponentFixture<NewGroupInvitationConfirmComponent>;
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
        BsDatepickerModule.forRoot(),
        HttpClientModule,
        ToastrModule.forRoot(),
        NavigationTestModule.forRoot(),
        ServicesModule.forRoot(),
      ],
      providers: [{provide: InvitationApiService, useClass: InvitationApiServiceMock}, OrganizationService,
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        ProfileManagementService, ScopeCoversService],
      declarations: [NewGroupInvitationConfirmComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    });

    loggerService = TestBed.inject(LoggerService);
    const scopeService = TestBed.inject(ScopeCoversService);
    spyOn(scopeService, 'getScopeCoversByOrganizationRefs').and.returnValue(of([new Organization()]));
    const userProfileManagementService: ProfileManagementService = TestBed.inject(ProfileManagementService);
    const groupInvite = new GroupInvitation();
    groupInvite.userProfileTemplate = new UserProfileTemplate();
    groupInvite.userProfileTemplate.scopeNodeRefs = [new OrganizationRef()];
    groupInvite.userProfileTemplate.nodeTypeRef = new OrganizationTypeReference();
    groupInvite.userProfileTemplate.managedByNodeRef = new OrganizationRef();
    groupInvite.userProfileTemplate.roleRefs = [new RoleRef()];
    userProfileManagementService.setGroupInvitation(groupInvite);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(NewGroupInvitationConfirmComponent);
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
