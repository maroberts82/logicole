import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {DeltaUpdatePackagingDetailsTableComponent} from './delta-update-packaging-details-table.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '../../../../../accessibility';

describe('DeltaUpdatePackagingDetailsTableComponent', () => {
  let component: DeltaUpdatePackagingDetailsTableComponent;
  let fixture: ComponentFixture<DeltaUpdatePackagingDetailsTableComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [DeltaUpdatePackagingDetailsTableComponent],
      providers: [LoggerService]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DeltaUpdatePackagingDetailsTableComponent);
    component = fixture.componentInstance;
    component.dupdtPackagingRecord = {};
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
