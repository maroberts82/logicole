import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {FacilityService} from '../../../services/facility.service';
import {FacilityApiServiceMock} from '../../../services/facility-api.service.mock';
import {FacilityApiService} from '../../../services/facility-api.service';
import {PipesModule} from '../../../../../pipes/pipes.module';
import {LcElementCheckerDirective} from '../../../../../directives/lc-element-checker.directive';
import {FormsModule} from '@angular/forms';
import {DatePipe} from '@angular/common';
import {ToastrModule} from 'ngx-toastr';
import {ServicesModule} from '../../../../../services/services.module';
import {LcButtonComponent, LcNumberInputComponent, LcReadonlyLabelValueComponent, LcTextInputComponent} from '@lc-common-components';
import {RealPropertyLookupService} from '../../../services/real-property-lookup.service';
import {RealPropertyLookupApiService} from '../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../services/real-property-lookup-api.service.mock';
import {FacilityServiceMock} from '../../../services/facility.service.mock';
import {FacilityAddressComponent} from './facility-address.component';
import {LcRpimDataCopyComponent} from '../../../components/lc-rpim-data-copy/lc-rpim-data-copy.component';
import {PermissionService} from '../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../services/permission.service.mock';
import {RealPropertyLookupServiceMock} from '../../../services/real-property-lookup.service.mock';

describe('FacilityAddressComponent', () => {
  let component: FacilityAddressComponent;
  let fixture: ComponentFixture<FacilityAddressComponent>;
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
        FacilityAddressComponent,
        LcElementCheckerDirective,
        LcButtonComponent,
        LcReadonlyLabelValueComponent,
        LcRpimDataCopyComponent,
        LcTextInputComponent,
        LcNumberInputComponent
      ],
      providers: [
        DatePipe,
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
    fixture = TestBed.createComponent(FacilityAddressComponent);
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
