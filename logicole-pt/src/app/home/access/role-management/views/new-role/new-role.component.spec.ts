import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {NewRoleComponent} from './new-role.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService, NotificationService, StateNavigationService} from '@lc-services/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {of} from 'rxjs';
import {RoleInformationComponent} from '../../components/role-information/role-information.component';
import {RoleAssignedPermissionsComponent} from '../../components/role-assigned-permissions/role-assigned-permissions.component';
import {RoleApiService} from '../../services/role-api.service';
import {RoleApiServiceMock} from '../../../role-management/services/role-api.service.mock';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {NotificationServiceMock} from '../../../../../services/core/notification.service.mock';
import {StateNavigationServiceMock} from '../../../../../services/state-navigation.service.mock';
import {FormsModule} from '@angular/forms';
import {UtilService} from '../../../../../services/util.service';
import {LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {CurrencyPipe} from '@angular/common';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {PermissionService} from '../../../../../services/permission.service';

describe('NewRoleComponent', () => {
  let component: NewRoleComponent;
  let fixture: ComponentFixture<NewRoleComponent>;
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
        PipesModule
      ],
      declarations: [
        NewRoleComponent,
        RoleInformationComponent,
        RoleAssignedPermissionsComponent,
        LcTextInputComponent,
        LcSelectInputComponent
      ],
      providers: [
        CurrencyPipe, LoggerService, UtilService,
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: RoleApiService, useClass: RoleApiServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService,  useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    const roleApiService = TestBed.inject(RoleApiService);
    spyOn(roleApiService, 'checkDuplicateRole').and.returnValue(of(true));
    const orgService = TestBed.inject(OrganizationApiService);
    spyOn(orgService, 'getOrganizationTypes').and.returnValue(of([]));
    loggerService = TestBed.inject(LoggerService);
    spyOn(roleApiService, 'getAllPermissions').and.returnValue(of([]));
    spyOn(roleApiService, 'getFunctionalAreaOptions').and.returnValue(of([]));
    spyOn(roleApiService, 'getRolesByNodeIds').and.returnValue(of([]));
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(NewRoleComponent);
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
