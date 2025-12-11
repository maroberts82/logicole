import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {FacilityBulkUpdateResultsComponent} from './facility-bulk-update-results.component';
import {LcButtonComponent, LcDataWrapperComponent} from '@lc-common-components';
import {PipesModule} from '../../../../../../pipes/pipes.module';
import {FacilityBulkUpdateService} from '../../../../services/facility-bulk-update.service';
import {StateNavigationService} from '../../../../../../services/state-navigation.service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {StateNavigationServiceMock} from '../../../../../../services/state-navigation.service.mock';
import {FacilityBulkUpdateServiceMock} from '../../../../services/facility-bulk-update.service.mock';
import {ToastrModule} from 'ngx-toastr';
import {PermissionService} from '../../../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../../../services/permission.service.mock';

describe('FacilityBulkUpdateResultsComponent', () => {
  let component: FacilityBulkUpdateResultsComponent;
  let fixture: ComponentFixture<FacilityBulkUpdateResultsComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        PipesModule.forRoot(),
        ToastrModule.forRoot(),
      ],
      declarations: [
        FacilityBulkUpdateResultsComponent,
        LcButtonComponent,
        LcDataWrapperComponent
      ],
      providers: [
        LoggerService,
        {provide: FacilityBulkUpdateService, useClass: FacilityBulkUpdateServiceMock},
        {provide: StateNavigationService, useClass: StateNavigationServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(FacilityBulkUpdateResultsComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {

      a11yTests(fixture.nativeElement)
        .then((results) => {
          expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
        })
        .catch((error) => {
          loggerService.error(`${error}`);
        });
    }));
  });
});
