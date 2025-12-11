import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcTypeaheadComponent} from './lc-typeahead.component';
import {TypeaheadModule} from 'ngx-bootstrap/typeahead';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('LcTypeaheadComponent', () => {
  let component: LcTypeaheadComponent;
  let fixture: ComponentFixture<LcTypeaheadComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, TypeaheadModule.forRoot()],
      declarations: [LcTypeaheadComponent],
      providers: [LoggerService]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcTypeaheadComponent);
    component = fixture.componentInstance;
    component.inputId = 'inputId';
    component.label = 'input';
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
