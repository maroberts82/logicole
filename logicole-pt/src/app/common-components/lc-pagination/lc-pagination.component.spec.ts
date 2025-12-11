import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcPaginationComponent} from './lc-pagination.component';
import {EventEmitter} from '@angular/core';
import {LimitToPipe} from '../../pipes/limit-to.pipe';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';

describe('LcPaginationComponent', () => {
  let component: LcPaginationComponent;
  let fixture: ComponentFixture<LcPaginationComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [],
      declarations: [LimitToPipe, LcPaginationComponent],
      providers: [LoggerService],
      schemas: []
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcPaginationComponent);
    component = fixture.componentInstance;
    component.pages = [1, 5, 10];
    component.setPageSize = 1;
    component.setListSize = 3;
    component.listLimitEnd = new EventEmitter<number>();
    component.listLimitStart = new EventEmitter<number>();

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
