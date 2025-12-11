import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {LcCurrencyInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {SpaceSizeFilterComponent} from './space-size-filter.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('SpaceSizeFilterComponent', () => {
  let component: SpaceSizeFilterComponent;
  let fixture: ComponentFixture<SpaceSizeFilterComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [
        SpaceSizeFilterComponent,
        LcCurrencyInputComponent
      ],
      providers: [LoggerService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(SpaceSizeFilterComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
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
