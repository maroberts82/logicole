import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcDetailDataPagerComponent} from './lc-detail-data-pager.component';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../ngx-bootstrap/ngx-bootstrap.module';
import {FormsModule} from '@angular/forms';

describe('LcDetailDataPagerComponent', () => {
  let component: LcDetailDataPagerComponent<any>;
  let fixture: ComponentFixture<LcDetailDataPagerComponent<any>>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [FormsModule, NgxBootstrapModule],
      providers: [LoggerService],
      declarations: [LcDetailDataPagerComponent],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcDetailDataPagerComponent);
    component = fixture.componentInstance;
    component.orderedData = new Map();
    spyOn(component, 'getCurrentKey').and.returnValue(0);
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
