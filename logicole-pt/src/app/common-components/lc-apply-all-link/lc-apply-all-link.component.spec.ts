import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcApplyAllLinkComponent} from './lc-apply-all-link.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('LcApplyAllLinkComponent', () => {
  let component: LcApplyAllLinkComponent;
  let fixture: ComponentFixture<LcApplyAllLinkComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LcApplyAllLinkComponent],
      providers: [LoggerService]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcApplyAllLinkComponent);
    component = fixture.componentInstance;
    component.applyAllLinkId = 'testId';
    component.ariaLabel = 'test aria label';
    component.originalValue = 'test';
    component.currentValue = 'test update';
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
