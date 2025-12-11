import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {LcSideNavItemComponent} from './lc-side-nav-item.component';
import {NgxBootstrapModule} from '../../ngx-bootstrap/ngx-bootstrap.module';
import {UIRouterModule} from '@uirouter/angular';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {RouteConstants} from '../../../constants';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {LoggerService} from '@lc-logger-service';

describe('LcSideNavItemComponent', () => {
  let component: LcSideNavItemComponent;
  let fixture: ComponentFixture<LcSideNavItemComponent>;
  let loggerService: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [UIRouterModule.forRoot(), NgxBootstrapModule.forRoot()],
      declarations: [LcSideNavItemComponent],
      providers: [LoggerService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    loggerService = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(LcSideNavItemComponent);
    component = fixture.componentInstance;
    component.navItem = {route: RouteConstants.ABI_STAGING_SEARCH_REPLACE_UTILITY};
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
