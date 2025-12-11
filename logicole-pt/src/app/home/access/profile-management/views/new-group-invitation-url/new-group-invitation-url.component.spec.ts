import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {NewGroupInvitationUrlComponent} from './new-group-invitation-url.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {BsDatepickerModule} from 'ngx-bootstrap/datepicker';
import {HttpClientModule} from '@angular/common/http';
import {ToastrModule} from 'ngx-toastr';
import {NavigationTestModule} from '@lc-test-modules';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {GroupInvitation} from '../../../../../models/group-invitation.model';
import {ServicesModule} from '../../../../../services/services.module';
import {InvitationApiService} from '../../services/invitation-api.service';
import {InvitationApiServiceMock} from '../../services/invitation-api.service.mock';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {ProfileManagementService} from '../../services/profile-management.service';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';

describe('NewGroupInvitationUrlComponent', () => {
  let component: NewGroupInvitationUrlComponent;
  let fixture: ComponentFixture<NewGroupInvitationUrlComponent>;
  let loggerService: LoggerService;
  let groupInvitation: GroupInvitation;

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
        ProfileManagementService],
      declarations: [NewGroupInvitationUrlComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    });

    loggerService = TestBed.inject(LoggerService);
    groupInvitation = new GroupInvitation();
    groupInvitation.invitationUrl = 'url';
    const userProfileManagementService = TestBed.inject(ProfileManagementService);
    userProfileManagementService.setGroupInvitation(groupInvitation);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(NewGroupInvitationUrlComponent);
    component = fixture.componentInstance;
    component.groupInvitation = new GroupInvitation();
    component.groupInvitation.invitationUrl = 'url';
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
