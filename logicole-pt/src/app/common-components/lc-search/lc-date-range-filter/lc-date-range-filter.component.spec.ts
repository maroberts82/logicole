import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcDateRangeFilterComponent} from './lc-date-range-filter.component';
import {a11yTests, prettyPrintA11Y} from '../../../accessibility';
import {LoggerService} from '@lc-logger-service';
import {LcDateRangeInputComponent} from '../../form-inputs/lc-date-range-input/lc-date-range-input.component';
import {LcButtonComponent} from '@lc-common-components';
import {NgxBootstrapModule} from '../../ngx-bootstrap/ngx-bootstrap.module';
import {FormsModule} from '@angular/forms';

describe('LcDateRangeFilterComponent', () => {
  let component: LcDateRangeFilterComponent;
  let fixture: ComponentFixture<LcDateRangeFilterComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LcDateRangeFilterComponent, LcDateRangeInputComponent, LcButtonComponent],
      imports: [FormsModule, NgxBootstrapModule.forRoot()],
      providers: [LoggerService]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcDateRangeFilterComponent);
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
          logger.error(`${error}`);
        });
    }));
  });
});
