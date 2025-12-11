import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcUtcDateTimeComponent} from './lc-utc-date-time.component';
import {runA11yTests} from '../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../pipes/pipes.module';

describe('LcUtcDateTimeComponent', () => {
  let component: LcUtcDateTimeComponent;
  let fixture: ComponentFixture<LcUtcDateTimeComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LcUtcDateTimeComponent],
      imports: [PipesModule.forRoot()],
      providers: [LoggerService]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcUtcDateTimeComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('Accessibility Tests', () => {
    it('should have no a11y violations', waitForAsync(() => {
      runA11yTests(fixture.nativeElement, loggerService);
    }));
  });
});
