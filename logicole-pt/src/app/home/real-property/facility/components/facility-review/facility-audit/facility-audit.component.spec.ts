import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {FacilityAuditComponent} from './facility-audit.component';
import {NavigationTestModule} from '@lc-test-modules';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {RealPropertyLookupApiService} from '../../../../services/real-property-lookup-api.service';
import {FacilityServiceMock} from '../../../../services/facility.service.mock';
import {FacilityService} from '../../../../services/facility.service';
import {RealPropertyLookupApiServiceMock} from '../../../../services/real-property-lookup-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {LoggerService} from '@lc-logger-service';
import {FacilityApiServiceMock} from '../../../../services/facility-api.service.mock';
import {FacilityApiService} from '../../../../services/facility-api.service';
import {BusinessIntelligenceService} from '../../../../../../services/business-intelligence.service';
import {MainNavService} from '../../../../../main-nav/main-nav.service';
import {BusinessIntelligenceApiService} from '../../../../../../services/business-intelligence-api.service';
import {BusinessIntelligenceApiServiceMock} from '../../../../../../services/business-intelligence-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {FormsModule} from '@angular/forms';
import {NotificationService} from '../../../../../../services/core';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../../services/util.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';

describe('FacilityAuditComponent', () => {
  let component: FacilityAuditComponent;
  let fixture: ComponentFixture<FacilityAuditComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NavigationTestModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [
        FacilityAuditComponent,
        LcElementCheckerDirective
      ],
      providers: [
        BusinessIntelligenceService, MainNavService, LoggerService, StateNavigationService,
        {provide: BusinessIntelligenceApiService, useClass: BusinessIntelligenceApiServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityAuditComponent);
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
          logger.error(`${error}`);
        });
    }));
  });
});
