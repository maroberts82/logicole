import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LcSlepNdcInputComponent} from './lc-slep-ndc-input.component';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';

describe('LcSlepNdcInputComponent', () => {
  let component: LcSlepNdcInputComponent;
  let fixture: ComponentFixture<LcSlepNdcInputComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        LcSlepNdcInputComponent
      ],
      providers: [LoggerService]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcSlepNdcInputComponent);
    component = fixture.componentInstance;
    component.inputId = 'testInput';
    component.label = 'Test Input';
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
