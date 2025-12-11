import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {FacilityService} from '../../../../services/facility.service';
import {FacilityMeasurementComponent} from './facility-measurement.component';
import {RealPropertyLookupApiService} from '../../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../../services/real-property-lookup-api.service.mock';
import {ToastrModule} from 'ngx-toastr';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {FacilityServiceMock} from '../../../../services/facility.service.mock';
import {FormsModule} from '@angular/forms';
import {ServicesModule} from '../../../../../../services/services.module';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {FacilityApiServiceMock} from '../../../../services/facility-api.service.mock';
import {FacilityApiService} from '../../../../services/facility-api.service';
import {RealPropertyLookupServiceMock} from '../../../../services/real-property-lookup.service.mock';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';

describe('FacilityMeasurementComponent', () => {
  let component: FacilityMeasurementComponent;
  let fixture: ComponentFixture<FacilityMeasurementComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        ToastrModule.forRoot(),
        ServicesModule.forRoot()
      ],
      declarations: [
        FacilityMeasurementComponent,
        LcElementCheckerDirective
      ],
      providers: [
        LoggerService,
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: RealPropertyLookupService, useClass: RealPropertyLookupServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityMeasurementComponent);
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
