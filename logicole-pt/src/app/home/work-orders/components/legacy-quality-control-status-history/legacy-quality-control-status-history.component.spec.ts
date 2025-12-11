import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LegacyQualityControlStatusHistoryComponent} from './legacy-quality-control-status-history.component';
import {LoggerService} from '@lc-logger-service';
import {CommonComponentsModule} from '@lc-common-components';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('LegacyQualityControlStatusHistoryComponent', () => {
  let component: LegacyQualityControlStatusHistoryComponent;
  let fixture: ComponentFixture<LegacyQualityControlStatusHistoryComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [LegacyQualityControlStatusHistoryComponent]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LegacyQualityControlStatusHistoryComponent);
    component = fixture.componentInstance;
    component.legacyQualityControlStatusHistory = [];
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should have no a11y violations', waitForAsync(() => {
    a11yTests(fixture.nativeElement)
      .then((results) => {
        expect(results.violations.length).toBe(0, `${prettyPrintA11Y(results.violations)}`);
      })
      .catch((error) => {
        logger.error(`${error}`);
      });
  }));
});
