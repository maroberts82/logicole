import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcDualListboxComponent} from './lc-dual-listbox.component';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '../../services/core/index';
import {a11yTests, prettyPrintA11Y} from '../../accessibility/index';

describe('LcDualListboxComponent', () => {
  let component: LcDualListboxComponent;
  let fixture: ComponentFixture<LcDualListboxComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule],
      declarations: [LcDualListboxComponent],
      providers: [LoggerService]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcDualListboxComponent);
    component = fixture.componentInstance;
    component.inputId = 'testInput';
    component.label = 'Test Input';
    component.leftListLabel = 'Test';
    component.rightListLabel = 'Test';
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
