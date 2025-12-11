import { waitForAsync, ComponentFixture, TestBed } from '@angular/core/testing';

import { FeatureFlagPermissionsComponent } from './feature-flag-permissions.component';
import {LoggerService} from '@lc-logger-service';
import {SystemFeatureFlagService} from '@lc-feature-flag-services';
import {SystemFeatureFlagServiceMock} from '../../../../../services/feature-flag/system-feature-flag.service.mock';
import {PermissionApiService} from '../../../../access/permission-management/services/permission-api.service';
import {PermissionApiServiceMock} from '../../../../access/permission-management/services/permission-api.service.mock';
import {FeatureFlag} from '@lc-app-models';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('FeatureFlagPermissionsComponent', () => {
  let component: FeatureFlagPermissionsComponent;
  let loggerService: LoggerService;
  let fixture: ComponentFixture<FeatureFlagPermissionsComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ FeatureFlagPermissionsComponent ],
      providers: [
        LoggerService,
        {provide: SystemFeatureFlagService, useClass: SystemFeatureFlagServiceMock},
        {provide: PermissionApiService, useClass: PermissionApiServiceMock}
      ]
    })
    .compileComponents();

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FeatureFlagPermissionsComponent);
    component = fixture.componentInstance;
    component.featureFlag = new FeatureFlag({permissionRefList: []} as FeatureFlag);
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
