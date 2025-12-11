import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {JoinStaticPackagingListComponent} from './join-static-packaging-list.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {JoinStaticLabelValueComponent} from '../join-static-label-value/join-static-label-value.component';
import {JoinPackagingDetailGridComponent} from '../join-packaging-detail-grid/join-packaging-detail-grid.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';

describe('JoinStaticPackagingListComponent', () => {
  let component: JoinStaticPackagingListComponent;
  let fixture: ComponentFixture<JoinStaticPackagingListComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule
      ],
      declarations: [
        JoinStaticPackagingListComponent,
        JoinStaticLabelValueComponent,
        JoinPackagingDetailGridComponent
      ],
      providers: [LoggerService],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(JoinStaticPackagingListComponent);
    component = fixture.componentInstance;
    component = fixture.componentInstance;
    component = fixture.componentInstance;
    component.spDestinationModel = {
      recordIdentifier: 'A',
      packaging: [{enterprisePackageIdentifier: 'test1'}, {enterprisePackageIdentifier: 'test2'}]
    };
    component.spSourceModelList = [{
      recordIdentifier: 'A',
      packaging: [{enterprisePackageIdentifier: 'test1'}, {enterprisePackageIdentifier: 'test2'}]
    }, {
      recordIdentifier: 'B',
      packaging: [{enterprisePackageIdentifier: 'test3'}, {enterprisePackageIdentifier: 'test4'}]
    }];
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
