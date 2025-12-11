import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {ClassificationRequestDashboardComponent} from './classification-request-dashboard.component';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {PermissionApiService} from '../../../access/permission-management/services/permission-api.service';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PermissionApiServiceMock} from '../../../access/permission-management/services/permission-api.service.mock';
import {LoggerService, StateNavigationService} from '@lc-services/*';
import {PermissionService} from '../../../../services/permission.service';
import {CommonComponentsModule} from '@lc-common-components';
import {ServicesModule} from '../../../../services/services.module';
import {CommonModule} from '@angular/common';
import {DashboardService} from '../../services/dashboard.service';
import {DashboardServiceMock} from '../../services/dashboard.service.mock';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('ClassificationRequestDashboardComponent', () => {
  let component: ClassificationRequestDashboardComponent;
  let fixture: ComponentFixture<ClassificationRequestDashboardComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonModule, CommonComponentsModule, ServicesModule, BrowserAnimationsModule
      ],
      declarations: [ClassificationRequestDashboardComponent],
      providers: [
        LoggerService,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: PermissionApiService, useClass: PermissionApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: DashboardService, useClass: DashboardServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ClassificationRequestDashboardComponent);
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
