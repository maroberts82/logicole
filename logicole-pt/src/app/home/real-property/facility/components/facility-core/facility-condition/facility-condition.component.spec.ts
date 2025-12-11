import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {FacilityConditionComponent} from './facility-condition.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {ToastrModule} from 'ngx-toastr';
import {ServicesModule} from '../../../../../../services/services.module';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {LcButtonComponent, LcLoadingIconComponent, LcReadonlyLabelValueComponent, LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';
import {LcSwitchComponent} from '../../../../../../common-components/lc-switch/lc-switch.component';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {NotificationService} from '../../../../../../services/core';
import {FacilityService} from '../../../../services/facility.service';
import {FacilityServiceMock} from '../../../../services/facility.service.mock';
import {RealPropertyLookupApiService} from '../../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../../services/real-property-lookup-api.service.mock';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {RealPropertyLookupServiceMock} from '../../../../services/real-property-lookup.service.mock';

describe('FacilityConditionComponent', () => {
  let component: FacilityConditionComponent;
  let fixture: ComponentFixture<FacilityConditionComponent>;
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
        FacilityConditionComponent,
        LcElementCheckerDirective,
        LcButtonComponent,
        LcReadonlyLabelValueComponent,
        LcLoadingIconComponent,
        LcTextInputComponent,
        LcSwitchComponent,
        LcTextAreaInputComponent
      ],
      providers: [
        NotificationService,
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: RealPropertyLookupService, useClass: RealPropertyLookupServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityConditionComponent);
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
