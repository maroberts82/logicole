import {waitForAsync, ComponentFixture, TestBed} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {FacilityService} from '../../../../services/facility.service';
import {FacilityApiServiceMock} from '../../../../services/facility-api.service.mock';
import {FacilityApiService} from '../../../../services/facility-api.service';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {FacilityStatementOfConditionsComponent} from './facility-statement-of-conditions.component';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {NavigationTestModule} from '@lc-test-modules';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {MainNavService} from '../../../../../main-nav/main-nav.service';
import {RealPropertyLookupApiService} from '../../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../../services/real-property-lookup-api.service.mock';
import {BusinessIntelligenceService} from '../../../../../../services/business-intelligence.service';
import {FacilityServiceMock} from '../../../../services/facility.service.mock';
import {BusinessIntelligenceApiService} from '../../../../../../services/business-intelligence-api.service';
import {BusinessIntelligenceApiServiceMock} from '../../../../../../services/business-intelligence-api.service.mock';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {MainNavServiceMock} from '../../../../../main-nav/main-nav.service.mock';
import {BusinessIntelligenceServiceMock} from '../../../../../../services/business-intelligence.service.mock';
import {FormsModule} from '@angular/forms';
import {NotificationService} from '../../../../../../services/core';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';

describe('FacilityStatementOfConditionsComponent', () => {
  let component: FacilityStatementOfConditionsComponent;
  let fixture: ComponentFixture<FacilityStatementOfConditionsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NavigationTestModule.forRoot(),
        PipesModule.forRoot()
      ],
      declarations: [FacilityStatementOfConditionsComponent,
        LcElementCheckerDirective],
      providers: [
        LoggerService, UtilService, CurrencyPipe,
        {provide: BusinessIntelligenceApiService, useClass: BusinessIntelligenceApiServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: MainNavService, useClass: MainNavServiceMock},
        {provide: BusinessIntelligenceService, useClass: BusinessIntelligenceServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }), 100000);

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityStatementOfConditionsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'label': {enabled: false}}};

      a11yTests(fixture.nativeElement, options)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
