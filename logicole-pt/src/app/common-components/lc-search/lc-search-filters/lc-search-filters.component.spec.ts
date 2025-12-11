import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcSearchFiltersComponent} from './lc-search-filters.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-services/*';
import {FormsModule} from '@angular/forms';
import {NgxBootstrapModule} from '../../ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('LcSearchFiltersComponent', () => {
  let component: LcSearchFiltersComponent;
  let fixture: ComponentFixture<LcSearchFiltersComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LcSearchFiltersComponent],
      imports: [FormsModule, NgxBootstrapModule.forRoot(), BrowserAnimationsModule],
      providers: [LoggerService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcSearchFiltersComponent);
    component = fixture.componentInstance;
    component.facets = [];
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
