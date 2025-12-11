import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {FormsModule} from '@angular/forms';
import {LcTextInputButtonComponent} from './lc-text-input-button.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';

describe('LcTextInputComponent', () => {
  let component: LcTextInputButtonComponent;
  let fixture: ComponentFixture<LcTextInputButtonComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [LcTextInputButtonComponent],
      providers: [LoggerService]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcTextInputButtonComponent);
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
