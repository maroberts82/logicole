import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {RoleCollectionsComponent} from './role-collections.component';
import {LoggerService, NotificationService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {HttpClientModule} from '@angular/common/http';
import {NavigationTestModule} from '@lc-test-modules';
import {BsDatepickerModule} from 'ngx-bootstrap/datepicker';
import {ToastrModule} from 'ngx-toastr';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {of} from 'rxjs';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {RoleApiService} from '../../../role-management/services/role-api.service';
import {RoleApiServiceMock} from '../../../role-management/services/role-api.service.mock';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {OrganizationService} from '../../../../organization/services/organization.service';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {ProfileManagementService} from '../../services/profile-management.service';
import {ProfileManagementServiceMock} from '../../services/profile-management-service.mock';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';
import {UserRequestManagementService} from '../../../user-request-management/services/user-request-management.service';
import {UserRequestManagementServiceMock} from '../../../user-request-management/services/user-request-management-service.mock';
import {ScopeCoversService} from '../../../../../services/scope-covers.service';
import {ScopeCoversServiceMock} from '../../../../../services/scope-covers.service.mock';
import {OrganizationServiceMock} from '../../../../organization/services/organization.service.mock';

describe('RoleCollectionsComponent', () => {
  let component: RoleCollectionsComponent;
  let fixture: ComponentFixture<RoleCollectionsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule,
        FormsModule,
        HttpClientModule,
        NavigationTestModule.forRoot(),
        BsDatepickerModule,
        ToastrModule.forRoot(),
      ],
      providers: [
        LoggerService,
        ArraySortPipePipe,
        {provide: OrganizationService, useClass: OrganizationServiceMock},
        {provide: ScopeCoversService, useClass: ScopeCoversServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: ProfileManagementService, useClass: ProfileManagementServiceMock},
        {provide: RoleApiService, useClass: RoleApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UserRequestManagementService, useClass: UserRequestManagementServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      declarations: [RoleCollectionsComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
    });
    loggerService = TestBed.inject(LoggerService);
    const roleApiService = TestBed.inject(RoleApiService);
    spyOn(roleApiService, 'getFunctionalAreaOptions').and.returnValue(of([]));
    spyOn(roleApiService, 'getRolesByNodeIds').and.returnValue(of([]));
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(RoleCollectionsComponent);
    component = fixture.componentInstance;
    // userProfile = new UserProfile();
    // component.userProfile.currentNodeRef = new OrganizationRef();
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

