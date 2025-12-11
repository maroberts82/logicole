import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {JoinPackagingListPickerComponent} from './join-packaging-list-picker.component';
import {LoggerService} from '@lc-logger-service';
import {LcButtonComponent, LcTextInputComponent} from '@lc-common-components';
import {FormsModule} from '@angular/forms';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {JoinStringPickerComponent} from '../join-string-picker/join-string-picker.component';
import {JoinPackagingDetailGridComponent} from '../join-packaging-detail-grid/join-packaging-detail-grid.component';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('JoinPackagingListPickerComponent', () => {
  let component: JoinPackagingListPickerComponent;
  let fixture: ComponentFixture<JoinPackagingListPickerComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        JoinPackagingListPickerComponent,
        JoinStringPickerComponent,
        JoinPackagingDetailGridComponent,
        LcButtonComponent,
        LcTextInputComponent
      ],
      providers: [LoggerService,
        {provide: UtilService, useClass: UtilServiceMock}],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(JoinPackagingListPickerComponent);
    component = fixture.componentInstance;
    component.ppDestinationModel = {
      recordIdentifier: 'A',
      packaging: [{enterprisePackageIdentifier: 'test1'}, {enterprisePackageIdentifier: 'test2'}]
    };
    component.ppSourceModelList = [{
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
