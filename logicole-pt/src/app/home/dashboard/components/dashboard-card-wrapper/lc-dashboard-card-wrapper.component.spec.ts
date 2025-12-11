import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LcDashboardCardWrapperComponent} from './lc-dashboard-card-wrapper.component';
import {LoggerService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {UtilService} from '../../../../services/util.service';
import {CurrencyPipe} from '@angular/common';

describe('LcDashboardCardWrapperComponent', () => {
  let component: LcDashboardCardWrapperComponent;
  let fixture: ComponentFixture<LcDashboardCardWrapperComponent>;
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
      declarations: [LcDashboardCardWrapperComponent],
      providers: [LoggerService,
        {provide: UtilService, useClass: UtilService},
        {provide: CurrencyPipe, useClass: CurrencyPipe}],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcDashboardCardWrapperComponent);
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
