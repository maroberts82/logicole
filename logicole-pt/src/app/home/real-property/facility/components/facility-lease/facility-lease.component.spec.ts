import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {HttpClient, HttpHandler} from '@angular/common/http';
import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';

import {FacilityLeaseComponent} from './facility-lease.component';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {ServicesModule} from '../../../../../services/services.module';
import {CommonComponentsModule} from '@lc-common-components';
import {LcRpimDataCopyComponent} from '../../../components/lc-rpim-data-copy/lc-rpim-data-copy.component';
import {DatePipe} from '@angular/common';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {FacilityService} from '../../../services/facility.service';
import {FacilityServiceMock} from '../../../services/facility.service.mock';
import {FacilityApiServiceMock} from '../../../services/facility-api.service.mock';
import {FacilityApiService} from '../../../services/facility-api.service';
import {RealPropertyLookupApiService} from '../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../services/real-property-lookup-api.service.mock';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {Facility} from '../../../models/facility.model';
import {DmlesDatePipe} from '../../../../../pipes/dmles-date.pipe';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('FacilityLeaseComponent', () => {
  let component: FacilityLeaseComponent;
  let fixture: ComponentFixture<FacilityLeaseComponent>;
  let loggerService: LoggerService;


  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        BrowserAnimationsModule,
        FormsModule,
        PipesModule.forRoot(),
        ToastrModule.forRoot(),
        ServicesModule.forRoot(),
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule,
      ],
      declarations: [
        FacilityLeaseComponent,
        LcRpimDataCopyComponent,
        LcElementCheckerDirective
      ],
      providers: [
        DatePipe, RealPropertyLookupService, HttpClient, HttpHandler, DmlesDatePipe,
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: FacilityApiService, useClass: FacilityApiServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock},
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }), 100000);  // Timeout needs to be removed, this adds an additional 100s to tests

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityLeaseComponent);
    component = fixture.componentInstance;
    component.facility = new Facility();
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
