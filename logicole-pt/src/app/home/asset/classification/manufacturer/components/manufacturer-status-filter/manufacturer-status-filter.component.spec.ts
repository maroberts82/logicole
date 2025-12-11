import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {ManufacturerStatusFilterComponent} from './manufacturer-status-filter.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';

describe('ManufacturerStatusFilterComponent', () => {
  let component: ManufacturerStatusFilterComponent;
  let fixture: ComponentFixture<ManufacturerStatusFilterComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ManufacturerStatusFilterComponent],
      providers: [LoggerService]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(ManufacturerStatusFilterComponent);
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
