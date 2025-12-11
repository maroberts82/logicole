import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcButtonComponent} from './lc-button.component';
import {NgxBootstrapModule} from '../ngx-bootstrap/ngx-bootstrap.module';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';

describe('LcButtonComponent', () => {
  let component: LcButtonComponent;
  let fixture: ComponentFixture<LcButtonComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [NgxBootstrapModule.forRoot()],
      declarations: [LcButtonComponent],
      providers: [LoggerService]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcButtonComponent);
    component = fixture.componentInstance;
    component.buttonId = 'test';
    component.title = 'test';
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
