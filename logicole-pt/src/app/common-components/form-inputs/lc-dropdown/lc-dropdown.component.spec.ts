import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {LcDropdownComponent} from './lc-dropdown.component';
import {PipesModule} from '../../../pipes/pipes.module';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('LcDropdownComponent', () => {
  let component: LcDropdownComponent;
  let fixture: ComponentFixture<LcDropdownComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        PipesModule.forRoot(),
        FormsModule,
      ],
      providers: [LoggerService],
      declarations: [
        LcDropdownComponent,
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcDropdownComponent);
    loggerService = TestBed.inject(LoggerService);
    component = fixture.componentInstance;
    component.options = [];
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
          loggerService.error(`${error}`);
        });
    }));
  });
});
