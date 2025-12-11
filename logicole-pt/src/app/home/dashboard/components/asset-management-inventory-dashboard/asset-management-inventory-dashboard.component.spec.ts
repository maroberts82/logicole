import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AssetManagementInventoryDashboardComponent} from './asset-management-inventory-dashboard.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {CommonModule} from '@angular/common';
import {CommonComponentsModule} from '@lc-common-components';
import {ServicesModule} from '../../../../services/services.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';
import {StateNavigationService} from '@lc-services/*';
import {StateNavigationServiceMock} from '../../../../services/state-navigation.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {AssetApiService} from '../../../asset/asset-management/services/asset-api.service';
import {AssetApiServiceMock} from '../../../asset/asset-management/services/asset-api.service.mock';
import {AssetWarrantyService} from '../../../asset/asset-warranty-info/services/asset-warranty.service';
import {DashboardService} from '../../services/dashboard.service';
import {DashboardServiceMock} from '../../services/dashboard.service.mock';
import {UtilService} from '../../../../services/util.service';
import {UtilServiceMock} from '../../../../services/util.service.mock';
import {AssetServiceMock} from '../../../asset/asset-management/services/asset.service.mock';
import {AssetService} from '../../../asset/asset-management/services/asset.service';

describe('AssetManagementInventoryDashboardComponent', () => {
  let component: AssetManagementInventoryDashboardComponent;
  let fixture: ComponentFixture<AssetManagementInventoryDashboardComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonModule, CommonComponentsModule, ServicesModule, BrowserAnimationsModule
      ],
      declarations: [
        AssetManagementInventoryDashboardComponent
      ],
      providers: [
        LoggerService,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: AssetWarrantyService},
        {provide: DashboardService, useClass: DashboardServiceMock},
        {provide: UtilService, useClass: UtilServiceMock},
        {provide: AssetService, useClass: AssetServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssetManagementInventoryDashboardComponent);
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
