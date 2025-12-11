import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {FacilityService} from '../../../../services/facility.service';
import {FacilityApiServiceMock} from '../../../../services/facility-api.service.mock';
import {FacilityApiService} from '../../../../services/facility-api.service';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {FacilityPermitsComponent} from './facility-permits.component';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {NotificationService} from '@lc-services/*';
import {ToastrModule} from 'ngx-toastr';
import {NavigationTestModule} from '@lc-test-modules';
import {MainNavService} from '../../../../../main-nav/main-nav.service';
import {RealPropertyLookupApiService} from '../../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../../services/real-property-lookup-api.service.mock';
import {BusinessIntelligenceService} from '../../../../../../services/business-intelligence.service';
import {FacilityServiceMock} from '../../../../services/facility.service.mock';
import {BusinessIntelligenceApiService} from '../../../../../../services/business-intelligence-api.service';
import {BusinessIntelligenceApiServiceMock} from '../../../../../../services/business-intelligence-api.service.mock';
import {FormsModule} from '@angular/forms';
import {UtilService} from '../../../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';
import {NotificationServiceMock} from '../../../../../../services/core/notification.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';

describe('FacilityPermitsComponent', () => {
  let component: FacilityPermitsComponent;
  let fixture: ComponentFixture<FacilityPermitsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NavigationTestModule.forRoot(),
        PipesModule.forRoot(),
        ToastrModule.forRoot()
      ],
      declarations: [FacilityPermitsComponent,
        LcElementCheckerDirective],
      providers: [
        BusinessIntelligenceService, MainNavService, LoggerService, UtilService, CurrencyPipe,
        {provide: BusinessIntelligenceApiService, useClass: BusinessIntelligenceApiServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        {provide: NotificationService, useClass: NotificationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityPermitsComponent);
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
