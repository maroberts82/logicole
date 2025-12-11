import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {FormsModule} from '@angular/forms';
import {LcNumberInputNoArrowsComponent} from './lc-number-input-no-arrows.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';

describe('LcNumberInputNoArrowsComponent', () => {
  let component: LcNumberInputNoArrowsComponent;
  let fixture: ComponentFixture<LcNumberInputNoArrowsComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [LcNumberInputNoArrowsComponent],
      providers: [LoggerService]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcNumberInputNoArrowsComponent);
    component = fixture.componentInstance;
    component.inputId = 'testNumber';
    component.label = 'Test Number';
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
