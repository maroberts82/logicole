import {NO_ERRORS_SCHEMA} from '@angular/core';
import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {RoleServiceManagementComponent} from './role-service-management.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {of} from 'rxjs';
import {RoleServiceApiService} from '../../services/role-service-api.service';
import {RoleServiceApiServiceMock} from '../../services/role-service-api.service.mock';
import {ServicesModule} from '../../../../../services/services.module';
import {RoleServiceManagementService} from '../../services/role-service-management.service';
import {LcDataWrapperComponent} from '@lc-common-components';
import {ArraySortPipePipe} from '../../../../../pipes/array-sort-pipe.pipe';
import {StringArrayCaseInsensitiveSortPipe} from '../../../../../pipes/string-array-case-insensitive-sort.pipe';

describe('RoleServiceManagementComponent', () => {
  let component: RoleServiceManagementComponent;
  let fixture: ComponentFixture<RoleServiceManagementComponent>;
  let loggerService: LoggerService;
  let roleServiceApiService: RoleServiceApiService;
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
        NavigationTestModule.forRoot(),
        ServicesModule.forRoot(),
        HttpTestModule.forRoot()
      ],
      declarations: [
        RoleServiceManagementComponent,
        LcDataWrapperComponent
      ],
      schemas: [NO_ERRORS_SCHEMA],
      providers: [
        RoleServiceManagementService,
        ArraySortPipePipe,
        StringArrayCaseInsensitiveSortPipe,
        {provide: RoleServiceApiService, useClass: RoleServiceApiServiceMock}
      ]
    });
    roleServiceApiService = TestBed.inject(RoleServiceApiService);
    spyOn(roleServiceApiService, 'getAllServiceProviders').and.returnValue(of([]));
    loggerService = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(RoleServiceManagementComponent);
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
