import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';

import {RoleServiceRolesComponent} from './role-service-roles.component';
import {LoggerService, NotificationService} from '@lc-services/*';
import {CommonModule} from '@angular/common';
import {HttpClientModule} from '@angular/common/http';
import {NavigationTestModule} from '@lc-test-modules';
import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {ServicesModule} from '../../../../../services/services.module';
import {RoleServiceApiService} from '../../services/role-service-api.service';
import {RoleServiceApiServiceMock} from '../../services/role-service-api.service.mock';
import {ServiceProvider} from '@lc-app-models';
import {of} from 'rxjs';
import {LcSwitchComponent} from '../../../../../common-components/lc-switch/lc-switch.component';

describe('RoleServiceRolesComponent', () => {
  let component: RoleServiceRolesComponent;
  let fixture: ComponentFixture<RoleServiceRolesComponent>;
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
        HttpClientModule,
        CommonModule,
        FormsModule,
        NavigationTestModule.forRoot(),
        ToastrModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [
        RoleServiceRolesComponent,
        LcSwitchComponent
      ],
      providers: [
        LoggerService,
        {provide: RoleServiceApiService, useClass: RoleServiceApiServiceMock},
        NotificationService
      ]
    });
    roleServiceApiService = TestBed.inject(RoleServiceApiService);
    spyOn(roleServiceApiService, 'getRoles').and.returnValue(of([]));
    spyOn(roleServiceApiService, 'saveServiceProvider').and.returnValue(of(new ServiceProvider()));
    loggerService = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(RoleServiceRolesComponent);
    component = fixture.componentInstance;
    component.serviceProvider = new ServiceProvider();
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
