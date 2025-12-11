import { waitForAsync, ComponentFixture, TestBed } from '@angular/core/testing';

import { FeatureFlagRolesComponent } from './feature-flag-roles.component';
import {LoggerService} from '@lc-logger-service';
import {SystemFeatureFlagService} from '@lc-feature-flag-services';
import {SystemFeatureFlagServiceMock} from '../../../../../services/feature-flag/system-feature-flag.service.mock';
import {RoleApiService} from '../../../../access/role-management/services/role-api.service';
import {RoleApiServiceMock} from '../../../../access/role-management/services/role-api.service.mock';
import {FeatureFlag} from '@lc-app-models';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('FeatureFlagRolesComponent', () => {
  let component: FeatureFlagRolesComponent;
  let loggerService: LoggerService;
  let fixture: ComponentFixture<FeatureFlagRolesComponent>;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ FeatureFlagRolesComponent ],
      providers: [
        LoggerService,
        {provide: SystemFeatureFlagService, useClass: SystemFeatureFlagServiceMock},
        {provide: RoleApiService, useClass: RoleApiServiceMock}
      ]
    })
    .compileComponents();

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FeatureFlagRolesComponent);
    component = fixture.componentInstance;
    component.featureFlag = new FeatureFlag({roleRefList: []} as FeatureFlag);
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
