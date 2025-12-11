import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {LcDataWrapperComponent} from '@lc-common-components';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';
import {FacilityBulkUpdateConfirmComponent} from './facility-bulk-update-confirm.component';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {FacilityBulkUpdateService} from '../../../../services/facility-bulk-update.service';
import {FacilityBulkUpdateServiceMock} from '../../../../services/facility-bulk-update.service.mock';
import {FacilityService} from '../../../../services/facility.service';
import {FacilityServiceMock} from '../../../../services/facility.service.mock';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {a11yTests, prettyPrintA11Y} from '../../../../../../accessibility';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';

describe('FacilityBulkUpdateConfirmComponent', () => {
  let component: FacilityBulkUpdateConfirmComponent;
  let fixture: ComponentFixture<FacilityBulkUpdateConfirmComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule,
        PipesModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [
        FacilityBulkUpdateConfirmComponent,
        LcDataWrapperComponent
      ],
      providers: [
        LoggerService,
        {provide: FacilityBulkUpdateService, useClass: FacilityBulkUpdateServiceMock},
        {provide: FacilityService, useClass: FacilityServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityBulkUpdateConfirmComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      const options: any = {rules: {'color-contrast': {enabled: false}}};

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
