import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {FacilityService} from '../../../../services/facility.service';
import {FacilityClassificationComponent} from './facility-classification.component';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {RealPropertyLookupApiService} from '../../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../../services/real-property-lookup-api.service.mock';
import {FacilityServiceMock} from '../../../../services/facility.service.mock';
import {FacilityApiService} from '../../../../services/facility-api.service';
import {FacilityApiServiceMock} from '../../../../services/facility-api.service.mock';
import {HttpTestModule, NavigationTestModule} from '@lc-test-modules';
import {MainNavService} from '../../../../../main-nav/main-nav.service';
import {BusinessIntelligenceService} from '../../../../../../services/business-intelligence.service';
import {BusinessIntelligenceApiService} from '../../../../../../services/business-intelligence-api.service';
import {BusinessIntelligenceApiServiceMock} from '../../../../../../services/business-intelligence-api.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {RealPropertyLookupServiceMock} from '../../../../services/real-property-lookup.service.mock';

describe('FacilityClassificationComponent', () => {
  let component: FacilityClassificationComponent;
  let fixture: ComponentFixture<FacilityClassificationComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        HttpTestModule.forRoot(),
        NavigationTestModule.forRoot()
      ],
      declarations: [
        FacilityClassificationComponent,
        LcElementCheckerDirective
      ],
      providers: [
        BusinessIntelligenceService,
        LoggerService,
        MainNavService,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: BusinessIntelligenceApiService, useClass: BusinessIntelligenceApiServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: RealPropertyLookupService, useClass: RealPropertyLookupServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityClassificationComponent);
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
    }), 10000);
  });
});
