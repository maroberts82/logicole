import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {AssemblageManagementDashboardComponent} from './assemblage-management-dashboard.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {MissingBuildControlNumberComponent} from '../../../assemblage/components/assemblage-dashboard/missing-build-control-number/missing-build-control-number.component';
import {AssemblageApiService} from '../../../assemblage/services/assemblage-api.service';
import {AssemblageApiServiceMock} from '../../../assemblage/services/assemblage-api.service.mock';
import {StateNavigationService} from '../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {DashboardService} from '../../services/dashboard.service';
import {DashboardServiceMock} from '../../services/dashboard.service.mock';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {CommonModule} from '@angular/common';
import {CommonComponentsModule} from '@lc-common-components';
import {ServicesModule} from '../../../../services/services.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {LoginService, ProfileApiService} from '@lc-services/*';
import {LoginServiceMock} from '../../../../services/core/login.service.mock';
import {ProfileApiServiceMock} from '../../../../services/core/profile-api.service.mock';

describe('AssemblageManagementDashboard.Component.TsComponent', () => {
  let component: AssemblageManagementDashboardComponent;
  let fixture: ComponentFixture<AssemblageManagementDashboardComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [ CommonModule, CommonComponentsModule, ServicesModule, BrowserAnimationsModule ],
      declarations: [ MissingBuildControlNumberComponent ],
      providers: [
        LoggerService,
        {provide: ProfileApiService, useClass: ProfileApiServiceMock},
        {provide: LoginService, useClass: LoginServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: AssemblageApiService, useClass: AssemblageApiServiceMock},
        {provide: DashboardService, useClass: DashboardServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssemblageManagementDashboardComponent);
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
