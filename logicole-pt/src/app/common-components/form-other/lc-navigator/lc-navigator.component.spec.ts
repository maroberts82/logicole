import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {LoggerService} from 'app/services/logger/logger.service';

import {LcNavigatorComponent} from './lc-navigator.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('LcNavigatorComponent', () => {
  let component: LcNavigatorComponent;
  let fixture: ComponentFixture<LcNavigatorComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ LcNavigatorComponent ],
      providers: [LoggerService]
    });

    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcNavigatorComponent);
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
        loggerService.error(`${error}`);
      });
  }));
});
