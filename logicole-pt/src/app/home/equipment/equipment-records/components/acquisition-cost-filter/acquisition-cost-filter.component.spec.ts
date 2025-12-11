import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {AcquisitionCostFilterComponent} from './acquisition-cost-filter.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {LcCurrencyInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';

describe('AcquisitionCostFilterComponent', () => {
  let component: AcquisitionCostFilterComponent;
  let fixture: ComponentFixture<AcquisitionCostFilterComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [
        AcquisitionCostFilterComponent,
        LcCurrencyInputComponent
      ],
      providers: [LoggerService]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(AcquisitionCostFilterComponent);
    component = fixture.componentInstance;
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
  }), 10000);
});
