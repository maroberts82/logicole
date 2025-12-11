import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';
import {FormsModule} from '@angular/forms';

import {LcSortByComponent} from './lc-sort-by.component';
import {NgxBootstrapModule} from '../ngx-bootstrap/ngx-bootstrap.module';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';

describe('LcSortByComponent', () => {
  let component: LcSortByComponent;
  let fixture: ComponentFixture<LcSortByComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, NgxBootstrapModule.forRoot()],
      declarations: [LcSortByComponent],
      providers: [LoggerService]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcSortByComponent);
    component = fixture.componentInstance;
    component.inputId = 'test';
    component.title = 'blah';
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
