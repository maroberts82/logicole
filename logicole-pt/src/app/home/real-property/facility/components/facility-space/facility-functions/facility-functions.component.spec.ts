import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {FacilityService} from '../../../../services/facility.service';
import {FacilityApiServiceMock} from '../../../../services/facility-api.service.mock';
import {FacilityApiService} from '../../../../services/facility-api.service';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {FacilityFunctionsComponent} from './facility-functions.component';
import {RealPropertyLookupApiService} from '../../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../../services/real-property-lookup-api.service.mock';
import {NavigationTestModule} from '@lc-test-modules';
import {ToastrModule} from 'ngx-toastr';
import {FacilityServiceMock} from '../../../../services/facility.service.mock';
import {NotificationService} from '@lc-services/*';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {FormsModule} from '@angular/forms';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {MainNavService} from '../../../../../main-nav/main-nav.service';
import {BusinessIntelligenceService} from '../../../../../../services/business-intelligence.service';
import {BusinessIntelligenceApiService} from '../../../../../../services/business-intelligence-api.service';
import {BusinessIntelligenceApiServiceMock} from '../../../../../../services/business-intelligence-api.service.mock';
import {UtilService} from '../../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';

describe('FacilityFunctionsComponent', () => {
  let component: FacilityFunctionsComponent;
  let fixture: ComponentFixture<FacilityFunctionsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        ToastrModule.forRoot(),
        NavigationTestModule.forRoot(),
      ],
      declarations: [
        FacilityFunctionsComponent,
        LcElementCheckerDirective
      ],
      providers: [
        BusinessIntelligenceService, LoggerService, MainNavService, NotificationService,
        RealPropertyLookupService, UtilService, CurrencyPipe,
        {provide: BusinessIntelligenceApiService, useClass: BusinessIntelligenceApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }), 15000);

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityFunctionsComponent);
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
