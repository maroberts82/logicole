import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {FacilityService} from '../../../../services/facility.service';
import {FacilityAdditionalComponent} from './facility-additional.component';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {ServicesModule} from '../../../../../../services/services.module';
import {FormsModule} from '@angular/forms';
import {ToastrModule} from 'ngx-toastr';
import {LcButtonComponent, LcLoadingIconComponent, LcReadonlyLabelValueComponent, LcTextAreaInputComponent, LcTextInputComponent} from '@lc-common-components';
import {LcElementCheckerDirective} from '../../../../../../directives/lc-element-checker.directive';
import {RealPropertyLookupApiService} from '../../../../services/real-property-lookup-api.service';
import {RealPropertyLookupApiServiceMock} from '../../../../services/real-property-lookup-api.service.mock';
import {FacilityServiceMock} from '../../../../services/facility.service.mock';
import {RealPropertyLookupService} from '../../../../services/real-property-lookup.service';
import {NotificationService} from '@lc-services/*';
import {LcSwitchComponent} from '../../../../../../common-components/lc-switch/lc-switch.component';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';
import {RealPropertyLookupServiceMock} from '../../../../services/real-property-lookup.service.mock';

describe('FacilityAdditionalComponent', () => {
  let component: FacilityAdditionalComponent;
  let fixture: ComponentFixture<FacilityAdditionalComponent>;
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
        FacilityAdditionalComponent,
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
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: RealPropertyLookupService, useClass: RealPropertyLookupServiceMock},
        {provide: RealPropertyLookupApiService, useClass: RealPropertyLookupApiServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityAdditionalComponent);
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
