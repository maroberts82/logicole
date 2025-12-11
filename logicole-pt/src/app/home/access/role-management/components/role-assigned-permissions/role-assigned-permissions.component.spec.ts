import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {RoleAssignedPermissionsComponent} from './role-assigned-permissions.component';
import {LoggerService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NavigationTestModule} from '@lc-test-modules';
import {HttpClientModule} from '@angular/common/http';
import {ToastrModule} from 'ngx-toastr';
import {of} from 'rxjs';
import {ServicesModule} from '../../../../../services/services.module';
import {RoleApiService} from '../../services/role-api.service';
import {RoleApiServiceMock} from '../../../role-management/services/role-api.service.mock';
import {Role} from '../../../../../models/role.model';

describe('RoleAssignedPermissionsComponent', () => {
  let component: RoleAssignedPermissionsComponent;
  let fixture: ComponentFixture<RoleAssignedPermissionsComponent>;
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
        ToastrModule.forRoot(),
        NavigationTestModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [RoleAssignedPermissionsComponent],
      providers: [{provide: RoleApiService, useClass: RoleApiServiceMock}],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
    const roleService = TestBed.inject(RoleApiService);
    spyOn(roleService, 'getAllPermissions').and.returnValue(of([]));
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(RoleAssignedPermissionsComponent);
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
