import {ComponentFixture, TestBed, waitForAsync} from '@angular/core/testing';

import {DeltaUpdateStringComponent} from './delta-update-string.component';
import {LoggerService} from '@lc-logger-service';
import {FormsModule} from '@angular/forms';
import {LcButtonComponent, LcTextInputComponent} from '@lc-common-components';
import {a11yTests, prettyPrintA11Y} from '@lc-a11y/*';
import {CUSTOM_ELEMENTS_SCHEMA} from '@angular/core';
import {NgxBootstrapModule} from '../../../../../common-components/ngx-bootstrap/ngx-bootstrap.module';
import {UtilService} from '../../../../../services/util.service';
import {UtilServiceMock} from '../../../../../services/util.service.mock';

describe('DeltaUpdateStringComponent', () => {
  let component: DeltaUpdateStringComponent;
  let fixture: ComponentFixture<DeltaUpdateStringComponent>;
  let logger: LoggerService;

  beforeEach(waitForAsync(() => {
    TestBed.configureTestingModule({
      imports: [
        FormsModule,
        NgxBootstrapModule.forRoot()
      ],
      declarations: [
        DeltaUpdateStringComponent,
        LcTextInputComponent,
        LcButtonComponent
      ],
      providers: [LoggerService,
        {provide: UtilService, useClass: UtilServiceMock}
      ],
      schemas: [CUSTOM_ELEMENTS_SCHEMA]
    });
    logger = TestBed.inject(LoggerService);
  }));

  beforeEach(() => {
    fixture = TestBed.createComponent(DeltaUpdateStringComponent);
    component = fixture.componentInstance;
    component.dusId = 'test';
    component.dusLabel = 'test';
    component.dusDeltaRecord = {test: 'A'};
    component.dusStagingRecord = {test: 'B'};
    component.dusPropertyName = 'test';
    component.dusSelectedRecord = {test: 'A'};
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
