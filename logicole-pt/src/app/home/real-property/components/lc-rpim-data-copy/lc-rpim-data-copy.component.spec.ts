import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcRpimDataCopyComponent} from './lc-rpim-data-copy.component';
import {CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {LcElementCheckerDirective} from '../../../../directives/lc-element-checker.directive';
import {MainNavService} from '../../../main-nav/main-nav.service';
import {BusinessIntelligenceService} from '../../../../services/business-intelligence.service';
import {BusinessIntelligenceApiService} from '../../../../services/business-intelligence-api.service';
import {BusinessIntelligenceApiServiceMock} from '../../../../services/business-intelligence-api.service.mock';
import {FormsModule} from '@angular/forms';
import {PermissionService} from '../../../../services/permission.service';
import {PermissionServiceMock} from '../../../../services/permission.service.mock';

describe('LcRpimDataCopyComponent', () => {
  let component: LcRpimDataCopyComponent;
  let fixture: ComponentFixture<LcRpimDataCopyComponent>;
  let loggerService: LoggerService;
  let originalTimeout;

  beforeEach(function() {
    originalTimeout = jasmine.DEFAULT_TIMEOUT_INTERVAL;
    jasmine.DEFAULT_TIMEOUT_INTERVAL = 100000;
  });

  afterEach(function() {
    jasmine.DEFAULT_TIMEOUT_INTERVAL = originalTimeout;
  });

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        LcRpimDataCopyComponent,
        LcElementCheckerDirective
      ],
      providers: [
        BusinessIntelligenceService, LoggerService, MainNavService,
        {provide: BusinessIntelligenceApiService, useClass: BusinessIntelligenceApiServiceMock},
        {provide: PermissionService, useClass: PermissionServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA, NO_ERRORS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcRpimDataCopyComponent);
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
