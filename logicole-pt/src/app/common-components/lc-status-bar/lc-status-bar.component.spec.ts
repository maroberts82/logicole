import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {NgxBootstrapModule} from '../ngx-bootstrap/ngx-bootstrap.module';
import {LcStatusBarComponent} from './lc-status-bar.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';

describe('LcStatusBarComponent', () => {
  let component: LcStatusBarComponent;
  let fixture: ComponentFixture<LcStatusBarComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [NgxBootstrapModule.forRoot()],
      providers: [LoggerService],
      declarations: [LcStatusBarComponent]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcStatusBarComponent);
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
