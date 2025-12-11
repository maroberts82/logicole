import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {LcSvgViewerControlComponent} from './lc-svg-viewer-control.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LcButtonComponent} from '@lc-common-components';
import {NgxBootstrapModule} from '../ngx-bootstrap/ngx-bootstrap.module';

describe('LcSvgViewerControlComponent', () => {
  let component: LcSvgViewerControlComponent;
  let fixture: ComponentFixture<LcSvgViewerControlComponent>;
  let loggerService: LoggerService;
  let originalTimeout;

  beforeEach(function () {
    originalTimeout = jasmine.DEFAULT_TIMEOUT_INTERVAL;
    jasmine.DEFAULT_TIMEOUT_INTERVAL = 100000;
  });

  afterEach(function () {
    jasmine.DEFAULT_TIMEOUT_INTERVAL = originalTimeout;
  });

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [NgxBootstrapModule.forRoot()],
      declarations: [
        LcButtonComponent,
        LcSvgViewerControlComponent
      ],
      providers: [
        LoggerService
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcSvgViewerControlComponent);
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
