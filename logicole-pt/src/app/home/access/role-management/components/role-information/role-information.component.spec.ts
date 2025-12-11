import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {RoleInformationComponent} from './role-information.component';
import {LoggerService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {ToastrModule} from 'ngx-toastr';
import {HttpClientModule} from '@angular/common/http';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {of} from 'rxjs';
import {ServicesModule} from '../../../../../services/services.module';
import {RoleApiService} from '../../services/role-api.service';
import {RoleApiServiceMock} from '../../../role-management/services/role-api.service.mock';
import {OrganizationApiService} from '../../../../organization/services/organization-api.service';
import {Role} from '../../../../../models/role.model';
import {RoleFunctionalAreaConfig} from '../../../../../models/role-functional-area-config.model';
import {OrganizationApiServiceMock} from '../../../../organization/services/organization-api.service.mock';
import {LcSelectInputComponent, LcTextInputComponent} from '@lc-common-components';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';

describe('RoleInformationComponent', () => {
  let component: RoleInformationComponent;
  let fixture: ComponentFixture<RoleInformationComponent>;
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
        HttpClientModule,
        PipesModule,
        ToastrModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [
        RoleInformationComponent,
        LcTextInputComponent,
        LcSelectInputComponent
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA],
      providers: [
        {provide: RoleApiService, useClass: RoleApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: OrganizationApiService, useClass: OrganizationApiServiceMock}
      ]
    });
    const roleApiService = TestBed.inject(RoleApiService);
    spyOn(roleApiService, 'saveRoleInformation').and.returnValue(of(new Role()));
    spyOn(roleApiService, 'getFunctionalAreaOptions').and.returnValue(of([new RoleFunctionalAreaConfig()]));
    const orgService = TestBed.inject(OrganizationApiService);
    spyOn(orgService, 'getOrganizationTypes').and.returnValue(of([]));
    loggerService = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(RoleInformationComponent);
    component = fixture.componentInstance;
    component.role = new Role();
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
