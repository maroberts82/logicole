import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcCategoryComponent} from './lc-category.component';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-services/*';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {of} from 'rxjs';
import {NgxBootstrapModule} from '../../ngx-bootstrap/ngx-bootstrap.module';
import {BrowserAnimationsModule} from '@angular/platform-browser/animations';

describe('LcCategoryComponent', () => {
  let component: LcCategoryComponent;
  let fixture: ComponentFixture<LcCategoryComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      declarations: [LcCategoryComponent],
      imports: [FormsModule, NgxBootstrapModule.forRoot(), BrowserAnimationsModule],
      providers: [LoggerService]
    });

    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcCategoryComponent);
    component = fixture.componentInstance;
    component.configuration = {
      displayLabel: 'testLabel',
      elasticSearchFieldNames: ['test'],
      aggregationIdentifiers: ['test'],
      initializeAsCollapsed: false,
      topLevelInitialCategoryOptions$: of()
    };
    component.initialTopCategoryOptions = [];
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
