import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcSideNavComponent} from './lc-side-nav.component';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '../../accessibility';
import {NgxBootstrapModule} from '../ngx-bootstrap/ngx-bootstrap.module';
import {UIRouterModule} from '@uirouter/angular';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {RouteConstants} from '../../constants';

describe('LcSideNavComponent', () => {
  let component: LcSideNavComponent;
  let fixture: ComponentFixture<LcSideNavComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [UIRouterModule.forRoot(), NgxBootstrapModule.forRoot()],
      declarations: [LcSideNavComponent],
      providers: [LoggerService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcSideNavComponent);
    component = fixture.componentInstance;

    component.items = [
      {route: RouteConstants.ABI_STAGING_SEARCH_REPLACE_UTILITY},
      {
        text: 'Test',
        items: [
          {route: RouteConstants.ABI_STAGING_MANAGE_DATA_COLLECTIONS_UTILITY},
          {route: RouteConstants.ABI_STAGING_MANAGE_DOWNLOADS_UTILITY}
        ]
      }
    ];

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
