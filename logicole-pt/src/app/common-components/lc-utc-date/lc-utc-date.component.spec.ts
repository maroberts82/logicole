import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcUtcDateComponent} from './lc-utc-date.component';
import {runA11yTests} from '../../spec-helper/a11y-tests.spec';
import {LoggerService} from '@lc-logger-service';
import {PipesModule} from '../../pipes/pipes.module';

describe('LcUtcDateComponent', () => {
  let component: LcUtcDateComponent;
  let fixture: ComponentFixture<LcUtcDateComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [ LcUtcDateComponent ],
      imports: [PipesModule.forRoot()],
      providers: [LoggerService]
    });
    loggerService = TestBed.inject(LoggerService);

  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcUtcDateComponent);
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
