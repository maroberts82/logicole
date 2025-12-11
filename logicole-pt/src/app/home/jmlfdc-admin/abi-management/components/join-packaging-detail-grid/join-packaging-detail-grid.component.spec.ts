import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {JoinPackagingDetailGridComponent} from './join-packaging-detail-grid.component';
import {LcButtonComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {LoggerService} from '@lc-logger-service';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';

describe('JoinPackagingDetailGridComponent', () => {
  let component: JoinPackagingDetailGridComponent;
  let fixture: ComponentFixture<JoinPackagingDetailGridComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        JoinPackagingDetailGridComponent,
        LcButtonComponent
      ],
      providers: [LoggerService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(JoinPackagingDetailGridComponent);
    component = fixture.componentInstance;
    component.pgTitle = 'test';
    component.pgModel = [{}, {}];
    fixture.detectChanges();
  });

  it('should create', waitForAsync(() => {
    expect(component).toBeTruthy();
  }));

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
