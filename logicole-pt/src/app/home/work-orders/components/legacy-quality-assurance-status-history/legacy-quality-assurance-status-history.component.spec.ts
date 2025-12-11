import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LegacyQualityAssuranceStatusHistoryComponent} from './legacy-quality-assurance-status-history.component';
import {CommonComponentsModule} from '@lc-common-components';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('LegacyQualityAssuranceStatusHistoryComponent', () => {
  let component: LegacyQualityAssuranceStatusHistoryComponent;
  let fixture: ComponentFixture<LegacyQualityAssuranceStatusHistoryComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        CommonComponentsModule.forRoot(),
        BrowserAnimationsModule
      ],
      declarations: [LegacyQualityAssuranceStatusHistoryComponent]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LegacyQualityAssuranceStatusHistoryComponent);
    component = fixture.componentInstance;
    component.legacyQualityAssuranceStatusHistory = [];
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
