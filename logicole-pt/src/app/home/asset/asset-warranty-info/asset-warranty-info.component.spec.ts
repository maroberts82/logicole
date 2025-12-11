import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AssetWarrantyInfoComponent} from './asset-warranty-info.component';
import {LoggerService} from '@lc-logger-service';
import {CommonModule} from '@angular/common';
import {CommonComponentsModule} from '@lc-common-components';
import {ServicesModule} from '../../../services/services.module';
import {PermissionService} from '../../../services/permission.service';
import {PermissionServiceMock} from '../../../services/permission.service.mock';
import {StateNavigationService} from '../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../services/state-navigation.service.mock';
import {AssetApiService} from '../asset-management/services/asset-api.service';
import {AssetApiServiceMock} from '../asset-management/services/asset-api.service.mock';
import {AssetWarrantyService} from './services/asset-warranty.service';
import {NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {AssetService} from '../asset-management/services/asset.service';
import {AssetServiceMock} from '../asset-management/services/asset.service.mock';
import {PipesModule} from '../../../pipes/pipes.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {UtilService} from '../../../services/util.service';
import {UtilServiceMock} from '../../../services/util.service.mock';

describe('AssetWarrantyInfoComponent', () => {
  let component: AssetWarrantyInfoComponent;
  let fixture: ComponentFixture<AssetWarrantyInfoComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonModule, CommonComponentsModule, ServicesModule, PipesModule, BrowserAnimationsModule
      ],
      declarations: [
        AssetWarrantyInfoComponent
      ],
      providers: [
        LoggerService,
        AssetWarrantyService,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: AssetApiService, useClass: AssetApiServiceMock},
        {provide: AssetService, useClass: AssetServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AssetWarrantyInfoComponent);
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
